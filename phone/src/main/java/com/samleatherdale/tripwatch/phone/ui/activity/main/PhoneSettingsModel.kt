package com.samleatherdale.tripwatch.phone.ui.activity.main

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import com.samleatherdale.tripwatch.phone.R
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.MessageEvent
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.samleatherdale.tripwatch.common.model.*
import com.samleatherdale.tripwatch.common.model.mocks.mockPayload
import com.samleatherdale.tripwatch.common.network.AppContainer
import com.samleatherdale.tripwatch.common.util.AppJson
import com.samleatherdale.tripwatch.phone.PhoneApp
import com.samleatherdale.tripwatch.phone.model.ProxyTripViewStopResolver
import com.samleatherdale.tripwatch.phone.model.TripViewImport
import com.samleatherdale.tripwatch.phone.model.TripViewItem
import com.samleatherdale.tripwatch.phone.model.TripViewStopResolver
import com.samleatherdale.tripwatch.phone.model.applyStopResolutions
import com.samleatherdale.tripwatch.phone.model.collectCandidateStops
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import java.util.Date

sealed interface StopFinderState {
    data class Success(
        val response: GenericStopFinderResponse,
        val search: String,
        val timestamp: String = Date().time.toString()
    ) : StopFinderState

    data class Error(
        val e: Exception,
        val message: String? = null,
        val onClick: (() -> Unit)? = null,
    ) : StopFinderState
    data object Loading : StopFinderState
    data object Initial : StopFinderState
}

sealed interface ConnectedState {
    data object Initial : ConnectedState
    data class Connected(val timestamp: String = Date().toString()) : ConnectedState
    data object Disconnected : ConnectedState
}

interface PhoneSettingsModelInterface {
    var payload: WearHelloPayload?
    var stopFinderState: StopFinderState
    var syncsInProgress: Int
    var wearableConnected: ConnectedState
    val versionMismatch: HandshakeCompatibility.Incompatible? get() = null
    val showMismatchDialog: Boolean get() = false
    val knownWearVersionCode: Int? get() = null
    val checkGps: () -> Boolean
    fun dismissMismatchDialog() {}
    fun updateScheduleSettings(settings: ScheduledTripSettings?)
    fun setConnectedState(state: ConnectedState)
    suspend fun getStops(search: String, excludedModes: Set<String> = emptySet())
    suspend fun fetchStopModes(stopId: String): List<Int>? = null
    fun selectTrip(trip: SavedTrip)
    fun addTrip(trip: SavedTrip)
    fun updateTrip(trip: SavedTrip, id: String?)
    fun deleteTrip(trip: SavedTrip)
    fun scanQrCode(context: Context)
    fun getStopsByCurrentLocation(excludedModes: Set<String> = emptySet()) {}
    fun onLocationPermissionDenied(permanentlyDenied: Boolean) {}
    fun onResumeFromSettings() {}
}

