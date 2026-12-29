package com.samleatherdale.tripwatch.phone.ui.activity.main

import android.location.Location
import android.util.Log
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import com.google.android.gms.wearable.MessageEvent
import com.samleatherdale.tripwatch.common.model.GenericStopFinderResponse
import com.samleatherdale.tripwatch.common.model.HandshakeCompatibility
import com.samleatherdale.tripwatch.common.model.MessagePayload
import com.samleatherdale.tripwatch.common.model.mocks.stopCentral
import com.samleatherdale.tripwatch.common.network.AppContainer
import com.samleatherdale.tripwatch.common.network.TripPlannerRepository
import com.samleatherdale.tripwatch.phone.PhoneApp
import com.samleatherdale.tripwatch.phone.R
import com.samleatherdale.tripwatch.phone.model.ResolveTripViewStopsResponse
import com.samleatherdale.tripwatch.phone.model.ResolvedTripViewStop
import com.samleatherdale.tripwatch.phone.model.TripViewStopRef
import com.samleatherdale.tripwatch.phone.model.TripViewStopResolver
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkObject
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PhoneSettingsModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var tripPlanner: TripPlannerRepository
    private lateinit var container: AppContainer
    private lateinit var locationProvider: FusedLocationProviderClient
    private lateinit var model: PhoneSettingsModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockkStatic(Log::class)
        every { Log.d(any(), any()) } returns 0
        every { Log.i(any(), any()) } returns 0
        every { Log.w(any(), any<String>()) } returns 0
        every { Log.e(any(), any()) } returns 0
        tripPlanner = mockk()
        container = mockk {
            every { tripPlanner } returns this@PhoneSettingsModelTest.tripPlanner
        }
        locationProvider = mockk()
        model = PhoneSettingsModel(
            container = container,
            sendRequest = { _, _, _ -> Job() },
            checkGps = { true },
            locationProvider = locationProvider,
            onConnectedStateChange = {},
        )
    }

    @After
    fun tearDown() {
        unmockkStatic(Log::class)
        Dispatchers.resetMain()
    }

    @Test
    fun getStopsByCurrentLocation_withLocation_loadsStops() = runTest {
        val fakeLocation = mockk<Location> {
            every { latitude } returns -33.8832
            every { longitude } returns 151.2070
        }
        val expected = GenericStopFinderResponse(listOf(stopCentral), initialLength = 1)
        val task = mockk<Task<Location>>()
        every {
            locationProvider.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
        } returns task
        every { task.addOnSuccessListener(any()) } answers {
            firstArg<OnSuccessListener<Location>>().onSuccess(fakeLocation)
            task
        }
        coEvery {
            tripPlanner.getStopsByLocation("-33.8832", "151.207", emptySet())
        } returns expected

        model.getStopsByCurrentLocation()
        advanceUntilIdle()

        val state = model.stopFinderState
        assertTrue("Expected Success, got $state", state is StopFinderState.Success)
        state as StopFinderState.Success
        assertEquals(expected, state.response)
        assertEquals("-33.8832:151.207", state.search)
        coVerify(exactly = 1) {
            tripPlanner.getStopsByLocation("-33.8832", "151.207", emptySet())
        }
    }

    @Test
    fun getStopsByCurrentLocation_withNullLocation_setsError() = runTest {
        val task = mockk<Task<Location>>()
        every {
            locationProvider.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
        } returns task
        every { task.addOnSuccessListener(any()) } answers {
            firstArg<OnSuccessListener<Location?>>().onSuccess(null)
            task
        }

        model.getStopsByCurrentLocation()
        advanceUntilIdle()

        val state = model.stopFinderState
        assertTrue("Expected Error, got $state", state is StopFinderState.Error)
        assertEquals(
            R.string.error_unable_to_retrieve_location,
            (state as StopFinderState.Error).messageRes,
        )
        coVerify(exactly = 0) { tripPlanner.getStopsByLocation(any(), any(), any()) }
    }

    @Test
    fun getStopsByCurrentLocation_withSecurityException_doesNotCrashOrFetch() = runTest {
        every {
            locationProvider.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
        } throws SecurityException("missing permission")

        model.getStopsByCurrentLocation()
        advanceUntilIdle()

        assertTrue(
            "Expected Error, got ${model.stopFinderState}",
            model.stopFinderState is StopFinderState.Error
        )
        coVerify(exactly = 0) { tripPlanner.getStopsByLocation(any(), any(), any()) }
    }

    @Test
    fun onLocationPermissionDenied_whenTemporary_doesNotShowError() {
        model.onLocationPermissionDenied(permanentlyDenied = false)

        assertEquals(StopFinderState.Initial, model.stopFinderState)
    }

    @Test
    fun onLocationPermissionDenied_whenPermanent_setsTappableSettingsError() {
        model.onLocationPermissionDenied(permanentlyDenied = true)

        val state = model.stopFinderState
        assertTrue("Expected Error, got $state", state is StopFinderState.Error)
        state as StopFinderState.Error
        assertEquals(R.string.error_location_permission_denied_tap, state.messageRes)
        assertTrue(state.onClick != null)
    }

    @Test
    fun onResumeFromSettings_afterOpeningSettings_clearsError() {
        mockkObject(PhoneApp.Companion)
        val fakeApp = mockk<PhoneApp>(relaxed = true)
        every { PhoneApp.getInstance() } returns fakeApp

        try {
            model.onLocationPermissionDenied(permanentlyDenied = true)
            (model.stopFinderState as StopFinderState.Error).onClick!!.invoke()

            model.onResumeFromSettings()

            assertEquals(StopFinderState.Initial, model.stopFinderState)
            verify(exactly = 1) { fakeApp.openPermissionSettings() }
        } finally {
            unmockkObject(PhoneApp.Companion)
        }
    }

    @Test
    fun onResumeFromSettings_withoutOpeningSettings_preservesError() {
        model.onLocationPermissionDenied(permanentlyDenied = true)
        val before = model.stopFinderState

        model.onResumeFromSettings()

        assertEquals(before, model.stopFinderState)
    }

    @Test
    fun tryConnect_afterDisconnect_ignoresLateResponse() {
        var pendingCallback: ((ByteArray) -> Unit)? = null
        val job = mockk<Job>(relaxed = true)
        val connectedChanges = mutableListOf<ConnectedState>()
        val reconnectModel = PhoneSettingsModel(
            container = container,
            sendRequest = { _, _, callback ->
                pendingCallback = callback
                job
            },
            checkGps = { true },
            locationProvider = locationProvider,
            onConnectedStateChange = { connectedChanges.add(it) },
        )

        reconnectModel.tryConnect()
        reconnectModel.setConnectedState(ConnectedState.Initial)
        pendingCallback!!.invoke("""{"currentTrip":{"stops":[]},"savedTrips":[],"recentStops":[]}""".toByteArray())

        verify(exactly = 1) { job.cancel(null) }
        assertEquals(ConnectedState.Initial, reconnectModel.wearableConnected)
        assertEquals(listOf<ConnectedState>(ConnectedState.Initial), connectedChanges)
    }

    @Test
    fun parseStopIdFromQrUrl_extractsStopIdAndRejectsInvalidUrls() {
        // Real fixture phone/src/test/resources/bus-qr-code.jpg decoded to stop ID 2150111
        // (Parramatta Station) in the Android 37.2 emulator's ML Kit code scanner.
        assertEquals(
            "2150111",
            PhoneSettingsModel.parseStopIdFromQrUrl("https://transportnsw.info/2150111")
        )
        assertEquals(
            "2150111",
            PhoneSettingsModel.parseStopIdFromQrUrl("https://transportnsw.info/stop?q=2150111")
        )
        assertEquals(
            "2150111",
            PhoneSettingsModel.parseStopIdFromQrUrl("https://transportnsw.info/v2/2026/2150111?ref=1")
        )
        assertEquals(
            null,
            PhoneSettingsModel.parseStopIdFromQrUrl("https://transportnsw.info/v2/2026")
        )
        assertEquals(
            null,
            PhoneSettingsModel.parseStopIdFromQrUrl("https://transportnsw.info/stops/none")
        )
        assertEquals(null, PhoneSettingsModel.parseStopIdFromQrUrl(null))
        assertEquals(null, PhoneSettingsModel.parseStopIdFromQrUrl(""))
    }

    @Test
    fun importFile_resolvesAggregateStopsViaProxy() = runTest {
        val resolver = mockk<TripViewStopResolver>()
        coEvery {
            resolver.resolveStops(listOf(TripViewStopRef("syd-buses", "10031")))
        } returns ResolveTripViewStopsResponse(
            stops = mapOf(
                "syd-buses:10031" to ResolvedTripViewStop(
                    timetable = "syd-buses",
                    id = "10031",
                    status = ResolvedTripViewStop.STATUS_RESOLVED,
                    resolvedId = "214710",
                )
            )
        )
        val importModel = PhoneSettingsModel(
            container = container,
            sendRequest = { _, _, _ -> Job() },
            checkGps = { true },
            locationProvider = locationProvider,
            onConnectedStateChange = {},
            tripViewStopResolver = resolver,
        )
        val payload = """
            {
              "items": [
                {
                  "type": "trip",
                  "segments": [
                    {
                      "src": "Seven Hills, Seven Hills Interchange",
                      "srcId": "10031",
                      "dst": "Parramatta",
                      "dstId": "215020",
                      "timetable": "syd-buses"
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        assertTrue(importModel.importFile(payload))
        assertTrue(importModel.tripViewResolvingStops)
        advanceUntilIdle()

        val imported = importModel.tripViewImportTrips!!.single()
        assertEquals("214710", imported.segments.single().srcId)
        assertTrue(imported.isSupported())
        assertTrue(!importModel.tripViewResolvingStops)
    }

    @Test
    fun importFile_withoutAggregateStops_skipsProxyResolver() = runTest {
        val resolver = mockk<TripViewStopResolver>()
        val importModel = PhoneSettingsModel(
            container = container,
            sendRequest = { _, _, _ -> Job() },
            checkGps = { true },
            locationProvider = locationProvider,
            onConnectedStateChange = {},
            tripViewStopResolver = resolver,
        )
        val payload = """
            {
              "items": [
                {
                  "type": "trip",
                  "segments": [
                    {
                      "src": "Albury",
                      "srcId": "26403",
                      "dst": "Wagga Wagga",
                      "dstId": "26502",
                      "timetable": "syd-buses"
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        assertTrue(importModel.importFile(payload))
        assertTrue(!importModel.tripViewResolvingStops)
        assertTrue(importModel.tripViewImportTrips!!.single().isSupported())
        coVerify(exactly = 0) { resolver.resolveStops(any()) }
    }

    @Test
    fun importFile_whenResolverFails_fallsBackToOriginalTrips() = runTest {
        val resolver = mockk<TripViewStopResolver>()
        coEvery { resolver.resolveStops(any()) } throws java.io.IOException("network error")
        val importModel = PhoneSettingsModel(
            container = container,
            sendRequest = { _, _, _ -> Job() },
            checkGps = { true },
            locationProvider = locationProvider,
            onConnectedStateChange = {},
            tripViewStopResolver = resolver,
        )
        val payload = """
            {
              "items": [
                {
                  "type": "trip",
                  "segments": [
                    {
                      "src": "Seven Hills, Seven Hills Interchange",
                      "srcId": "10031",
                      "dst": "Parramatta",
                      "dstId": "215020",
                      "timetable": "syd-buses"
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        assertTrue(importModel.importFile(payload))
        advanceUntilIdle()

        val imported = importModel.tripViewImportTrips!!.single()
        assertEquals("10031", imported.segments.single().srcId)
        assertTrue(!imported.isSupported())
        assertTrue(!importModel.tripViewResolvingStops)
    }

    @Test
    fun tryConnect_withLegacyWatchPayload_blocksConnectionAndShowsWatchMismatchDialog() {
        var pendingCallback: ((ByteArray) -> Unit)? = null
        val connectedChanges = mutableListOf<ConnectedState>()
        val handshakeModel = PhoneSettingsModel(
            container = container,
            sendRequest = { _, _, callback ->
                pendingCallback = callback
                Job()
            },
            checkGps = { true },
            locationProvider = locationProvider,
            onConnectedStateChange = { connectedChanges.add(it) },
        )

        handshakeModel.tryConnect()
        pendingCallback!!.invoke(
            """{"currentTrip":{"stops":[]},"savedTrips":[],"recentStops":[]}""".toByteArray()
        )

        assertEquals(ConnectedState.Initial, handshakeModel.wearableConnected)
        assertEquals(null, handshakeModel.payload)
        assertEquals(emptyList<ConnectedState>(), connectedChanges)
        assertEquals(
            HandshakeCompatibility.Incompatible.WatchOutOfDate(
                watchProtocolVersion = null,
                watchVersionName = null,
                watchVersionCode = null,
            ),
            handshakeModel.versionMismatch,
        )
        assertTrue(handshakeModel.showMismatchDialog)

        handshakeModel.dismissMismatchDialog()
        assertTrue(!handshakeModel.showMismatchDialog)
        assertTrue(handshakeModel.versionMismatch is HandshakeCompatibility.Incompatible.WatchOutOfDate)
    }

    @Test
    fun tryConnect_whenWatchRequiresNewerPhone_blocksConnectionAndShowsPhoneMismatchDialog() {
        var pendingCallback: ((ByteArray) -> Unit)? = null
        val handshakeModel = PhoneSettingsModel(
            container = container,
            sendRequest = { _, _, callback ->
                pendingCallback = callback
                Job()
            },
            checkGps = { true },
            locationProvider = locationProvider,
            onConnectedStateChange = {},
        )

        handshakeModel.tryConnect()
        pendingCallback!!.invoke(
            """{"currentTrip":{"stops":[]},"savedTrips":[],"recentStops":[],"protocolVersion":3,"minPhoneProtocolVersion":3,"wearVersionCode":114,"wearVersionName":"2026.12.1"}""".toByteArray()
        )

        assertEquals(ConnectedState.Initial, handshakeModel.wearableConnected)
        assertEquals(null, handshakeModel.payload)
        assertEquals(114, handshakeModel.knownWearVersionCode)
        assertEquals(
            HandshakeCompatibility.Incompatible.PhoneOutOfDate(
                requiredPhoneProtocolVersion = 3,
                watchVersionName = "2026.12.1",
                watchVersionCode = 114,
            ),
            handshakeModel.versionMismatch,
        )
        assertTrue(handshakeModel.showMismatchDialog)
    }

    @Test
    fun onMessageReceived_wearHelloMismatchOnLanding_setsMismatchWithoutPoppingDialog() {
        val handshakeModel = PhoneSettingsModel(
            container = container,
            sendRequest = { _, _, _ -> Job() },
            checkGps = { true },
            locationProvider = locationProvider,
            onConnectedStateChange = {},
        )
        val event = mockk<MessageEvent> {
            every { path } returns MessagePayload.WearHello.path
            every { data } returns
                """{"currentTrip":{"stops":[]},"savedTrips":[],"recentStops":[]}""".toByteArray()
        }

        handshakeModel.onMessageReceived(event)

        assertEquals(ConnectedState.Initial, handshakeModel.wearableConnected)
        assertEquals(null, handshakeModel.payload)
        assertTrue(handshakeModel.versionMismatch is HandshakeCompatibility.Incompatible.WatchOutOfDate)
        assertTrue(!handshakeModel.showMismatchDialog)
    }

    @Test
    fun onMessageReceived_wearHelloMismatchWhileConnected_disconnectsAndShowsDialog() {
        var pendingCallback: ((ByteArray) -> Unit)? = null
        val handshakeModel = PhoneSettingsModel(
            container = container,
            sendRequest = { _, _, callback ->
                pendingCallback = callback
                Job()
            },
            checkGps = { true },
            locationProvider = locationProvider,
            onConnectedStateChange = {},
        )

        handshakeModel.tryConnect()
        pendingCallback!!.invoke(
            """{"currentTrip":{"stops":[]},"savedTrips":[],"recentStops":[],"protocolVersion":2,"minPhoneProtocolVersion":2,"wearVersionCode":113,"wearVersionName":"2026.12.0"}""".toByteArray()
        )
        assertTrue(handshakeModel.wearableConnected is ConnectedState.Connected)
        assertEquals(113, handshakeModel.knownWearVersionCode)
        assertEquals(null, handshakeModel.versionMismatch)

        val mismatchEvent = mockk<MessageEvent> {
            every { path } returns MessagePayload.WearHello.path
            every { data } returns
                """{"currentTrip":{"stops":[]},"savedTrips":[],"recentStops":[],"protocolVersion":1,"wearVersionCode":111,"wearVersionName":"1.30.1"}""".toByteArray()
        }
        handshakeModel.onMessageReceived(mismatchEvent)

        assertEquals(ConnectedState.Disconnected, handshakeModel.wearableConnected)
        assertEquals(null, handshakeModel.payload)
        assertEquals(111, handshakeModel.knownWearVersionCode)
        assertTrue(handshakeModel.versionMismatch is HandshakeCompatibility.Incompatible.WatchOutOfDate)
        assertTrue(handshakeModel.showMismatchDialog)
    }

    @Test
    fun tryConnect_afterWatchUpdated_clearsMismatchAndConnects() {
        var pendingCallback: ((ByteArray) -> Unit)? = null
        val handshakeModel = PhoneSettingsModel(
            container = container,
            sendRequest = { _, _, callback ->
                pendingCallback = callback
                Job()
            },
            checkGps = { true },
            locationProvider = locationProvider,
            onConnectedStateChange = {},
        )

        handshakeModel.tryConnect()
        pendingCallback!!.invoke(
            """{"currentTrip":{"stops":[]},"savedTrips":[],"recentStops":[]}""".toByteArray()
        )
        assertTrue(handshakeModel.showMismatchDialog)

        handshakeModel.tryConnect()
        pendingCallback.invoke(
            """{"currentTrip":{"stops":[]},"savedTrips":[],"recentStops":[],"protocolVersion":2,"minPhoneProtocolVersion":2,"wearVersionCode":113,"wearVersionName":"2026.12.0"}""".toByteArray()
        )

        assertTrue(handshakeModel.wearableConnected is ConnectedState.Connected)
        assertTrue(handshakeModel.payload != null)
        assertEquals(null, handshakeModel.versionMismatch)
        assertTrue(!handshakeModel.showMismatchDialog)
        assertEquals(113, handshakeModel.knownWearVersionCode)
    }

    @Test
    fun tryAutoConnect_runsOnceAndUsesSilentSenderWithoutShowingMismatchDialog() {
        var autoConnectCalls = 0
        var manualConnectCalls = 0
        var pendingCallback: ((ByteArray) -> Unit)? = null
        val handshakeModel = PhoneSettingsModel(
            container = container,
            sendRequest = { _, _, callback ->
                manualConnectCalls++
                pendingCallback = callback
                Job()
            },
            checkGps = { true },
            locationProvider = locationProvider,
            onConnectedStateChange = {},
            sendAutoConnectRequest = { _, _, callback ->
                autoConnectCalls++
                pendingCallback = callback
                Job()
            },
        )

        handshakeModel.tryAutoConnect()
        assertEquals(1, autoConnectCalls)
        assertEquals(0, manualConnectCalls)

        val legacyPayload =
            """{"currentTrip":{"stops":[]},"savedTrips":[],"recentStops":[]}""".toByteArray()
        pendingCallback!!.invoke(legacyPayload)
        assertTrue(handshakeModel.versionMismatch is HandshakeCompatibility.Incompatible.WatchOutOfDate)
        assertTrue(!handshakeModel.showMismatchDialog)

        handshakeModel.tryAutoConnect()
        assertEquals(1, autoConnectCalls)
        assertEquals(0, manualConnectCalls)

        handshakeModel.tryConnect()
        assertEquals(1, manualConnectCalls)
        pendingCallback.invoke(legacyPayload)
        assertTrue(handshakeModel.showMismatchDialog)
    }

    @Test
    fun tryAutoConnect_whenVersionMismatchAlreadyKnown_doesNotSendRequest() {
        var autoConnectCalls = 0
        val handshakeModel = PhoneSettingsModel(
            container = container,
            sendRequest = { _, _, _ -> Job() },
            checkGps = { true },
            locationProvider = locationProvider,
            onConnectedStateChange = {},
            sendAutoConnectRequest = { _, _, _ ->
                autoConnectCalls++
                Job()
            },
        )
        val event = mockk<MessageEvent> {
            every { path } returns MessagePayload.WearHello.path
            every { data } returns
                """{"currentTrip":{"stops":[]},"savedTrips":[],"recentStops":[]}""".toByteArray()
        }

        handshakeModel.onMessageReceived(event)
        handshakeModel.tryAutoConnect()

        assertEquals(0, autoConnectCalls)
        assertTrue(handshakeModel.versionMismatch is HandshakeCompatibility.Incompatible.WatchOutOfDate)
    }

    @Test
    fun tryLoadPayload_whenAlreadyConnected_doesNotEmitDuplicateConnectedState() {
        var pendingCallback: ((ByteArray) -> Unit)? = null
        val connectedChanges = mutableListOf<ConnectedState>()
        val handshakeModel = PhoneSettingsModel(
            container = container,
            sendRequest = { _, _, callback ->
                pendingCallback = callback
                Job()
            },
            checkGps = { true },
            locationProvider = locationProvider,
            onConnectedStateChange = { connectedChanges.add(it) },
        )
        val compatiblePayload =
            """{"currentTrip":{"stops":[]},"savedTrips":[],"recentStops":[],"protocolVersion":2,"minPhoneProtocolVersion":2,"wearVersionCode":113,"wearVersionName":"2026.12.0"}""".toByteArray()

        handshakeModel.tryConnect()
        pendingCallback!!.invoke(compatiblePayload)
        assertEquals(1, connectedChanges.size)
        assertTrue(connectedChanges.single() is ConnectedState.Connected)

        val wearHello = mockk<MessageEvent> {
            every { path } returns MessagePayload.WearHello.path
            every { data } returns compatiblePayload
        }
        handshakeModel.onMessageReceived(wearHello)
        assertEquals(1, connectedChanges.size)
    }

    @Test
    fun tryConnect_whenAlreadyConnected_emitsConnectedStateForManualReconnect() {
        var pendingCallback: ((ByteArray) -> Unit)? = null
        val connectedChanges = mutableListOf<ConnectedState>()
        val handshakeModel = PhoneSettingsModel(
            container = container,
            sendRequest = { _, _, callback ->
                pendingCallback = callback
                Job()
            },
            checkGps = { true },
            locationProvider = locationProvider,
            onConnectedStateChange = { connectedChanges.add(it) },
        )
        val compatiblePayload =
            """{"currentTrip":{"stops":[]},"savedTrips":[],"recentStops":[],"protocolVersion":2,"minPhoneProtocolVersion":2,"wearVersionCode":113,"wearVersionName":"2026.12.0"}""".toByteArray()

        handshakeModel.tryConnect()
        pendingCallback!!.invoke(compatiblePayload)
        assertEquals(1, connectedChanges.size)
        assertTrue(handshakeModel.wearableConnected is ConnectedState.Connected)

        handshakeModel.tryConnect()
        pendingCallback!!.invoke(compatiblePayload)
        assertEquals(2, connectedChanges.size)
        assertTrue(connectedChanges.last() is ConnectedState.Connected)
        assertTrue(handshakeModel.wearableConnected is ConnectedState.Connected)
    }

    @Test
    fun tryConnect_twoResponsesInOneAttempt_emitsConnectedStateOnce() {
        var pendingCallback: ((ByteArray) -> Unit)? = null
        val connectedChanges = mutableListOf<ConnectedState>()
        val handshakeModel = PhoneSettingsModel(
            container = container,
            sendRequest = { _, _, callback ->
                pendingCallback = callback
                Job()
            },
            checkGps = { true },
            locationProvider = locationProvider,
            onConnectedStateChange = { connectedChanges.add(it) },
        )
        val compatiblePayload =
            """{"currentTrip":{"stops":[]},"savedTrips":[],"recentStops":[],"protocolVersion":2,"minPhoneProtocolVersion":2,"wearVersionCode":113,"wearVersionName":"2026.12.0"}""".toByteArray()

        handshakeModel.tryConnect()
        pendingCallback!!.invoke(compatiblePayload)
        pendingCallback!!.invoke(compatiblePayload)
        assertEquals(1, connectedChanges.size)
        assertTrue(connectedChanges.single() is ConnectedState.Connected)

        handshakeModel.tryConnect()
        pendingCallback!!.invoke(compatiblePayload)
        pendingCallback!!.invoke(compatiblePayload)
        assertEquals(2, connectedChanges.size)
        assertTrue(connectedChanges.last() is ConnectedState.Connected)
    }

    @Test
    fun tryAutoConnect_afterUnsolicitedCompatibleHelloAndDisconnect_doesNotReconnect() {
        var autoConnectCalls = 0
        val handshakeModel = PhoneSettingsModel(
            container = container,
            sendRequest = { _, _, _ -> Job() },
            checkGps = { true },
            locationProvider = locationProvider,
            onConnectedStateChange = {},
            sendAutoConnectRequest = { _, _, _ ->
                autoConnectCalls++
                Job()
            },
        )
        val legacyHello = mockk<MessageEvent> {
            every { path } returns MessagePayload.WearHello.path
            every { data } returns
                """{"currentTrip":{"stops":[]},"savedTrips":[],"recentStops":[]}""".toByteArray()
        }
        val compatibleHello = mockk<MessageEvent> {
            every { path } returns MessagePayload.WearHello.path
            every { data } returns
                """{"currentTrip":{"stops":[]},"savedTrips":[],"recentStops":[],"protocolVersion":2,"minPhoneProtocolVersion":2,"wearVersionCode":113,"wearVersionName":"2026.12.0"}""".toByteArray()
        }

        // Step 1: Legacy hello establishes mismatch, so tryAutoConnect skips.
        handshakeModel.onMessageReceived(legacyHello)
        handshakeModel.tryAutoConnect()
        assertEquals(0, autoConnectCalls)

        // Step 2: Watch updates and sends a compatible unsolicited hello.
        handshakeModel.onMessageReceived(compatibleHello)
        assertTrue(handshakeModel.wearableConnected is ConnectedState.Connected)

        // Step 3: User explicitly disconnects (sets Initial) and returns to LandingScreen.
        handshakeModel.setConnectedState(ConnectedState.Initial)
        handshakeModel.tryAutoConnect()

        // Step 4: Auto-connect must not re-fire after an explicit disconnect.
        assertEquals(0, autoConnectCalls)
        assertEquals(ConnectedState.Initial, handshakeModel.wearableConnected)
    }
}
