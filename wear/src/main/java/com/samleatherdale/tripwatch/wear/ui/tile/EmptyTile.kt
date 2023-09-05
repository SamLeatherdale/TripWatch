package com.samleatherdale.tripwatch.wear.ui.tile

import android.content.ComponentName
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.wear.protolayout.ActionBuilders
import androidx.wear.protolayout.DeviceParametersBuilders
import androidx.wear.protolayout.ModifiersBuilders
import androidx.wear.protolayout.material.ChipColors
import androidx.wear.protolayout.material.CompactChip
import androidx.wear.protolayout.material.Text
import androidx.wear.protolayout.material.Typography
import androidx.wear.protolayout.material.layouts.PrimaryLayout
import com.google.android.horologist.compose.tools.LayoutRootPreview
import com.samleatherdale.tripwatch.wear.ui.activity.main.MainActivity
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview

fun emptyTileLayout(
    context: Context,
    deviceParameters: DeviceParametersBuilders.DeviceParameters
): PrimaryLayout {
    val mainActivityComponent = ComponentName(
        context,
        MainActivity::class.java
    )
    val clickable = ModifiersBuilders.Clickable.Builder()
        .setOnClick(
            ActionBuilders.launchAction(
                mainActivityComponent,
            )
        ).build()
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
                clickable,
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