package com.samleatherdale.tripwatch.phone.screenshots

import android.app.Application
import android.content.ComponentName
import android.graphics.BitmapFactory
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureRoboImage
import com.samleatherdale.tripwatch.common.model.GenericStopFinderResponse
import com.samleatherdale.tripwatch.common.model.HandshakeCompatibility
import com.samleatherdale.tripwatch.common.model.TripStopType
import com.samleatherdale.tripwatch.common.model.mocks.DocsFixtures
import com.samleatherdale.tripwatch.phone.model.TripViewItem
import com.samleatherdale.tripwatch.phone.model.TripViewSegment
import com.samleatherdale.tripwatch.phone.ui.activity.main.ConnectedState
import com.samleatherdale.tripwatch.phone.ui.activity.main.LandingScreen
import com.samleatherdale.tripwatch.phone.ui.activity.main.MockPhoneSettingsModel
import com.samleatherdale.tripwatch.phone.ui.activity.main.PhoneManageTripScreen
import com.samleatherdale.tripwatch.phone.ui.activity.main.PhoneStopSelectionScreen
import com.samleatherdale.tripwatch.phone.ui.activity.main.PhoneTripImportSelectScreen
import com.samleatherdale.tripwatch.phone.ui.activity.main.PhoneTripImportStartScreen
import com.samleatherdale.tripwatch.phone.ui.activity.main.StopFinderState
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme
import com.samleatherdale.tripwatch.phone.util.logEvent
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.NonCancellable
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.Locale
import java.util.TimeZone

