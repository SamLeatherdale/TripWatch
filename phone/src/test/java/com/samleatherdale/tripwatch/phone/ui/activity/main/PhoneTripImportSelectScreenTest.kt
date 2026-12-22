package com.samleatherdale.tripwatch.phone.ui.activity.main

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.model.SavedTrip
import com.samleatherdale.tripwatch.phone.model.TripViewItem
import com.samleatherdale.tripwatch.phone.model.TripViewSegment
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme
import com.samleatherdale.tripwatch.phone.util.logEvent
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.Job
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [34])
class PhoneTripImportSelectScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val supportedTrip = TripViewItem.Trip(
        uuid = "trip-1",
        segments = listOf(
            TripViewSegment.mock(
                src = "Parramatta",
                dst = "Central",
                srcId = "215020",
                dstId = "200060",
                timetable = "syd-trains",
            )
        )
    )
    private val secondTrip = TripViewItem.Trip(
        uuid = "trip-2",
        segments = listOf(
            TripViewSegment.mock(
                src = "Town Hall",
                dst = "Circular Quay",
                srcId = "200070",
                dstId = "200020",
                timetable = "syd-ferries",
            )
        )
    )

    @Before
    fun setUp() {
        mockkStatic("com.samleatherdale.tripwatch.phone.util.FirebaseKt")
        every { logEvent(any(), any()) } returns Unit
    }

    @After
    fun tearDown() {
        unmockkStatic("com.samleatherdale.tripwatch.phone.util.FirebaseKt")
    }

    @Test
    fun nullTripsWithoutError_showsDownloadingState() {
        composeRule.setContent {
            TripWatchTheme {
                PhoneTripImportSelectScreen(
                    trips = null,
                    importError = null,
                    onImportTrips = { Job() },
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Downloading imported file...").assertIsDisplayed()
    }

    @Test
    fun nullTripsWhileResolving_showsResolvingState() {
        composeRule.setContent {
            TripWatchTheme {
                PhoneTripImportSelectScreen(
                    trips = null,
                    importError = null,
                    isResolvingStops = true,
                    onImportTrips = { Job() },
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Resolving TripView stops...").assertIsDisplayed()
    }

    @Test
    fun nullTripsWithError_showsErrorMessage() {
        composeRule.setContent {
            TripWatchTheme {
                PhoneTripImportSelectScreen(
                    trips = null,
                    importError = "Failed to download file",
                    onImportTrips = { Job() },
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Failed to download file").assertIsDisplayed()
    }

    @Test
    fun selectAllViaOverflow_showsCountAndConfirmsImport() {
        var imported: List<TripViewItem.Trip>? = null
        composeRule.setContent {
            TripWatchTheme {
                PhoneTripImportSelectScreen(
                    trips = listOf(supportedTrip, secondTrip),
                    importError = null,
                    onImportTrips = { trips ->
                        imported = trips
                        Job().apply { complete() }
                    },
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithContentDescription("More options").performClick()
        composeRule.onNodeWithText("Select all").performClick()
        composeRule.onNodeWithText("Select trips (2)").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Import selected trips").performClick()
        composeRule.onNodeWithText("Import 2 trips?").assertIsDisplayed()
        composeRule.onNodeWithText("Import").performClick()
        composeRule.waitForIdle()
        assertEquals(listOf(supportedTrip, secondTrip), imported)

        composeRule.onNodeWithContentDescription("More options").performClick()
        composeRule.onNodeWithText("Deselect all").performClick()
        composeRule.onNodeWithText("Select trips to import").assertIsDisplayed()
    }

    @Test
    fun duplicatesHiddenByDefault_andShownViaOverflowToggle() {
        val existing = SavedTrip(
            uuid = "trip-1",
            stops = listOf(
                GenericStopFinderLocation("215020", "Parramatta", listOf(1)),
                GenericStopFinderLocation("200060", "Central", listOf(1)),
            ),
        )
        composeRule.setContent {
            TripWatchTheme {
                PhoneTripImportSelectScreen(
                    trips = listOf(supportedTrip, secondTrip),
                    importError = null,
                    existingTrips = listOf(existing),
                    onImportTrips = { Job() },
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Town Hall").assertIsDisplayed()
        composeRule.onNodeWithText("Parramatta").assertDoesNotExist()

        composeRule.onNodeWithContentDescription("More options").performClick()
        composeRule.onNodeWithText("Show already imported (1)").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Parramatta").assertIsDisplayed()
        composeRule.onNodeWithText("Already imported").assertIsDisplayed()
    }

    @Test
    fun groupHeader_selectsWholeGroupAndCollapses() {
        val grouped = supportedTrip.copy(groupName = "Commute")
        composeRule.setContent {
            TripWatchTheme {
                PhoneTripImportSelectScreen(
                    trips = listOf(grouped, secondTrip),
                    importError = null,
                    onImportTrips = { Job() },
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithContentDescription("Select group Commute").performClick()
        composeRule.onNodeWithText("Select trips (1)").assertIsDisplayed()

        composeRule.onNodeWithText("Commute").performClick()
        composeRule.onNodeWithText("Parramatta").assertDoesNotExist()
        composeRule.onNodeWithText("Town Hall").assertIsDisplayed()
    }

    @Test
    fun unsupportedTrip_showsDialogAndDismisses() {
        val unsupported = TripViewItem.Trip(
            segments = listOf(
                TripViewSegment.mock(
                    src = "Aggregate Stop",
                    dst = "Central",
                    srcId = "10031",
                    dstId = "200060",
                    timetable = "syd-buses",
                )
            )
        )
        composeRule.setContent {
            TripWatchTheme {
                PhoneTripImportSelectScreen(
                    trips = listOf(unsupported),
                    importError = null,
                    onImportTrips = { Job() },
                    onBack = {},
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("Unsupported stops").assertIsDisplayed()
        composeRule.onNodeWithText("OK").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Unsupported stops").assertDoesNotExist()
    }

    @Test
    fun realShortRegionalStop_isSupportedWithoutDialog() {
        val regional = TripViewItem.Trip(
            segments = listOf(
                TripViewSegment.mock(
                    src = "Albury",
                    dst = "Wagga Wagga",
                    srcId = "26403",
                    dstId = "26502",
                    timetable = "syd-buses",
                )
            )
        )
        composeRule.setContent {
            TripWatchTheme {
                PhoneTripImportSelectScreen(
                    trips = listOf(regional),
                    importError = null,
                    onImportTrips = { Job() },
                    onBack = {},
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("Unsupported stops").assertDoesNotExist()
    }

    @Test
    fun searchFiltersByCustomNameStopNameAndResolvedName() {
        val customNamedTrip = TripViewItem.Trip(
            userSrcName = "Office",
            segments = listOf(
                TripViewSegment.mock(
                    src = "City, Wynyard Station, Clarence St",
                    dst = "Town Hall",
                    srcId = "2000221",
                    dstId = "200070",
                    timetable = "syd-buses",
                ).copy(srcResolvedName = "Wynyard Station, Sydney")
            )
        )
        composeRule.setContent {
            TripWatchTheme {
                PhoneTripImportSelectScreen(
                    trips = listOf(supportedTrip, customNamedTrip),
                    importError = null,
                    onImportTrips = { Job() },
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithContentDescription("Search trips or stops").performTextInput("office")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Office").assertIsDisplayed()
        composeRule.onNodeWithText("Parramatta").assertDoesNotExist()

        composeRule.onNodeWithContentDescription("Clear search").performClick()
        composeRule.onNodeWithContentDescription("Search trips or stops").performTextInput("Wynyard Station")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Office").assertIsDisplayed()
        composeRule.onNodeWithText("Parramatta").assertDoesNotExist()

        composeRule.onNodeWithContentDescription("Clear search").performClick()
        composeRule.onNodeWithContentDescription("Search trips or stops").performTextInput("parramatta")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Parramatta").assertIsDisplayed()
        composeRule.onNodeWithText("Office").assertDoesNotExist()
    }

    @Test
    fun modeFilterMenu_filtersByTransitType() {
        composeRule.setContent {
            TripWatchTheme {
                PhoneTripImportSelectScreen(
                    trips = listOf(supportedTrip, secondTrip),
                    importError = null,
                    onImportTrips = { Job() },
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithContentDescription("Filter by transit type").performClick()
        // First click from Any selects only Train
        composeRule.onNodeWithText("Train").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Parramatta").assertIsDisplayed()
        composeRule.onNodeWithText("Town Hall").assertDoesNotExist()
        // Selecting the remaining mode snaps back to Any (shows both)
        composeRule.onNodeWithText("Ferry").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Parramatta").assertIsDisplayed()
        composeRule.onNodeWithText("Town Hall").assertIsDisplayed()
    }
}