class PhoneSettingsModel(
    private val container: AppContainer,
    private val sendRequest: (path: String, byteArray: ByteArray, callback: (response: ByteArray) -> Unit) -> Job,
    override val checkGps: () -> Boolean,
    private val locationProvider: FusedLocationProviderClient,
    private val onConnectedStateChange: (state: ConnectedState) -> Unit,
    private val tripViewStopResolver: TripViewStopResolver? = null,
    private val sendAutoConnectRequest: ((path: String, byteArray: ByteArray, callback: (response: ByteArray) -> Unit) -> Job)? = null,
) :
    ViewModel(),
    MessageClient.OnMessageReceivedListener,
    PhoneSettingsModelInterface {
    override var payload: WearHelloPayload? by mutableStateOf(null)
    override var stopFinderState: StopFinderState by mutableStateOf(StopFinderState.Initial)
    override var syncsInProgress: Int by mutableIntStateOf(0)
    override var wearableConnected: ConnectedState by mutableStateOf(ConnectedState.Initial)
    override var versionMismatch: HandshakeCompatibility.Incompatible? by mutableStateOf(null)
        private set
    override var showMismatchDialog: Boolean by mutableStateOf(false)
        private set
    override var knownWearVersionCode: Int? by mutableStateOf(null)
        private set
    var startDestination: PhoneRoute? = null
    var tripViewImportTrips: List<TripViewItem.Trip>? by mutableStateOf(null)
    var tripViewImportError: String? by mutableStateOf(null)
    var tripViewResolvingStops: Boolean by mutableStateOf(false)
    private var tripViewImportGeneration = 0

    private val stopResolver: TripViewStopResolver by lazy {
        tripViewStopResolver ?: ProxyTripViewStopResolver(client)
    }

    private val json: Json = AppJson

    private val client by lazy {
        okhttp3.OkHttpClient.Builder()
            .addInterceptor(
                okhttp3.logging.HttpLoggingInterceptor().apply {
                    level = okhttp3.logging.HttpLoggingInterceptor.Level.BASIC
                }
            ).build()

    }

    companion object {
        const val TAG = "PhoneSettingsModel"
        private val STOP_ID_REGEX = Regex("""\b(\d{5,})\b""")

        internal fun parseStopIdFromQrUrl(url: String?): String? {
            if (url == null) return null
            return STOP_ID_REGEX.find(url)?.groupValues?.get(1)
        }
    }

    /**
     * Resolves a user-facing string when [PhoneApp] is initialized.
     * Unit tests that construct this model without an Application keep the English fallback.
     */
    private fun uiString(@StringRes id: Int, fallback: String): String {
        return runCatching {
            PhoneApp.getInstance().getString(id).ifEmpty { fallback }
        }.getOrDefault(fallback)
    }

    override suspend fun getStops(search: String, excludedModes: Set<String>) {
        stopFinderState = StopFinderState.Loading
        stopFinderState = try {
            StopFinderState.Success(
                container.tripPlanner.getStops(search, excludedModes),
                search
            )
        } catch (e: IOException) {
            Log.e(TAG, e.toString())
            StopFinderState.Error(e)
        } catch (e: HttpException) {
            Log.e(TAG, e.toString())
            StopFinderState.Error(e)
        }
    }

    override suspend fun fetchStopModes(stopId: String): List<Int>? {
        return try {
            val response = container.tripPlanner.getStops(stopId, emptySet())
            val match = response.locations.firstOrNull { it.id == stopId }
                ?: response.locations.firstOrNull()
            match?.transportModes?.takeIf { it.isNotEmpty() }
        } catch (e: IOException) {
            Log.e(TAG, "Failed to fetch modes for $stopId: $e")
            null
        } catch (e: HttpException) {
            Log.e(TAG, "Failed to fetch modes for $stopId: $e")
            null
        }
    }

    private var connectAttemptJob: Job? = null
    private var connectGeneration: Int = 0
    private var hasAttemptedAutoConnect: Boolean = false

    override fun setConnectedState(state: ConnectedState) {
        if (state !is ConnectedState.Connected) {
            connectGeneration++
            connectAttemptJob?.cancel()
            connectAttemptJob = null
        }
        wearableConnected = state
        onConnectedStateChange(state)
    }

    override fun onMessageReceived(messageEvent: MessageEvent) {
        val path = messageEvent.path
        Log.d("PhoneMsgRecv", path)
        when (path) {
            MessagePayload.WearHello.path -> {
                tryLoadPayload(messageEvent.data)
            }

            MessagePayload.WearClose.path -> {
                setConnectedState(ConnectedState.Disconnected)
            }
        }
    }

    @IgnorableReturnValue
    private fun dispatchRequest(
        path: String,
        byteArray: ByteArray,
        callback: (response: ByteArray) -> Unit
    ): Job = sendRequest(path, byteArray, callback)

    override fun dismissMismatchDialog() {
        showMismatchDialog = false
    }

    fun tryAutoConnect() {
        if (hasAttemptedAutoConnect) return
        if (wearableConnected !is ConnectedState.Initial) return
        if (versionMismatch != null) return
        hasAttemptedAutoConnect = true
        tryConnect(isAutoConnect = true)
    }

    fun tryConnect(isAutoConnect: Boolean = false) {
        val generation = ++connectGeneration
        connectAttemptJob?.cancel()
        val requestSender = if (isAutoConnect && sendAutoConnectRequest != null) {
            sendAutoConnectRequest
        } else {
            sendRequest
        }
        connectAttemptJob = requestSender(
            MessagePayload.PhoneHello.path,
            byteArrayOf()
        ) {
            if (generation == connectGeneration) {
                tryLoadPayload(it, isConnectAttempt = !isAutoConnect)
            }
        }
    }

    private fun tryLoadPayload(bytes: ByteArray, isConnectAttempt: Boolean = false) {
        val data = String(bytes)
        Log.d(TAG, "Received payload\n$data")
        val decoded = try {
            json.decodeFromString<WearHelloPayload>(data)
        } catch (e: IllegalArgumentException) {
            Log.e(TAG, e.toString())
            Toast(PhoneApp.getInstance())
                .apply {
                    setText(
                        uiString(
                            R.string.error_invalid_watch_data,
                            "Invalid data, make sure watch app is up to date."
                        )
                    )
                    duration = Toast.LENGTH_LONG
                }
                .show()
            return
        }

        knownWearVersionCode = decoded.wearVersionCode
        when (val compatibility = checkHandshakeCompatibility(decoded)) {
            HandshakeCompatibility.Compatible -> {
                hasAttemptedAutoConnect = true
                versionMismatch = null
                showMismatchDialog = false
                payload = decoded
                if (wearableConnected !is ConnectedState.Connected) {
                    setConnectedState(ConnectedState.Connected())
                }
            }

            is HandshakeCompatibility.Incompatible -> {
                val wasConnected = wearableConnected is ConnectedState.Connected
                versionMismatch = compatibility
                if (isConnectAttempt || wasConnected) {
                    showMismatchDialog = true
                }
                if (wasConnected) {
                    payload = null
                    setConnectedState(ConnectedState.Disconnected)
                }
                Log.w(TAG, "Blocked Phone–Wear connection due to version mismatch: $compatibility")
            }
        }
    }

    override fun selectTrip(trip: SavedTrip) {
        dispatchRequest(
            "${MessagePayload.SelectTrip.path}/${trip.getId()}",
            byteArrayOf()
        ) {
            tryLoadPayload(it)
        }
    }

    override fun addTrip(trip: SavedTrip) {
        dispatchRequest(
            MessagePayload.AddTrip.path,
            Json.encodeToString(trip).toByteArray()
        ) {
            tryLoadPayload(it)
        }
    }

    fun importTrips(trips: List<TripViewItem.Trip>, callback: () -> Unit): Job {
        val savedTrips = trips.map { it.toSavedTrip() }
        return dispatchRequest(
            MessagePayload.ImportTrips.path,
            Json.encodeToString(savedTrips).toByteArray()
        ) {
            tryLoadPayload(it)
            callback()
        }
    }

    override fun updateTrip(trip: SavedTrip, id: String?) {
        dispatchRequest(
            "${MessagePayload.UpdateTrip.path}${if (id != null) "/$id" else ""}",
            Json.encodeToString(trip).toByteArray()
        ) {
            tryLoadPayload(it)
        }
    }

    override fun deleteTrip(trip: SavedTrip) {
        dispatchRequest(
            "${MessagePayload.DeleteTrip.path}/${trip.getId()}",
            byteArrayOf()
        ) {
            tryLoadPayload(it)
        }
    }

    override fun updateScheduleSettings(settings: ScheduledTripSettings?) {
        dispatchRequest(
            MessagePayload.UpdateSchedule.path,
            Json.encodeToString(settings).toByteArray()
        ) {
            tryLoadPayload(it)
        }
    }

    override fun getStopsByCurrentLocation(excludedModes: Set<String>) {
        getStopsByGps(excludedModes)
    }

    private var awaitingLocationSettingsReturn = false

    override fun onLocationPermissionDenied(permanentlyDenied: Boolean) {
        if (!permanentlyDenied) return
        stopFinderState = StopFinderState.Error(
            Exception("Location permission denied"),
            uiString(
                R.string.error_location_permission_denied_tap,
                "Location permission denied - tap to fix"
            ),
            onClick = {
                awaitingLocationSettingsReturn = true
                PhoneApp.getInstance().openPermissionSettings()
            },
        )
    }

    override fun onResumeFromSettings() {
        if (awaitingLocationSettingsReturn) {
            awaitingLocationSettingsReturn = false
            stopFinderState = StopFinderState.Initial
        }
    }

    private fun getStopsByGps(excludedModes: Set<String> = emptySet()) {
        stopFinderState = StopFinderState.Loading
        try {
            locationProvider.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener { location ->
                    if (location != null) {
                        Log.i("LocationPermission", "Successfully retrieved location")
                        getStopsByLocation(
                            latitude = location.latitude.toString(),
                            longitude = location.longitude.toString(),
                            excludedModes = excludedModes
                        )
                    } else {
                        stopFinderState =
                            StopFinderState.Error(
                                Exception(
                                    uiString(
                                        R.string.error_unable_to_retrieve_location,
                                        "Unable to retrieve location."
                                    )
                                )
                            )
                    }
                }
        } catch (e: SecurityException) {
            // This shouldn't happen as we check for permissions above
            Log.e(
                "LocationPermission",
                e.message ?: "Attempted to access location without permission"
            )
            stopFinderState = StopFinderState.Error(
                e,
                uiString(
                    R.string.error_location_permission_required,
                    "Location permission is required to find nearby stops."
                ),
            )
        }
    }

    private fun getStopsByLocation(
        latitude: String,
        longitude: String,
        excludedModes: Set<String>
    ) {
        viewModelScope.launch {
            stopFinderState = try {
                StopFinderState.Success(
                    container.tripPlanner.getStopsByLocation(
                        latitude = latitude,
                        longitude = longitude,
                        excludedModes = excludedModes
                    ),
                    "$latitude:$longitude"
                )
            } catch (e: IOException) {
                Log.e(TAG, e.toString())
                StopFinderState.Error(e)
            } catch (e: HttpException) {
                Log.e(TAG, e.toString())
                StopFinderState.Error(e)
            }
        }
    }

    override fun scanQrCode(context: Context) {
        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_QR_CODE
            )
            .enableAutoZoom()
            .build()
        val scanner = GmsBarcodeScanning.getClient(context, options)
        scanner.startScan()
            .addOnSuccessListener { barcode ->
                val match = parseStopIdFromQrUrl(barcode?.url?.url)
                if (match != null) {
                    viewModelScope.launch {
                        getStops(match)
                    }
                } else {
                    stopFinderState =
                        StopFinderState.Error(
                            Exception(),
                            uiString(
                                R.string.error_invalid_tfnsw_qr,
                                "Invalid TfNSW bus stop QR code"
                            )
                        )
                }
            }
            .addOnFailureListener {
                stopFinderState = StopFinderState.Error(
                    it,
                    uiString(R.string.error_failed_scan_qr, "Failed to scan QR code")
                )
            }
    }

    fun importRemoteFile(url: String) {
        // Fetch remote URL with OkHttp
        val request = okhttp3.Request.Builder()
            .url(url)
            .build()

        fun onFailure(message: String? = null) {
            tripViewImportError = message ?: uiString(
                R.string.error_failed_import_file,
                "Failed to import file."
            )
        }

        client.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: IOException) {
                Log.e(TAG, e.toString())
                onFailure()
            }

            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                if (response.isSuccessful) {
                    val body = response.body.string().ifEmpty { null }
                    if (body != null) {
                        importFile(body)
                    } else {
                        Log.e(TAG, "Empty response body")
                        onFailure(
                            uiString(R.string.error_empty_response_body, "Empty response body")
                        )
                    }
                } else {
                    Log.e(TAG, "Unexpected response code ${response.code}")
                    onFailure()
                }
            }
        })
    }

    fun importFile(file: String): Boolean {
        try {
            val generation = ++tripViewImportGeneration
            val tripViewImport = json.decodeFromString<TripViewImport>(file)
            val trips = tripViewImport.getTripList()
            tripViewImportError = null
            val candidates = trips.collectCandidateStops()
            if (candidates.isEmpty()) {
                tripViewResolvingStops = false
                tripViewImportTrips = trips
                return true
            }

            tripViewImportTrips = null
            tripViewResolvingStops = true
            viewModelScope.launch {
                try {
                    val response = stopResolver.resolveStops(candidates)
                    if (generation == tripViewImportGeneration) {
                        tripViewImportTrips = trips.applyStopResolutions(response.stops)
                    }
                } catch (e: IOException) {
                    Log.e(TAG, "Failed to resolve TripView stops: $e")
                    if (generation == tripViewImportGeneration) {
                        tripViewImportTrips = trips
                    }
                } catch (e: SerializationException) {
                    Log.e(TAG, "Failed to decode TripView stop resolutions: $e")
                    if (generation == tripViewImportGeneration) {
                        tripViewImportTrips = trips
                    }
                } finally {
                    if (generation == tripViewImportGeneration) {
                        tripViewResolvingStops = false
                    }
                }
            }
            return true
        } catch (_: SerializationException) {
            tripViewResolvingStops = false
            tripViewImportError = uiString(
                R.string.error_failed_decode_import,
                "Failed to decode import file."
            )
        }
        return false
    }

}

class MockPhoneSettingsModel(
    override var payload: WearHelloPayload? = mockPayload,
    override var stopFinderState: StopFinderState = StopFinderState.Initial,
    override var wearableConnected: ConnectedState = ConnectedState.Initial,
    override var syncsInProgress: Int = 0,
    override val versionMismatch: HandshakeCompatibility.Incompatible? = null,
    override val showMismatchDialog: Boolean = false,
    override val knownWearVersionCode: Int? = null,
    override val checkGps: () -> Boolean = { true },
) : PhoneSettingsModelInterface {
    override fun updateScheduleSettings(settings: ScheduledTripSettings?) =
        throw NotImplementedError()

    override fun setConnectedState(state: ConnectedState) = throw NotImplementedError()

    override suspend fun getStops(search: String, excludedModes: Set<String>) = throw NotImplementedError()

    override fun selectTrip(trip: SavedTrip) = throw NotImplementedError()

    override fun addTrip(trip: SavedTrip) = throw NotImplementedError()

    override fun updateTrip(trip: SavedTrip, id: String?) = throw NotImplementedError()

    override fun deleteTrip(trip: SavedTrip) = throw NotImplementedError()

    override fun scanQrCode(context: Context) = throw NotImplementedError()

}