/**
 * Generates deterministic phone companion screenshots (1440x2560, dark theme)
 * for TripWatch help documentation.
 *
 * Run:
 *   ./gradlew :phone:recordRoborazziLiteDebug --tests '*DocsPhoneScreenshotsTest'
 *
 * Override output directory via system property:
 *   -Ddocs.screenshot.dir=/path/to/export
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    application = Application::class,
    qualifiers = "en-rAU-w360dp-h640dp-xxxhdpi",
    sdk = [35],
)
class DocsPhoneScreenshotsTest {
    @get:Rule(order = 0)
    val registerComponentActivityRule = object : TestWatcher() {
        override fun starting(description: Description) {
            val app = ApplicationProvider.getApplicationContext<Application>()
            Shadows.shadowOf(app.packageManager).addActivityIfNotPresent(
                ComponentName(app.packageName, ComponentActivity::class.java.name)
            )
        }
    }

    @get:Rule(order = 1)
    val composeRule = createComposeRule()

    private val outputDir: File by lazy {
        File(System.getProperty("docs.screenshot.dir") ?: "build/outputs/docs-screenshots").apply {
            mkdirs()
        }
    }

    private lateinit var originalTimeZone: TimeZone
    private lateinit var originalLocale: Locale

    @Before
    fun setUp() {
        originalTimeZone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone(DocsFixtures.SYDNEY_ZONE))
        originalLocale = Locale.getDefault()
        Locale.setDefault(Locale.forLanguageTag("en-AU"))

        mockkStatic(::logEvent)
        every { logEvent(any(), any()) } returns Unit

        mockkStatic(ZonedDateTime::class)
        every { ZonedDateTime.now() } returns DocsFixtures.NOW

        mockkStatic(LocalDateTime::class)
        every { LocalDateTime.now() } returns DocsFixtures.NOW_LOCAL_DATE_TIME

        mockkStatic(LocalDate::class)
        every { LocalDate.now() } returns DocsFixtures.NOW_LOCAL_DATE

        mockkStatic(LocalTime::class)
        every { LocalTime.now() } returns DocsFixtures.NOW_LOCAL_TIME
    }

    @After
    fun tearDown() {
        Locale.setDefault(originalLocale)
        TimeZone.setDefault(originalTimeZone)
        unmockkStatic(LocalTime::class)
        unmockkStatic(LocalDate::class)
        unmockkStatic(LocalDateTime::class)
        unmockkStatic(ZonedDateTime::class)
        unmockkStatic(::logEvent)
    }

    @Composable
    private fun DarkScreen(content: @Composable () -> Unit) {
        TripWatchTheme(darkTheme = true) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
            ) {
                content()
            }
        }
    }

    private fun capture(filename: String) {
        composeRule.onRoot().captureRoboImage(
            filePath = File(outputDir, filename).path,
        )
    }

    @Composable
    private fun ProductionAppIcon() {
        val bitmap = remember {
            val iconFile = File(
                System.getProperty("docs.prod.icon.path")
                    ?: "../fastlane/metadata/android/en-AU/images/icon.png"
            )
            check(iconFile.isFile) { "Missing production icon at ${iconFile.absolutePath}" }
            checkNotNull(BitmapFactory.decodeFile(iconFile.absolutePath)) {
                "Failed to decode production icon at ${iconFile.absolutePath}"
            }.asImageBitmap()
        }
        Image(
            bitmap = bitmap,
            contentDescription = "App icon",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }

    @Test
    fun phoneLanding() {
        composeRule.setContent {
            DarkScreen {
                LandingScreen(
                    model = MockPhoneSettingsModel(
                        wearableConnected = ConnectedState.Connected(),
                        knownWearVersionCode = 115,
                    ),
                    onConnect = {},
                    onRemoteInstall = {},
                    isInstalled = true,
                    phoneVersionCode = 1115,
                    appIcon = { ProductionAppIcon() },
                )
            }
        }
        capture("phone-landing.png")
    }

    @Test
    fun phoneLandingOutOfDate() {
        composeRule.setContent {
            DarkScreen {
                LandingScreen(
                    model = MockPhoneSettingsModel(
                        wearableConnected = ConnectedState.Disconnected,
                        versionMismatch = HandshakeCompatibility.Incompatible.WatchOutOfDate(
                            watchProtocolVersion = null,
                            watchVersionName = "2026.10.1",
                        ),
                        showMismatchDialog = true,
                        knownWearVersionCode = 112,
                    ),
                    onConnect = {},
                    onRemoteInstall = {},
                    isInstalled = true,
                    phoneVersionCode = 1115,
                    appIcon = { ProductionAppIcon() },
                )
            }
        }
        capture("phone-landing-out-of-date.png")
    }

    @Test
    fun phoneManageTrips() {
        composeRule.setContent {
            DarkScreen {
                PhoneManageTripScreen(
                    model = MockPhoneSettingsModel(
                        wearableConnected = ConnectedState.Connected(),
                        payload = DocsFixtures.phonePayload,
                    ),
                    onEditStop = {},
                    onImport = {},
                )
            }
        }
        capture("phone-manage-trips.png")
    }

    @Test
    fun phoneManageTripsModes() {
        composeRule.setContent {
            DarkScreen {
                PhoneManageTripScreen(
                    model = MockPhoneSettingsModel(
                        wearableConnected = ConnectedState.Connected(),
                        payload = DocsFixtures.phonePayload,
                    ),
                    onEditStop = {},
                    onImport = {},
                    initialExpandedModeStopIdx = 0,
                )
            }
        }
        capture("phone-manage-trips-modes.png")
    }

    @Test
    fun phoneStopSelection() {
        composeRule.setContent {
            DarkScreen {
                PhoneStopSelectionScreen(
                    model = MockPhoneSettingsModel(
                        wearableConnected = ConnectedState.Connected(),
                        stopFinderState = StopFinderState.Success(
                            response = GenericStopFinderResponse(
                                locations = DocsFixtures.searchResultStops,
                                initialLength = DocsFixtures.searchResultStops.size,
                            ),
                            search = "Station",
                        ),
                    ),
                    onChange = {},
                    onClose = {},
                    stopType = TripStopType.ORIGIN,
                    stopIdx = 0,
                    recentStops = DocsFixtures.recentStops,
                )
            }
        }
        capture("phone-stop-selection.png")
    }

    @Test
    fun phoneTripViewImportStart() {
        composeRule.setContent {
            DarkScreen {
                PhoneTripImportStartScreen(
                    onPickFileLocal = {},
                    onPickFileWeb = {},
                )
            }
        }
        capture("phone-tripview-import-start.png")
    }

    @Test
    fun phoneTripViewImportSelect() {
        val busLightRailTrip = TripViewItem.Trip(
            groupName = "Work Commute",
            segments = listOf(
                TripViewSegment(
                    src = "Rouse Hill Station",
                    srcId = "2155384",
                    dst = "Westmead",
                    dstId = "10101714",
                    timetable = "syd-buses",
                    srcResolvedSupported = true,
                    dstResolvedSupported = true,
                    srcResolvedName = "Rouse Hill Station",
                    dstResolvedName = "Westmead Childrens Hospital",
                ),
                TripViewSegment(
                    src = "Westmead",
                    srcId = "10101714",
                    dst = "Parramatta Square",
                    dstId = "215020",
                    timetable = "syd-lightrail",
                    srcResolvedSupported = true,
                    dstResolvedSupported = true,
                    srcResolvedName = "Childrens Hospital Light Rail",
                    dstResolvedName = "Parramatta Square",
                ),
            ),
        )
        val duplicateTrip = TripViewItem.Trip(
            groupName = "Work Commute",
            userSrcName = "Home",
            userDstName = "Office",
            segments = listOf(
                TripViewSegment(
                    src = "Parramatta",
                    srcId = "215020",
                    dst = "Epping",
                    dstId = "212110",
                    timetable = "syd-trains",
                    srcResolvedSupported = true,
                    dstResolvedSupported = true,
                    srcResolvedName = "Parramatta Station",
                    dstResolvedName = "Epping Station",
                ),
                TripViewSegment(
                    src = "Epping",
                    srcId = "212110",
                    dst = "Chatswood",
                    dstId = "206710",
                    timetable = "syd-trains",
                    srcResolvedSupported = true,
                    dstResolvedSupported = true,
                    srcResolvedName = "Epping Station",
                    dstResolvedName = "Chatswood Station",
                ),
            ),
        )
        val ferryTrip = TripViewItem.Trip(
            groupName = "Weekend",
            segments = listOf(
                TripViewSegment(
                    src = "Rydalmere Wharf",
                    srcId = "211655",
                    dst = "Circular Quay",
                    dstId = "200020",
                    timetable = "syd-ferries",
                    srcResolvedSupported = true,
                    dstResolvedSupported = true,
                    srcResolvedName = "Rydalmere Wharf",
                    dstResolvedName = "Circular Quay Wharf 5",
                ),
            ),
        )
        composeRule.setContent {
            DarkScreen {
                PhoneTripImportSelectScreen(
                    trips = listOf(busLightRailTrip, duplicateTrip, ferryTrip),
                    importError = null,
                    onImportTrips = { NonCancellable },
                    onBack = {},
                    existingTrips = listOf(DocsFixtures.multiLegSavedTrip),
                    initialShowAlreadyImported = true,
                    initialShowUnsupportedDialog = false,
                    initialSelectedTrips = setOf(busLightRailTrip, ferryTrip),
                )
            }
        }
        capture("phone-tripview-import-select.png")
    }
}
