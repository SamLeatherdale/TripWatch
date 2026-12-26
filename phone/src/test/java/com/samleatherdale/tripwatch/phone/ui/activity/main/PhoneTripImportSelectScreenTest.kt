package com.samleatherdale.tripwatch.phone.ui.activity.main

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.samleatherdale.tripwatch.common.R as CommonR
import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.model.SavedTrip
import com.samleatherdale.tripwatch.phone.R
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

    private val context: Application
        get() = ApplicationProvider.getApplicationContext()

    private fun str(id: Int, vararg args: Any) = context.getString(id, *args)

    private fun plural(id: Int, count: Int) = context.resources.getQuantityString(id, count, count)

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

        composeRule.onNodeWithText(str(R.string.import_select_downloading)).assertIsDisplayed()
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

        composeRule.onNodeWithText(str(R.string.import_select_resolving)).assertIsDisplayed()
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

        composeRule.onNodeWithContentDescription(str(R.string.cd_more_options)).performClick()
        composeRule.onNodeWithText(str(R.string.import_select_all)).performClick()
        composeRule.onNodeWithText(plural(R.plurals.import_select_title_count, 2)).assertIsDisplayed()

        composeRule.onNodeWithContentDescription(str(R.string.cd_import_selected_trips)).performClick()
        composeRule.onNodeWithText(plural(R.plurals.import_select_confirm_title, 2)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.action_import)).performClick()
        composeRule.waitForIdle()
        assertEquals(listOf(supportedTrip, secondTrip), imported)

        composeRule.onNodeWithContentDescription(str(R.string.cd_more_options)).performClick()
        composeRule.onNodeWithText(str(R.string.import_deselect_all)).performClick()
        composeRule.onNodeWithText(str(R.string.import_select_title)).assertIsDisplayed()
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

        composeRule.onNodeWithContentDescription(str(R.string.cd_more_options)).performClick()
        composeRule.onNodeWithText(plural(R.plurals.import_show_already_imported, 1)).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Parramatta").assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.import_already_imported)).assertIsDisplayed()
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

        composeRule.onNodeWithContentDescription(str(R.string.cd_select_group, "Commute")).performClick()
        composeRule.onNodeWithText(plural(R.plurals.import_select_title_count, 1)).assertIsDisplayed()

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
        composeRule.onNodeWithText(str(R.string.import_select_unsupported_title)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.action_ok)).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(str(R.string.import_select_unsupported_title)).assertDoesNotExist()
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
        composeRule.onNodeWithText(str(R.string.import_select_unsupported_title)).assertDoesNotExist()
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

        composeRule.onNodeWithContentDescription(str(R.string.import_search_placeholder)).performTextInput("office")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Office").assertIsDisplayed()
        composeRule.onNodeWithText("Parramatta").assertDoesNotExist()

        composeRule.onNodeWithContentDescription(str(R.string.cd_clear_search)).performClick()
        composeRule.onNodeWithContentDescription(str(R.string.import_search_placeholder)).performTextInput("Wynyard Station")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Office").assertIsDisplayed()
        composeRule.onNodeWithText("Parramatta").assertDoesNotExist()

        composeRule.onNodeWithContentDescription(str(R.string.cd_clear_search)).performClick()
        composeRule.onNodeWithContentDescription(str(R.string.import_search_placeholder)).performTextInput("parramatta")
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

        composeRule.onNodeWithContentDescription(str(R.string.cd_filter_transit_type)).performClick()
        // First click from Any selects only Train
        composeRule.onNodeWithText(str(CommonR.string.common_mode_train)).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Parramatta").assertIsDisplayed()
        composeRule.onNodeWithText("Town Hall").assertDoesNotExist()
        // Selecting the remaining mode snaps back to Any (shows both)
        composeRule.onNodeWithText(str(CommonR.string.common_mode_ferry)).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Parramatta").assertIsDisplayed()
        composeRule.onNodeWithText("Town Hall").assertIsDisplayed()
    }
}
