package com.samleatherdale.tripwatch.wear.screenshots

import android.app.Application
import android.content.ComponentName
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.samleatherdale.tripwatch.common.model.AlarmSettings
import com.samleatherdale.tripwatch.common.model.ScheduledTripSettings
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.getParraTrip
import com.samleatherdale.tripwatch.common.model.getT1Leg
import com.samleatherdale.tripwatch.common.model.getTripPlannerResponseExample
import com.samleatherdale.tripwatch.wear.model.TripUiState
import com.samleatherdale.tripwatch.wear.ui.activity.main.AlertListScreen
import com.samleatherdale.tripwatch.wear.ui.activity.main.LegDetailsScreen
import com.samleatherdale.tripwatch.wear.ui.activity.main.MainTripViewScreen
import com.samleatherdale.tripwatch.wear.ui.activity.main.MockTripViewModel
import com.samleatherdale.tripwatch.wear.ui.activity.main.ScheduleAlarmScreen
import com.samleatherdale.tripwatch.wear.ui.activity.main.StopListScreen
import com.samleatherdale.tripwatch.wear.ui.activity.main.TripDetailsScreen
import com.samleatherdale.tripwatch.wear.ui.activity.main.TripListScreen
import com.samleatherdale.tripwatch.wear.ui.activity.settings.ModeSelectionScreen
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.util.logEvent
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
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
import java.time.LocalDate
import java.time.LocalTime

/**
 * Generates Play Store Wear OS screenshots (384x384 flat square, no alpha/masking per Play policy)
 * directly into fastlane/metadata/android/en-AU/images/wearScreenshots/.
 *
 * Run:
 *   ./gradlew :wear:recordRoborazziLiteDebug --tests '*PlayStoreWearScreenshotsTest'
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    application = Application::class,
    qualifiers = "w192dp-h192dp-round-xhdpi",
    sdk = [35],
)
class PlayStoreWearScreenshotsTest {
    // Register ComponentActivity under Robolectric so liteRelease tests do not need ui-test-manifest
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

    private val outputDir = "../fastlane/metadata/android/en-AU/images/wearScreenshots"

    // Google Play forbids round masks, device frames, and transparent corners on Wear OS screenshots.
    private val wearOptions = RoborazziOptions(
        recordOptions = RoborazziOptions.RecordOptions(applyDeviceCrop = false)
    )

    @Before
    fun setUp() {
        mockkStatic(::logEvent)
        every { logEvent(any(), any()) } returns Unit
        mockkStatic(FirebaseCrashlytics::class)
        every { FirebaseCrashlytics.getInstance() } returns mockk(relaxed = true)
    }

    @After
    fun tearDown() {
        unmockkStatic(::logEvent)
        unmockkStatic(FirebaseCrashlytics::class)
    }

    @Test
    fun wear_01_mainTripView() {
        composeRule.setContent {
            AppTheme {
                MainTripViewScreen(
                    model = MockTripViewModel(isLoading = false),
                    navHostController = rememberSwipeDismissableNavController(),
                )
            }
        }
        composeRule.onRoot().captureRoboImage("$outputDir/1_en-AU.png", roborazziOptions = wearOptions)
    }

    @Test
    fun wear_02_tripList() {
        val trips = getTripPlannerResponseExample().map { journey ->
            journey.copy(
                hasRealtime = true,
                legs = (journey.legs + journey.legs).mapIndexed { idx, leg ->
                    leg.copy(
                        transportation = leg.transportation.copy(
                            mode = TransportMode.entries[idx]
                        )
                    )
                },
            )
        }
        composeRule.setContent {
            TripListScreen(
                model = MockTripViewModel(
                    isLoading = false,
                    tripListState = TripUiState.Success(trips),
                    scheduledTrip = ScheduledTripSettings(
                        date = LocalDate.now(),
                        time = LocalTime.now(),
                    ),
                ),
                onSelectTrip = {},
                onViewTrip = {},
                state = rememberScalingLazyListState(initialCenterItemIndex = 2),
            )
        }
        composeRule.onRoot().captureRoboImage("$outputDir/2_en-AU.png", roborazziOptions = wearOptions)
    }

    @Test
    fun wear_03_tripDetails() {
        composeRule.setContent {
            TripDetailsScreen(
                model = MockTripViewModel(
                    isLoading = false,
                    tripListState = TripUiState.Success(getTripPlannerResponseExample()),
                ),
                trip = getParraTrip(),
                onSelectTrip = {},
                onViewLeg = {},
                alarm = null,
                onScheduleAlarm = {},
                state = rememberScalingLazyListState(initialCenterItemIndex = 2),
            )
        }
        composeRule.onRoot().captureRoboImage("$outputDir/3_en-AU.png", roborazziOptions = wearOptions)
    }

    @Test
    fun wear_04_stopList() {
        composeRule.setContent {
            StopListScreen(
                model = MockTripViewModel(
                    isLoading = false,
                    tripListState = TripUiState.Success(getTripPlannerResponseExample()),
                ),
                leg = getT1Leg(),
                state = rememberScalingLazyListState(),
                onViewStop = {},
            )
        }
        composeRule.onRoot().captureRoboImage("$outputDir/4_en-AU.png", roborazziOptions = wearOptions)
    }

    @Test
    fun wear_05_legDetails() {
        composeRule.setContent {
            LegDetailsScreen(
                leg = getT1Leg(),
                onViewStops = {},
                onViewAlerts = {},
                state = rememberScalingLazyListState(initialCenterItemIndex = 5),
                alarm = AlarmSettings(),
                onScheduleAlarm = {},
            )
        }
        composeRule.onRoot().captureRoboImage("$outputDir/5_en-AU.png", roborazziOptions = wearOptions)
    }

    @Test
    fun wear_06_modeSelection() {
        composeRule.setContent {
            AppTheme {
                ModeSelectionScreen(
                    state = rememberScalingLazyListState(initialCenterItemIndex = 2),
                    excludedModes = emptySet(),
                    onChange = { _, _ -> },
                    onSelectAny = {},
                    onDone = {},
                )
            }
        }
        composeRule.onRoot().captureRoboImage("$outputDir/6_en-AU.png", roborazziOptions = wearOptions)
    }

    @Test
    fun wear_07_scheduleAlarm() {
        composeRule.setContent {
            AppTheme {
                ScheduleAlarmScreen(
                    state = rememberScalingLazyListState(initialCenterItemIndex = 2),
                    alarm = AlarmSettings(),
                    isLeg = false,
                    onChange = {},
                    onSetTime = {},
                    onRequestPermission = {},
                    supportsExactAlarm = true,
                )
            }
        }
        composeRule.onRoot().captureRoboImage("$outputDir/7_en-AU.png", roborazziOptions = wearOptions)
    }

    @Test
    fun wear_08_alertList() {
        composeRule.setContent {
            AlertListScreen(
                leg = getT1Leg(),
                onViewAlert = {},
                state = rememberScalingLazyListState(),
            )
        }
        composeRule.onRoot().captureRoboImage("$outputDir/8_en-AU.png", roborazziOptions = wearOptions)
    }
}
