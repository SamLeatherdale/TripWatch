package com.samleatherdale.tripwatch.wear.ui.tile

import android.util.Log
import androidx.wear.protolayout.LayoutElementBuilders.Layout
import androidx.wear.protolayout.LayoutElementBuilders.LayoutElement
import androidx.wear.protolayout.ResourceBuilders
import androidx.wear.protolayout.TimelineBuilders
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.RequestBuilders.TileRequest
import androidx.wear.tiles.TileBuilders
import com.google.android.horologist.tiles.SuspendingTileService
import com.samleatherdale.tripwatch.wear.WearApp
import com.samleatherdale.tripwatch.wear.ui.activity.main.getNavigationJourneyDetails
import com.samleatherdale.tripwatch.wear.ui.activity.main.getOverviewJourneyDetails
import com.samleatherdale.tripwatch.wear.ui.tile.layouts.currentTripLayout
import com.samleatherdale.tripwatch.wear.ui.tile.layouts.emptyTileLayout
import com.samleatherdale.tripwatch.wear.util.Preferences
import com.samleatherdale.tripwatch.wear.util.dataStore
import com.samleatherdale.tripwatch.wear.util.getCachedTrips
import com.samleatherdale.tripwatch.wear.util.getSelectedTrip

class CurrentTripTileService : SuspendingTileService() {
    companion object {
        private const val RESOURCES_VERSION = "1"
        private const val TAG = "CurrentTripTileService"
        fun updateTiles() {
            Log.d(TAG, "Update all tiles")
            getUpdater(WearApp.getInstance()).requestUpdate(CurrentTripTileService::class.java)
        }
    }

    override suspend fun tileRequest(requestParams: TileRequest): TileBuilders.Tile {
        val deviceParameters = requestParams.deviceConfiguration
        val dataStore = WearApp.getInstance().dataStore
        val tripState = dataStore.getCachedTrips()
        val selectedTrip = dataStore.getSelectedTrip()

        Log.d(TAG, "Building timeline for ${tripState?.journeys?.size} trips")

        val timeline = TimelineBuilders.Timeline.Builder()

        if (selectedTrip != null) {
            val allDetails = if (Preferences().getIsNavigation()) {
                // Add all legs of current trip
                // Repeat the first item to be the "pre-departure" stage
                selectedTrip.getAllLegInfo(selectedTrip.getLegsWithChangeovers()).map {
                    getNavigationJourneyDetails(currentLegInfo = it)
                }
            } else {
                listOf(
                    getOverviewJourneyDetails(selectedTrip, true),
                    getOverviewJourneyDetails(selectedTrip, false)
                )
            }
            allDetails.forEachIndexed { index, journeyDetails ->
                val validity = TimelineBuilders.TimeInterval.Builder()
                validity.setEndMillis(
                    journeyDetails.timeEst.toInstant().toEpochMilli()
                )

                timeline.addTimelineEntry(
                    createTimelineEntry(
                        validity.build(),
                        currentTripLayout(
                            context = WearApp.getInstance(),
                            deviceParameters = deviceParameters,
                            trip = selectedTrip,
                            journeyDetails = journeyDetails,
                            isSelected = true,
                            isNavigating = index > 0
                        )
                    )
                )
            }
        }

        val journeyList = (tripState?.journeys ?: listOf()).filter { trip ->
            // Only get trips starting after selected has ended
            selectedTrip?.let {
                trip.getDepartureEst() >= selectedTrip.getArrivalEst()
            } ?: true
        }
        journeyList.forEachIndexed { index, trip ->
            // If a trip is selected, it is valid until the end of the trip
            val validity = TimelineBuilders.TimeInterval.Builder()
            validity.setEndMillis(
                trip.getDepartureEst().toInstant().toEpochMilli()
            )
            if (index > 0) {
                // If this is not the first trip, set the start time to the previous trip's departure
                validity.setStartMillis(
                    journeyList[index - 1].getDepartureEst().toInstant().toEpochMilli()
                )
            }
            timeline.addTimelineEntry(
                createTimelineEntry(
                    validity.build(),
                    currentTripLayout(
                        context = WearApp.getInstance(),
                        deviceParameters = deviceParameters,
                        trip = trip,
                        journeyDetails = getOverviewJourneyDetails(trip),
                        isSelected = false,
                        isNavigating = false
                    )
                )
            )
        }
        // Add fallback empty list tile, which has infinite validity
        timeline.addTimelineEntry(
            TimelineBuilders.TimelineEntry.Builder()
                .setLayout(
                    Layout.Builder()
                        .setRoot(
                            emptyTileLayout(
                                WearApp.getInstance(),
                                requestParams.deviceConfiguration
                            )
                        ).build()
                ).build()
        ).build()

        return TileBuilders.Tile.Builder()
            .setResourcesVersion(RESOURCES_VERSION)
            .setTileTimeline(timeline.build())
            .build()
    }

    private fun createTimelineEntry(
        validity: TimelineBuilders.TimeInterval,
        layoutElement: LayoutElement
    ): TimelineBuilders.TimelineEntry {
        return TimelineBuilders.TimelineEntry.Builder()
            .setValidity(
                validity
            ).setLayout(
                Layout.Builder()
                    .setRoot(
                        layoutElement
                    ).build()
            ).build()
    }

    override suspend fun resourcesRequest(requestParams: RequestBuilders.ResourcesRequest): ResourceBuilders.Resources {
        return ResourceBuilders.Resources.Builder()
            .apply(getResources)
            .setVersion(RESOURCES_VERSION)
            .build()
    }
}