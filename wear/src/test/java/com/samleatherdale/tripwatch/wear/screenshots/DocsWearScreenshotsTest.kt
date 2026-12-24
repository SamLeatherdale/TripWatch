package com.samleatherdale.tripwatch.wear.screenshots

import android.app.Application
import android.content.ComponentName
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import com.google.android.horologist.compose.ambient.AmbientState
import com.google.android.horologist.compose.ambient.LocalAmbientState
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.samleatherdale.tripwatch.common.model.FareType
import com.samleatherdale.tripwatch.common.model.GenericStopFinderResponse
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.mocks.DocsFixtures
import com.samleatherdale.tripwatch.wear.model.TripUiState
import com.samleatherdale.tripwatch.wear.ui.activity.main.AlertDetailsScreen
import com.samleatherdale.tripwatch.wear.ui.activity.main.AlertListScreen
import com.samleatherdale.tripwatch.wear.ui.activity.main.LegDetailsScreen
import com.samleatherdale.tripwatch.wear.ui.activity.main.MainTripViewScreen
import com.samleatherdale.tripwatch.wear.ui.activity.main.MockTripViewModel
import com.samleatherdale.tripwatch.wear.ui.activity.main.RingAlarmScreen
import com.samleatherdale.tripwatch.wear.ui.activity.main.ScheduleAlarmScreen
import com.samleatherdale.tripwatch.wear.ui.activity.main.StopDetailsScreen
import com.samleatherdale.tripwatch.wear.ui.activity.main.StopListScreen
import com.samleatherdale.tripwatch.wear.ui.activity.main.TripDetailsScreen
import com.samleatherdale.tripwatch.wear.ui.activity.main.TripListScreen
import com.samleatherdale.tripwatch.wear.ui.activity.settings.MainSettingsScreen
import com.samleatherdale.tripwatch.wear.ui.activity.settings.ManageTripsScreen
import com.samleatherdale.tripwatch.wear.ui.activity.settings.MockSettingsViewModel
import com.samleatherdale.tripwatch.wear.ui.activity.settings.ModeSelectionScreen
import com.samleatherdale.tripwatch.wear.ui.activity.settings.RefreshSettingsScreen
import com.samleatherdale.tripwatch.wear.ui.activity.settings.ScheduleTripScreen
import com.samleatherdale.tripwatch.wear.ui.activity.settings.StopFinderState
import com.samleatherdale.tripwatch.wear.ui.activity.settings.StopSelectionScreen
import com.samleatherdale.tripwatch.wear.ui.activity.settings.FareSelectionScreen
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
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.Locale
import java.util.TimeZone

