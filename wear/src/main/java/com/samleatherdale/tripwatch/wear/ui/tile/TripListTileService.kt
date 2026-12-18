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
import com.samleatherdale.tripwatch.wear.ui.tile.layouts.emptyTileLayout
import com.samleatherdale.tripwatch.wear.ui.tile.layouts.tripListLayout
import com.samleatherdale.tripwatch.wear.util.dataStore
import com.samleatherdale.tripwatch.wear.util.getCachedTrips
import com.samleatherdale.tripwatch.wear.util.getSelectedTrip

class TripListTileService : Material3TileService(defaultColorScheme = tileColorScheme) {
    companion object {
        private const val TAG = "TripListTileService"
        fun updateTiles() {
            Log.d(TAG, "Update all tiles")
            getUpdater(WearApp.getInstance()).requestUpdate(TripListTileService::class.java)
        }
    }

    override suspend fun MaterialScope.tileResponse(requestParams: TileRequest): TileBuilders.Tile {
        val dataStore = WearApp.getInstance().dataStore
        val tripState = dataStore.getCachedTrips()
        val selectedTrip = dataStore.getSelectedTrip()

        Log.d(TAG, "Building timeline for ${tripState?.journeys?.size} trips")

        val entries = buildList {
            tripState?.journeys?.forEachIndexed { index, journey ->
                // Grab this and the next two trips, if available
                val trips = tripState.journeys.subList(index, tripState.journeys.size).take(3)
                val validity = TimelineBuilders.TimeInterval.Builder()
                    .setEndMillis(
                        journey.getDepartureEst().toInstant().toEpochMilli()
                    )
                if (index > 0) {
                    // If this is not the first trip, set the start time to the previous trip's departure
                    validity.setStartMillis(
                        tripState.journeys[index - 1].getDepartureEst().toInstant().toEpochMilli()
                    )
                }
                add(
                    timelineEntry(
                        layout = tripListLayout(
                            trips = trips,
                            selectedTrip = selectedTrip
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
