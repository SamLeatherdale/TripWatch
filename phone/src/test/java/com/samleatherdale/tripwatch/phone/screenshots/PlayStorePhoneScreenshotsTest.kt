package com.samleatherdale.tripwatch.phone.screenshots

import android.app.Application
import android.content.ComponentName
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureRoboImage
import com.samleatherdale.tripwatch.common.model.GenericStopFinderResponse
import com.samleatherdale.tripwatch.common.model.TripStopType
import com.samleatherdale.tripwatch.common.model.mocks.stopCentral
import com.samleatherdale.tripwatch.common.model.mocks.stopParramatta
import com.samleatherdale.tripwatch.common.model.mocks.stopStrathfield
import com.samleatherdale.tripwatch.phone.model.TripViewItem
import com.samleatherdale.tripwatch.phone.model.TripViewSegment
import com.samleatherdale.tripwatch.phone.ui.activity.main.ConnectedState
import com.samleatherdale.tripwatch.phone.ui.activity.main.LandingScreen
import com.samleatherdale.tripwatch.phone.ui.activity.main.MockPhoneSettingsModel
import com.samleatherdale.tripwatch.phone.ui.activity.main.PhoneManageTripScreen
import com.samleatherdale.tripwatch.phone.ui.activity.main.PhoneStopSelectionScreen
import com.samleatherdale.tripwatch.phone.ui.activity.main.PhoneTripImportSelectScreen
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

/**
 * Generates Play Store phone companion screenshots (1440x2560) directly into
 * fastlane/metadata/android/en-AU/images/phoneScreenshots/.
 *
 * Run:
 *   ./gradlew :phone:recordRoborazziLiteDebug --tests '*PlayStorePhoneScreenshotsTest'
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    application = Application::class,
    qualifiers = "w360dp-h640dp-xxxhdpi",
    sdk = [35],
)
class PlayStorePhoneScreenshotsTest {
    // Register ComponentActivity under Robolectric so liteRelease tests don't need ui-test-manifest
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

    private val outputDir = "../fastlane/metadata/android/en-AU/images/phoneScreenshots"

    @Before
    fun setUp() {
        mockkStatic(::logEvent)
        every { logEvent(any(), any()) } returns Unit
    }

    @After
    fun tearDown() {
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

    @Test
    fun phone_01_manageTrips() {
        composeRule.setContent {
            DarkScreen {
                PhoneManageTripScreen(
                    model = MockPhoneSettingsModel(wearableConnected = ConnectedState.Connected()),
                    onEditStop = {},
                    onImport = {},
                )
            }
        }
        composeRule.onRoot().captureRoboImage("$outputDir/1_en-AU.png")
    }

    @Test
    fun phone_02_stopSelection() {
        composeRule.setContent {
            DarkScreen {
                PhoneStopSelectionScreen(
                    model = MockPhoneSettingsModel(
                        stopFinderState = StopFinderState.Success(
                            response = GenericStopFinderResponse(
                                listOf(
                                    stopParramatta,
                                    stopStrathfield,
                                    stopCentral,
                                    stopCentral.copy(transportModes = listOf()),
                                ),
                                3,
                            ),
                            search = "",
                        ),
                    ),
                    onChange = {},
                    onClose = {},
                    stopType = TripStopType.ORIGIN,
                    stopIdx = 0,
                    recentStops = emptyList(),
                )
            }
        }
        composeRule.onRoot().captureRoboImage("$outputDir/2_en-AU.png")
    }

    @Test
    fun phone_03_tripViewImport() {
        val mockTrips = listOf(
            TripViewItem.Trip(
                groupName = "City Buses",
                userSrcName = "Westpoint",
                segments = listOf(
                    TripViewSegment.mock(
                        src = "Blacktown, Westpoint Bus Interchange",
                        dst = "Parramatta, Parramatta Station",
                        timetable = "syd-buses",
                    ),
                ),
            ),
            TripViewItem.Trip(
                groupName = "City Buses",
                segments = listOf(
                    TripViewSegment.mock(
                        src = "City, Wynyard Station, Clarence St",
                        dst = "Central, Eddy Ave",
                        timetable = "syd-buses",
                    ),
                    TripViewSegment.mock(
                        src = "Central",
                        dst = "Parramatta",
                        timetable = "syd-trains",
                    ),
                ),
            ),
        )
        composeRule.setContent {
            DarkScreen {
                PhoneTripImportSelectScreen(
                    trips = mockTrips,
                    importError = null,
                    onImportTrips = { NonCancellable },
                    onBack = {},
                )
            }
        }
        composeRule.onRoot().captureRoboImage("$outputDir/3_en-AU.png")
    }

    @Test
    fun phone_04_landing() {
        composeRule.setContent {
            DarkScreen {
                LandingScreen(
                    model = MockPhoneSettingsModel(),
                    onConnect = {},
                    onRemoteInstall = {},
                    isInstalled = true,
                )
            }
        }
        composeRule.onRoot().captureRoboImage("$outputDir/4_en-AU.png")
    }
}
