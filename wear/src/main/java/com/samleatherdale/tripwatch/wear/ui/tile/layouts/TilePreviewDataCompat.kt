package com.samleatherdale.tripwatch.wear.ui.tile.layouts

import android.content.Context
import androidx.wear.protolayout.LayoutElementBuilders.LayoutElement
import androidx.wear.protolayout.material3.MaterialScope
import androidx.wear.protolayout.material3.materialScopeWithResources
import androidx.wear.tiles.tile
import androidx.wear.tiles.timeline
import androidx.wear.tiles.timelineEntry
import androidx.wear.tiles.tooling.preview.TilePreviewData
import com.samleatherdale.tripwatch.wear.ui.tile.tileColorScheme

internal object TilePreviewDataCompat {
    fun singleEntry(
        context: Context,
        layout: MaterialScope.() -> LayoutElement
    ): TilePreviewData = TilePreviewData { request ->
        tile(
            timeline = timeline(
                timelineEntry(
                    layout = materialScopeWithResources(
                        context = context,
                        protoLayoutScope = request.scope,
                        deviceConfiguration = request.deviceConfiguration,
                        defaultColorScheme = tileColorScheme,
                        layout = layout
                    )
                )
            )
        )
    }
}
