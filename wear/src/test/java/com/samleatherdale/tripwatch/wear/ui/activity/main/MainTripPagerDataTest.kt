package com.samleatherdale.tripwatch.wear.ui.activity.main

import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.common.model.TripPlannerTransportationProperties
import com.samleatherdale.tripwatch.common.model.getTripPlannerResponseExample
import com.samleatherdale.tripwatch.wear.model.TripUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class MainTripPagerDataTest {
    private val baseJourney = getTripPlannerResponseExample().first()

    private fun journeyWithId(id: String): TripPlannerJourney {
        val firstLeg = baseJourney.legs.first()
        return baseJourney.copy(
            legs = listOf(
                firstLeg.copy(
                    transportation = firstLeg.transportation.copy(
                        properties = TripPlannerTransportationProperties(RealtimeTripId = id)
                    )
                )
            )
        )
    }

    @Test
    fun keepsChronologicalOrderWhenSelectedTripIsAfterEarlierTrips() {
        val earlier = journeyWithId("trip-earlier")
        val selected = journeyWithId("trip-selected")
        val later = journeyWithId("trip-later")

        val data = buildMainTripPagerData(
            uiState = TripUiState.Success(listOf(earlier, selected, later)),
            currentTrip = JourneyWithSource(JourneySource.Selected, selected),
            isNavigation = false,
            legCount = 1,
        )

        assertEquals(1, data.currentPageIndex)
        assertEquals(
            listOf("trip-earlier", "trip-selected", "trip-later"),
            data.pages.map { it.journey?.getId() }
        )
        assertEquals(
            listOf(JourneySource.NoneSelected, JourneySource.Selected, JourneySource.NoneSelected),
            data.pages.map { it.source }
        )
    }

    @Test
    fun keepsChronologicalOrderWhenFirstUpcomingTripIsAfterDepartedTrip() {
        val departed = journeyWithId("trip-departed")
        val upcoming = journeyWithId("trip-upcoming")
        val later = journeyWithId("trip-later")

        val data = buildMainTripPagerData(
            uiState = TripUiState.Success(listOf(departed, upcoming, later)),
            currentTrip = JourneyWithSource(JourneySource.NoneSelected, upcoming),
            isNavigation = false,
            legCount = 1,
        )

        assertEquals(1, data.currentPageIndex)
        assertEquals(
            listOf("trip-departed", "trip-upcoming", "trip-later"),
            data.pages.map { it.journey?.getId() }
        )
    }

    @Test
    fun returnsFirstPageWhenSelectedTripIsAlreadyFirst() {
        val first = journeyWithId("trip-1")
        val second = journeyWithId("trip-2")

        val data = buildMainTripPagerData(
            uiState = TripUiState.Success(listOf(first, second)),
            currentTrip = JourneyWithSource(JourneySource.Selected, first),
            isNavigation = false,
            legCount = 1,
        )

        assertEquals(0, data.currentPageIndex)
        assertEquals(listOf("trip-1", "trip-2"), data.pages.map { it.journey?.getId() })
    }

    @Test
    fun usesLegPagesInNavigationMode() {
        val earlier = journeyWithId("trip-earlier")
        val selected = journeyWithId("trip-selected")
        val current = JourneyWithSource(JourneySource.Selected, selected)

        val data = buildMainTripPagerData(
            uiState = TripUiState.Success(listOf(earlier, selected)),
            currentTrip = current,
            isNavigation = true,
            legCount = 3,
        )

        assertEquals(0, data.currentPageIndex)
        assertEquals(3, data.pages.size)
        assertEquals(List(3) { current }, data.pages)
    }

    @Test
    fun returnsSinglePageWhenLoadingOrEmpty() {
        val loadingData = buildMainTripPagerData(
            uiState = TripUiState.Initial,
            currentTrip = JourneyWithSource(JourneySource.NoneSelected, null),
            isNavigation = false,
            legCount = 1,
        )
        assertEquals(0, loadingData.currentPageIndex)
        assertEquals(1, loadingData.pages.size)

        val emptyData = buildMainTripPagerData(
            uiState = TripUiState.Success(emptyList()),
            currentTrip = JourneyWithSource(JourneySource.NoneSelected, null),
            isNavigation = false,
            legCount = 1,
        )
        assertEquals(0, emptyData.currentPageIndex)
        assertEquals(1, emptyData.pages.size)
    }

    @Test
    fun fallsBackToPrependingWhenCurrentTripNotInList() {
        val first = journeyWithId("trip-1")
        val missing = journeyWithId("trip-missing")
        val current = JourneyWithSource(JourneySource.NotFound, missing)

        val data = buildMainTripPagerData(
            uiState = TripUiState.Success(listOf(first)),
            currentTrip = current,
            isNavigation = false,
            legCount = 1,
        )

        assertEquals(0, data.currentPageIndex)
        assertEquals(listOf("trip-missing", "trip-1"), data.pages.map { it.journey?.getId() })
        assertEquals(JourneySource.NotFound, data.pages.first().source)
    }

    @Test
    fun refreshKeepsUserOnSameTripIdWhenListShifts() {
        val b = journeyWithId("trip-b")
        val c = journeyWithId("trip-c")
        val d = journeyWithId("trip-d")

        val pages = listOf(b, c, d).map { JourneyWithSource(JourneySource.NoneSelected, it) }

        val target = resolvePageIndexAfterRefresh(
            pages = pages,
            lastViewedTripId = "trip-c",
            fallbackIndex = 2,
        )
        assertEquals(1, target)
    }

    @Test
    fun refreshFallsBackToClampedIndexWhenViewedTripDisappears() {
        val b = journeyWithId("trip-b")
        val c = journeyWithId("trip-c")

        val pages = listOf(b, c).map { JourneyWithSource(JourneySource.NoneSelected, it) }

        assertEquals(
            1,
            resolvePageIndexAfterRefresh(
                pages = pages,
                lastViewedTripId = "trip-expired",
                fallbackIndex = 2,
            )
        )
        assertEquals(
            0,
            resolvePageIndexAfterRefresh(
                pages = pages,
                lastViewedTripId = "trip-expired",
                fallbackIndex = 0,
            )
        )
    }

    @Test
    fun refreshReturnsZeroForEmptyPages() {
        assertEquals(
            0,
            resolvePageIndexAfterRefresh(
                pages = emptyList(),
                lastViewedTripId = "trip-a",
                fallbackIndex = 3,
            )
        )
    }

    @Test
    fun focusKeyIgnoresAutomaticCurrentTripChangesButTracksExplicitChanges() {
        val beforeDeparture = buildMainTripFocusKey(
            isNavigation = false,
            hasTrips = true,
            watchedTripId = null,
        )
        val afterDeparture = buildMainTripFocusKey(
            isNavigation = false,
            hasTrips = true,
            watchedTripId = null,
        )
        assertEquals(beforeDeparture, afterDeparture)

        assertNotEquals(
            beforeDeparture,
            buildMainTripFocusKey(isNavigation = false, hasTrips = false, watchedTripId = null)
        )
        assertNotEquals(
            beforeDeparture,
            buildMainTripFocusKey(isNavigation = false, hasTrips = true, watchedTripId = "trip-b")
        )
        assertNotEquals(
            beforeDeparture,
            buildMainTripFocusKey(isNavigation = true, hasTrips = true, watchedTripId = null)
        )
    }
}
