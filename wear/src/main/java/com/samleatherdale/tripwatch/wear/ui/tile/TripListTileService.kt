package com.samleatherdale.tripwatch.wear.ui.tile

import android.util.Log
import androidx.wear.protolayout.LayoutElementBuilders.Layout
import androidx.wear.protolayout.ResourceBuilders
import androidx.wear.protolayout.TimelineBuilders
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.RequestBuilders.TileRequest
import androidx.wear.tiles.TileBuilders
import com.google.android.horologist.annotations.ExperimentalHorologistApi
import com.google.android.horologist.tiles.SuspendingTileService
import com.samleatherdale.tripwatch.wear.WearApp
import com.samleatherdale.tripwatch.wear.util.dataStore
import com.samleatherdale.tripwatch.wear.util.getCachedTrips

private const val RESOURCES_VERSION = "0"

@OptIn(ExperimentalHorologistApi::class)
class TripListTileService : SuspendingTileService() {
    companion object {
        private const val TAG = "TripListTileService"
        fun updateTiles() {
            Log.v(TAG, "Update all tiles")
            getUpdater(WearApp.getInstance()).requestUpdate(TripListTileService::class.java)
        }
    }

    override suspend fun tileRequest(requestParams: TileRequest): TileBuilders.Tile {
        val dataStore = WearApp.getInstance().dataStore
        val tripState = dataStore.getCachedTrips()

        val timeline = TimelineBuilders.Timeline.Builder()
        tripState?.let {
            it.journeys.forEachIndexed { index, journey ->
                // Grab this and the following trip, if available
                val trips = it.journeys.subList(index, it.journeys.size)
                timeline.addTimelineEntry(
                    TimelineBuilders.TimelineEntry.Builder()
                        .setValidity(
                            TimelineBuilders.TimeInterval.Builder()
                                .setEndMillis(
                                    journey.getDepartureEst().toInstant().toEpochMilli()
                                )
                                .build()
                        ).setLayout(
                            Layout.Builder()
                                .setRoot(
                                    tripListLayout(
                                        WearApp.getInstance(),
                                        requestParams.deviceConfiguration,
                                        trips,
                                        it.fetchTime
                                    )
                                ).build()
                        ).build()
                )
            }
        }
        // Add fallback empty list tile,  which has infinite validity
        timeline.addTimelineEntry(
            TimelineBuilders.TimelineEntry.Builder()
                .setLayout(
                    Layout.Builder()
                        .setRoot(
                            emptyTripList(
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

    override suspend fun resourcesRequest(requestParams: RequestBuilders.ResourcesRequest): ResourceBuilders.Resources {
        return ResourceBuilders.Resources.Builder()
            .setVersion(RESOURCES_VERSION)
            .build()
    }
}