/**
 * Generates deterministic Wear OS screenshots (384x384 flat square, applyDeviceCrop = false)
 * for TripWatch help documentation.
 *
 * Run:
 *   ./gradlew :wear:recordRoborazziLiteDebug --tests '*DocsWearScreenshotsTest'
 *
 * Override output directory via system property:
 *   -Ddocs.screenshot.dir=/path/to/export
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    application = Application::class,
    qualifiers = "en-rAU-w192dp-h192dp-round-xhdpi",
    sdk = [35],
)
class DocsWearScreenshotsTest {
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

    private val wearOptions = RoborazziOptions(
        recordOptions = RoborazziOptions.RecordOptions(applyDeviceCrop = false)
    )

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

        mockkStatic(FirebaseCrashlytics::class)
        every { FirebaseCrashlytics.getInstance() } returns mockk(relaxed = true)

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
        unmockkStatic(FirebaseCrashlytics::class)
        unmockkStatic(::logEvent)
    }

    private fun capture(filename: String) {
        composeRule.onRoot().captureRoboImage(
            filePath = File(outputDir, filename).path,
            roborazziOptions = wearOptions,
        )
    }

    @Test
    fun wearHome() {
        composeRule.setContent {
            AppTheme {
                MainTripViewScreen(
                    model = MockTripViewModel(
                        tripListState = TripUiState.Success(
                            listOf(DocsFixtures.t1OnTimeJourney),
                            fetchTime = DocsFixtures.NOW,
                        ),
                        isLoading = false,
                        lastRefresh = DocsFixtures.NOW_LOCAL_DATE_TIME,
                        currentTrip = DocsFixtures.currentTrip,
                        savedTrip = DocsFixtures.watchedJourney,
                        isNavigation = false,
                    ),
                    navHostController = rememberSwipeDismissableNavController(),
                )
            }
        }
        capture("wear-home.png")
    }

    @Test
    fun wearHomeNavigation() {
        composeRule.setContent {
            AppTheme {
                MainTripViewScreen(
                    model = MockTripViewModel(
                        tripListState = TripUiState.Success(
                            listOf(DocsFixtures.multiLegNavigationJourney),
                            fetchTime = DocsFixtures.NOW,
                        ),
                        isLoading = false,
                        lastRefresh = DocsFixtures.NOW_LOCAL_DATE_TIME,
                        currentTrip = DocsFixtures.multiLegSavedTrip,
                        savedTrip = DocsFixtures.watchedNavigationJourney,
                        isNavigation = true,
                    ),
                    navHostController = rememberSwipeDismissableNavController(),
                )
            }
        }
        capture("wear-home-navigation.png")
    }

    @Test
    fun wearHomeAmbient() {
        composeRule.setContent {
            AppTheme {
                CompositionLocalProvider(
                    LocalAmbientState provides AmbientState.Ambient(
                        updateTimeMillis = 0L,
                        burnInProtectionRequired = false,
                    )
                ) {
                    MainTripViewScreen(
                        model = MockTripViewModel(
                            tripListState = TripUiState.Success(
                                listOf(DocsFixtures.t1OnTimeJourney),
                                fetchTime = DocsFixtures.NOW.minusMinutes(1),
                            ),
                            isLoading = false,
                            lastRefresh = DocsFixtures.NOW_LOCAL_DATE_TIME.minusMinutes(1),
                            currentTrip = DocsFixtures.currentTrip,
                            savedTrip = DocsFixtures.watchedJourney,
                            isNavigation = false,
                        ),
                        navHostController = rememberSwipeDismissableNavController(),
                    )
                }
            }
        }
        capture("wear-home-ambient.png")
    }

    @Test
    fun wearHomeEmpty() {
        composeRule.setContent {
            AppTheme {
                MainTripViewScreen(
                    model = MockTripViewModel(
                        tripListState = TripUiState.Success(
                            emptyList(),
                            fetchTime = DocsFixtures.NOW,
                        ),
                        isLoading = false,
                        lastRefresh = DocsFixtures.NOW_LOCAL_DATE_TIME,
                        currentTrip = DocsFixtures.currentTrip,
                        savedTrip = null,
                    ),
                    navHostController = rememberSwipeDismissableNavController(),
                )
            }
        }
        capture("wear-home-empty.png")
    }

    @Test
    fun wearTripList() {
        composeRule.setContent {
            TripListScreen(
                model = MockTripViewModel(
                    tripListState = TripUiState.Success(
                        DocsFixtures.mixedModeTripList,
                        fetchTime = DocsFixtures.NOW,
                    ),
                    isLoading = false,
                    currentTrip = DocsFixtures.currentTrip,
                    savedTrip = null,
                ),
                onSelectTrip = {},
                onViewTrip = {},
                state = rememberScalingLazyListState(initialCenterItemIndex = 2),
            )
        }
        capture("wear-trip-list.png")
    }

    @Test
    fun wearTripListDepartures() {
        composeRule.setContent {
            TripListScreen(
                model = MockTripViewModel(
                    tripListState = TripUiState.Success(
                        DocsFixtures.departureMonitorList,
                        fetchTime = DocsFixtures.NOW,
                    ),
                    isLoading = false,
                    currentTrip = DocsFixtures.singleStopDepartureTrip,
                ),
                onSelectTrip = {},
                onViewTrip = {},
                state = rememberScalingLazyListState(initialCenterItemIndex = 1),
            )
        }
        capture("wear-trip-list-departures.png")
    }

    @Test
    fun wearTripDetails() {
        composeRule.setContent {
            TripDetailsScreen(
                model = MockTripViewModel(
                    tripListState = TripUiState.Success(
                        listOf(DocsFixtures.t1OnTimeJourney),
                        fetchTime = DocsFixtures.NOW,
                    ),
                    isLoading = false,
                    currentTrip = DocsFixtures.currentTrip,
                    savedTrip = DocsFixtures.watchedJourney,
                ),
                trip = DocsFixtures.t1OnTimeJourney,
                onSelectTrip = {},
                onViewLeg = {},
                alarm = DocsFixtures.activeAlarm,
                onScheduleAlarm = {},
                state = rememberScalingLazyListState(initialCenterItemIndex = 2),
            )
        }
        capture("wear-trip-details.png")
    }

    @Test
    fun wearTripDetailsChangeover() {
        composeRule.setContent {
            TripDetailsScreen(
                model = MockTripViewModel(
                    tripListState = TripUiState.Success(
                        listOf(DocsFixtures.impossibleChangeoverJourney),
                        fetchTime = DocsFixtures.NOW,
                    ),
                    isLoading = false,
                    currentTrip = DocsFixtures.multiLegSavedTrip,
                ),
                trip = DocsFixtures.impossibleChangeoverJourney,
                onSelectTrip = {},
                onViewLeg = {},
                alarm = null,
                onScheduleAlarm = {},
                state = rememberScalingLazyListState(initialCenterItemIndex = 2),
            )
        }
        capture("wear-trip-details-changeover.png")
    }

    @Test
    fun wearLegDetails() {
        composeRule.setContent {
            LegDetailsScreen(
                leg = DocsFixtures.t1Leg,
                onViewStops = {},
                onViewAlerts = {},
                state = rememberScalingLazyListState(initialCenterItemIndex = 5),
                alarm = DocsFixtures.activeAlarm,
                onScheduleAlarm = {},
            )
        }
        capture("wear-leg-details.png")
    }

    @Test
    fun wearStopList() {
        composeRule.setContent {
            StopListScreen(
                model = MockTripViewModel(
                    tripListState = TripUiState.Success(
                        listOf(DocsFixtures.t1OnTimeJourney),
                        fetchTime = DocsFixtures.NOW,
                    ),
                    isLoading = false,
                ),
                leg = DocsFixtures.t1Leg,
                state = rememberScalingLazyListState(initialCenterItemIndex = 3),
                onViewStop = {},
            )
        }
        capture("wear-stop-list.png")
    }

    @Test
    fun wearStopDetails() {
        composeRule.setContent {
            StopDetailsScreen(
                state = rememberScalingLazyListState(initialCenterItemIndex = 1),
                model = MockTripViewModel(
                    tripListState = TripUiState.Success(
                        listOf(DocsFixtures.t1OnTimeJourney),
                        fetchTime = DocsFixtures.NOW,
                    ),
                    isLoading = false,
                    currentTrip = DocsFixtures.currentTrip,
                ),
                stop = DocsFixtures.t1Leg.stopSequence[2],
                onSelect = { _, _, _ -> },
            )
        }
        capture("wear-stop-details.png")
    }

    @Test
    fun wearSettings() {
        composeRule.setContent {
            AppTheme {
                MainSettingsScreen(
                    navController = rememberSwipeDismissableNavController(),
                    state = rememberScalingLazyListState(initialCenterItemIndex = 1),
                    model = MockSettingsViewModel(
                        currentTrip = DocsFixtures.currentTrip,
                        savedTrips = listOf(DocsFixtures.multiLegSavedTrip, DocsFixtures.ferrySavedTrip),
                        recentStops = DocsFixtures.recentStops,
                        scheduledTrip = DocsFixtures.activeSchedule,
                        refreshInterval = 15,
                    ),
                )
            }
        }
        capture("wear-settings.png")
    }

    @Test
    fun wearSettingsTrips() {
        composeRule.setContent {
            AppTheme {
                ManageTripsScreen(
                    navController = rememberSwipeDismissableNavController(),
                    state = rememberScalingLazyListState(initialCenterItemIndex = 2),
                    model = MockSettingsViewModel(
                        currentTrip = DocsFixtures.currentTrip,
                        savedTrips = listOf(DocsFixtures.multiLegSavedTrip, DocsFixtures.ferrySavedTrip),
                        recentStops = DocsFixtures.recentStops,
                    ),
                )
            }
        }
        capture("wear-settings-trips.png")
    }

    @Test
    fun wearSettingsSelectStop() {
        composeRule.setContent {
            AppTheme {
                StopSelectionScreen(
                    state = rememberScalingLazyListState(initialCenterItemIndex = 1),
                    label = "Origin",
                    onValueEnter = { _, _ -> },
                    onSelect = {},
                    model = MockSettingsViewModel(
                        stopFinderState = StopFinderState.Initial,
                        recentStops = DocsFixtures.recentStops,
                    ),
                )
            }
        }
        capture("wear-settings-select-stop.png")
    }

    @Test
    fun wearSettingsStopResults() {
        composeRule.setContent {
            AppTheme {
                StopSelectionScreen(
                    state = rememberScalingLazyListState(initialCenterItemIndex = 3),
                    label = "Destination",
                    onValueEnter = { _, _ -> },
                    onSelect = {},
                    model = MockSettingsViewModel(
                        stopFinderState = StopFinderState.Success(
                            response = GenericStopFinderResponse(
                                locations = DocsFixtures.searchResultStops,
                                initialLength = DocsFixtures.searchResultStops.size,
                            ),
                            isLocation = false,
                        ),
                        recentStops = DocsFixtures.recentStops,
                    ),
                )
            }
        }
        capture("wear-settings-stop-results.png")
    }

    @Test
    fun wearSettingsTransportModes() {
        composeRule.setContent {
            AppTheme {
                ModeSelectionScreen(
                    state = rememberScalingLazyListState(initialCenterItemIndex = 2),
                    title = "Parramatta modes",
                    availableModes = listOf(
                        TransportMode.METRO,
                        TransportMode.TRAIN,
                        TransportMode.BUS,
                        TransportMode.LIGHT_RAIL,
                        TransportMode.FERRY,
                    ),
                    excludedModes = setOf(
                        TransportMode.BUS.value.toString(),
                        TransportMode.FERRY.value.toString(),
                        TransportMode.LIGHT_RAIL.value.toString(),
                    ),
                    onChange = { _, _ -> },
                    onSelectAny = {},
                    onDone = {},
                )
            }
        }
        capture("wear-settings-transport-modes.png")
    }

    @Test
    fun wearSettingsSchedule() {
        composeRule.setContent {
            AppTheme {
                ScheduleTripScreen(
                    navController = rememberSwipeDismissableNavController(),
                    state = rememberScalingLazyListState(initialCenterItemIndex = 2),
                    scheduledTrip = DocsFixtures.activeSchedule,
                    onChange = {},
                )
            }
        }
        capture("wear-settings-schedule.png")
    }

    @Test
    fun wearSettingsRefresh() {
        composeRule.setContent {
            AppTheme {
                RefreshSettingsScreen(
                    state = rememberScalingLazyListState(initialCenterItemIndex = 2),
                    refreshInterval = 15,
                    onChange = {},
                )
            }
        }
        capture("wear-settings-refresh.png")
    }

    @Test
    fun wearSettingsFare() {
        composeRule.setContent {
            AppTheme {
                FareSelectionScreen(
                    state = rememberScalingLazyListState(initialCenterItemIndex = 1),
                    fare = FareType.ADULT,
                    onChange = {},
                )
            }
        }
        capture("wear-settings-fare.png")
    }

    @Test
    fun wearAlertsList() {
        composeRule.setContent {
            AlertListScreen(
                leg = DocsFixtures.t1Leg,
                onViewAlert = {},
                state = rememberScalingLazyListState(initialCenterItemIndex = 1),
            )
        }
        capture("wear-alerts-list.png")
    }

    @Test
    fun wearAlertDetails() {
        composeRule.setContent {
            AlertDetailsScreen(
                state = rememberScalingLazyListState(initialCenterItemIndex = 1),
                alert = DocsFixtures.sampleAlerts.first(),
            )
        }
        capture("wear-alert-details.png")
    }

    @Test
    fun wearAlarmSchedule() {
        composeRule.setContent {
            AppTheme {
                ScheduleAlarmScreen(
                    state = rememberScalingLazyListState(initialCenterItemIndex = 2),
                    alarm = DocsFixtures.activeAlarm,
                    isLeg = false,
                    onChange = {},
                    onSetTime = {},
                    onRequestPermission = {},
                    supportsExactAlarm = true,
                )
            }
        }
        capture("wear-alarm-schedule.png")
    }

    @Test
    fun wearAlarmSchedulePermission() {
        composeRule.setContent {
            AppTheme {
                ScheduleAlarmScreen(
                    state = rememberScalingLazyListState(initialCenterItemIndex = 3),
                    alarm = DocsFixtures.activeAlarm,
                    isLeg = false,
                    onChange = {},
                    onSetTime = {},
                    onRequestPermission = {},
                    supportsExactAlarm = false,
                )
            }
        }
        capture("wear-alarm-schedule-permission.png")
    }

    @Test
    fun wearAlarmRing() {
        composeRule.setContent {
            AppTheme {
                RingAlarmScreen(
                    alarm = DocsFixtures.activeAlarm,
                    onDismiss = {},
                    isAmbient = false,
                )
            }
        }
        capture("wear-alarm-ring.png")
    }
}
