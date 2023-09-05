package com.samleatherdale.tripwatch.wear.ui.tile

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.wear.protolayout.DeviceParametersBuilders
import androidx.wear.protolayout.material.ChipColors
import androidx.wear.protolayout.material.CompactChip
import androidx.wear.protolayout.material.Text
import androidx.wear.protolayout.material.Typography
import androidx.wear.protolayout.material.layouts.PrimaryLayout
import com.google.android.horologist.compose.tools.LayoutRootPreview
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview

fun emptyTileLayout(
    context: Context,
    deviceParameters: DeviceParametersBuilders.DeviceParameters
): PrimaryLayout {
    return PrimaryLayout.Builder(deviceParameters)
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

@WearPreview
@Composable
private fun EmptyListTilePreview() {
    val context = LocalContext.current
    LayoutRootPreview(
        emptyTileLayout(
            context,
            context.deviceParams()
        )
    )
}