package com.samleatherdale.tripwatch.wear.ui.tile

import android.util.Log
import androidx.wear.protolayout.TimelineBuilders
import androidx.wear.protolayout.material3.MaterialScope
import androidx.wear.tiles.Material3TileService
import androidx.wear.tiles.RequestBuilders.TileRequest
import androidx.wear.tiles.TileBuilders
import androidx.wear.tiles.tile
import androidx.wear.tiles.timeline
import androidx.wear.tiles.timelineEntry
import com.samleatherdale.tripwatch.wear.WearApp
import com.samleatherdale.tripwatch.wear.ui.activity.main.getNavigationJourneyDetails
import com.samleatherdale.tripwatch.wear.ui.activity.main.getOverviewJourneyDetails
import com.samleatherdale.tripwatch.wear.ui.tile.layouts.currentTripLayout
import com.samleatherdale.tripwatch.wear.ui.tile.layouts.emptyTileLayout
import com.samleatherdale.tripwatch.wear.util.Preferences
import com.samleatherdale.tripwatch.wear.util.dataStore
import com.samleatherdale.tripwatch.wear.util.getCachedTrips
import com.samleatherdale.tripwatch.wear.util.getSelectedTrip

class CurrentTripTileService : Material3TileService(defaultColorScheme = tileColorScheme) {
    companion object {
        private const val TAG = "CurrentTripTileService"
        fun updateTiles() {
            Log.d(TAG, "Update all tiles")
            getUpdater(WearApp.getInstance()).requestUpdate(CurrentTripTileService::class.java)
        }
    }

    override suspend fun MaterialScope.tileResponse(requestParams: TileRequest): TileBuilders.Tile {
        val dataStore = WearApp.getInstance().dataStore
        val tripState = dataStore.getCachedTrips()
        val selectedTrip = dataStore.getSelectedTrip()

        Log.d(TAG, "Building timeline for ${tripState?.journeys?.size} trips")

        val entries = buildList {
            if (selectedTrip != null) {
                val allDetails = if (Preferences().getIsNavigation()) {
                    // Add all legs of current trip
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
                        .setEndMillis(
                            journeyDetails.timeEst.toInstant().toEpochMilli()
                        )
                        .build()

                    add(
                        timelineEntry(
                            layout = currentTripLayout(
                                trip = selectedTrip,
                                journeyDetails = journeyDetails,
                                isSelected = true,
                                isNavigating = index > 0
                            ),
                            validity = validity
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
                val validity = TimelineBuilders.TimeInterval.Builder()
                    .setEndMillis(
                        trip.getDepartureEst().toInstant().toEpochMilli()
                    )
                if (index > 0) {
                    validity.setStartMillis(
                        journeyList[index - 1].getDepartureEst().toInstant().toEpochMilli()
                    )
                }
                add(
                    timelineEntry(
                        layout = currentTripLayout(
                            trip = trip,
                            journeyDetails = getOverviewJourneyDetails(trip),
                            isSelected = false,
                            isNavigating = false
                        ),
                        validity = validity.build()
                    )
                )
            }

            // Add fallback empty list tile, which has infinite validity
            add(
                timelineEntry(
                    layout = emptyTileLayout()
                )
            )
        }

        return tile(
            timeline = timeline(*entries.toTypedArray())
        )
    }
}
