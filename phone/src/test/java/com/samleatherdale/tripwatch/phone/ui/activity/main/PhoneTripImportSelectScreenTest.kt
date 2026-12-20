package com.samleatherdale.tripwatch.phone.ui.activity.main

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
    fun selectAllDeselectAllAndImport_passesExpectedTrips() {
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

        composeRule.onNodeWithContentDescription("Select all trips").performClick()
        composeRule.onNodeWithContentDescription("Import selected trips").performClick()
        composeRule.waitForIdle()
        assertEquals(listOf(supportedTrip, secondTrip), imported)

        composeRule.onNodeWithContentDescription("Deselect all trips").performClick()
        composeRule.onNodeWithContentDescription("Import selected trips").performClick()
        composeRule.waitForIdle()
        assertTrue(imported!!.isEmpty())
    }

    @Test
    fun unsupportedTrip_showsDialogAndDismisses() {
        val unsupported = TripViewItem.Trip(
            segments = listOf(
                TripViewSegment.mock(
                    src = "Legacy Stop",
                    dst = "Central",
                    srcId = "123",
                    dstId = "200060",
                    timetable = "syd-trains",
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
}
