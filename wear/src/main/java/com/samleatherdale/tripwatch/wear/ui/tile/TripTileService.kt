package com.samleatherdale.tripwatch.wear.ui.tile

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
class TripTileService : SuspendingTileService() {

    override suspend fun tileRequest(requestParams: TileRequest): TileBuilders.Tile {
        val dataStore = WearApp.getInstance().dataStore
        val tripState = dataStore.getCachedTrips()

        val singleTileTimeline = TimelineBuilders.Timeline.Builder()
            .addTimelineEntry(
                TimelineBuilders.TimelineEntry.Builder()
                    .setLayout(
                        Layout.Builder()
                            .setRoot(
                                tripState?.let {
                                    tileLayout(
                                        WearApp.getInstance(),
                                        requestParams.deviceConfiguration,
                                        it,
                                    )
                                } ?: emptyTileLayout(
                                    WearApp.getInstance(),
                                    requestParams.deviceConfiguration
                                )
                            )
                            .build()
                    )
                    .build()
            )
            .build()

        return TileBuilders.Tile.Builder()
            .setResourcesVersion(RESOURCES_VERSION)
            .setTileTimeline(singleTileTimeline)
            .build()
    }

    override suspend fun resourcesRequest(requestParams: RequestBuilders.ResourcesRequest): ResourceBuilders.Resources {
        return ResourceBuilders.Resources.Builder()
            .setVersion(RESOURCES_VERSION)
            .build()
    }
}