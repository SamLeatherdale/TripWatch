package com.samleatherdale.tripwatch.wear.ui.tile.layouts

import android.content.Context
import androidx.wear.protolayout.DeviceParametersBuilders
import androidx.wear.protolayout.material.ChipColors
import androidx.wear.protolayout.material.CompactChip
import androidx.wear.protolayout.material.Text
import androidx.wear.protolayout.material.Typography
import androidx.wear.protolayout.material.layouts.PrimaryLayout
import androidx.wear.tiles.tooling.preview.TilePreviewData
import androidx.wear.tiles.tooling.preview.TilePreviewHelper
import com.samleatherdale.tripwatch.wear.ui.tile.WearTilePreviewAll
import com.samleatherdale.tripwatch.wear.ui.tile.components.getLaunchActivityClickable
import com.samleatherdale.tripwatch.wear.ui.tile.onSurfaceProp
import com.samleatherdale.tripwatch.wear.ui.tile.onTilePreviewResourceRequest
import com.samleatherdale.tripwatch.wear.ui.tile.primaryProp

fun emptyTileLayout(
    context: Context,
    deviceParameters: DeviceParametersBuilders.DeviceParameters
): PrimaryLayout {
    return PrimaryLayout.Builder(deviceParameters)
        .setResponsiveContentInsetEnabled(true)
        .setPrimaryLabelTextContent(
            Text.Builder(context, "No trips loaded")
                .setTypography(Typography.TYPOGRAPHY_BODY1)
                .setColor(onSurfaceProp)
                .build()
        )
        .setPrimaryChipContent(
            CompactChip.Builder(
                context,
                "Open app",
                getLaunchActivityClickable(context),
                deviceParameters
            )
                .setChipColors(
                    ChipColors(
                        primaryProp,
                        onSurfaceProp
                    )
                )
                .build()
        )
        .build()
}

@WearTilePreviewAll
private fun emptyListTilePreview(context: Context) = TilePreviewData(
    onTileResourceRequest = onTilePreviewResourceRequest,
    onTileRequest = { request ->
        TilePreviewHelper.singleTimelineEntryTileBuilder(
            emptyTileLayout(
                context,
                request.deviceConfiguration
            )
        ).build()
    }
)