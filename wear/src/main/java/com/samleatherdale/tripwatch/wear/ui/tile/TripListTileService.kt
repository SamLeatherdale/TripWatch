package com.samleatherdale.tripwatch.wear.ui.tile

import android.util.Log
import androidx.wear.protolayout.LayoutElementBuilders.Layout
import androidx.wear.protolayout.ResourceBuilders
import androidx.wear.protolayout.TimelineBuilders
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.RequestBuilders.TileRequest
import androidx.wear.tiles.TileBuilders
import com.google.android.horologist.tiles.SuspendingTileService
import com.samleatherdale.tripwatch.wear.WearApp
import com.samleatherdale.tripwatch.wear.ui.tile.layouts.emptyTileLayout
import com.samleatherdale.tripwatch.wear.ui.tile.layouts.tripListLayout
import com.samleatherdale.tripwatch.wear.util.dataStore
import com.samleatherdale.tripwatch.wear.util.getCachedTrips
import com.samleatherdale.tripwatch.wear.util.getSelectedTrip

class TripListTileService : SuspendingTileService() {
    companion object {
        private const val RESOURCES_VERSION = "1"
        private const val TAG = "TripListTileService"
        fun updateTiles() {
            Log.d(TAG, "Update all tiles")
            getUpdater(WearApp.getInstance()).requestUpdate(TripListTileService::class.java)
        }
    }

    override suspend fun tileRequest(requestParams: TileRequest): TileBuilders.Tile {
        val dataStore = WearApp.getInstance().dataStore
        val tripState = dataStore.getCachedTrips()
        val selectedTrip = dataStore.getSelectedTrip()

        Log.d(TAG, "Building timeline for ${tripState?.journeys?.size} trips")

        val timeline = TimelineBuilders.Timeline.Builder()
        tripState?.let {
            it.journeys.forEachIndexed { index, journey ->
                // Grab this and the next two trips, if available
                val trips = it.journeys.subList(index, it.journeys.size).take(3)
                val validity = TimelineBuilders.TimeInterval.Builder()
                    .setEndMillis(
                        journey.getDepartureEst().toInstant().toEpochMilli()
                    )
                if (index > 0) {
                    // If this is not the first trip, set the start time to the previous trip's departure
                    validity.setStartMillis(
                        it.journeys[index - 1].getDepartureEst().toInstant().toEpochMilli()
                    )
                }
                timeline.addTimelineEntry(
                    TimelineBuilders.TimelineEntry.Builder()
                        .setValidity(
                            validity.build()
                        ).setLayout(
                            Layout.Builder()
                                .setRoot(
                                    tripListLayout(
                                        context = WearApp.getInstance(),
                                        deviceParameters = requestParams.deviceConfiguration,
                                        trips = trips,
                                        selectedTrip = selectedTrip
                                    )
                                ).build()
                        ).build()
                )
            }
        }
        // Add fallback empty list tile, which has infinite validity
        timeline.addTimelineEntry(
            TimelineBuilders.TimelineEntry.Builder()
                .setLayout(
                    Layout.Builder()
                        .setRoot(
                            emptyTileLayout(
                                context = WearApp.getInstance(),
                                deviceParameters = requestParams.deviceConfiguration
                            )
                        ).build()
                ).build()
        ).build()

        return TileBuilders.Tile.Builder()
            .setResourcesVersion(RESOURCES_VERSION)
            .setTileTimeline(timeline.build())
            .build()
    }

    override suspend fun resourcesRequest(requestParams: RequestBuilders.ResourcesRequest): ResourceBuilders.Resources {
        return ResourceBuilders.Resources.Builder()
            .apply(getResources)
            .setVersion(RESOURCES_VERSION)
            .build()
    }
}