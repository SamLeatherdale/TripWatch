package com.samleatherdale.tripwatch.wear.ui.tile

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.wear.protolayout.ColorBuilders.ColorProp
import androidx.wear.protolayout.DeviceParametersBuilders.DeviceParameters
import androidx.wear.protolayout.DimensionBuilders
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.LayoutElementBuilders.*
import androidx.wear.protolayout.ModifiersBuilders
import androidx.wear.protolayout.material.Chip
import androidx.wear.protolayout.material.ChipColors
import androidx.wear.protolayout.material.Text
import androidx.wear.protolayout.material.Typography
import androidx.wear.protolayout.material.layouts.PrimaryLayout
import com.google.android.horologist.compose.tools.LayoutRootPreview
import com.google.android.horologist.compose.tools.buildDeviceParameters
import com.samleatherdale.tripwatch.common.model.TripPlannerTransportation
import com.samleatherdale.tripwatch.common.model.getTripPlannerResponseExample
import com.samleatherdale.tripwatch.common.util.formatUserTime
import com.samleatherdale.tripwatch.common.util.getHoursMinutesDiff
import com.samleatherdale.tripwatch.wear.ui.activity.main.TripUiState

const val surface = 0xFF303133.toInt()
const val onSurface = 0xFFFAFAFA.toInt()
val onSurfaceProp = ColorProp.Builder(onSurface).build()

fun emptyTileLayout(
    context: Context,
    deviceParameters: DeviceParameters
): PrimaryLayout {
    return PrimaryLayout.Builder(deviceParameters)
        .setContent(
            Column.Builder()
                .setWidth(DimensionBuilders.ExpandedDimensionProp.Builder().build())
                .addContent(
                    Text.Builder(context, "No trips loaded")
                        .setTypography(Typography.TYPOGRAPHY_BODY1)
                        .setColor(onSurfaceProp)
                        .setModifiers(
                            ModifiersBuilders.Modifiers.Builder()
                                .setPadding(
                                    ModifiersBuilders.Padding.Builder()
                                        .setAll(DimensionBuilders.dp(8f))
                                        .build()
                                )
                                .build()
                        )
                        .build()
                )
                .build()
        )
        .build()
}

fun tileLayout(
    context: Context,
    deviceParameters: DeviceParameters,
    tripUiState: TripUiState.Success
): PrimaryLayout {
    val column =
        Column.Builder()
            .setWidth(DimensionBuilders.ExpandedDimensionProp.Builder().build())
            .addContent(
                Text.Builder(
                    context,
                    "Last refreshed ${formatUserTime(context, tripUiState.fetchTime, true)}"
                )
                    .setTypography(Typography.TYPOGRAPHY_CAPTION3)
                    .setColor(onSurfaceProp)
                    .setModifiers(
                        ModifiersBuilders.Modifiers.Builder()
                            .setPadding(
                                ModifiersBuilders.Padding.Builder()
                                    .setAll(DimensionBuilders.dp(4f))
                                    .build()
                            )
                            .build()
                    )
                    .build()
            )
    tripUiState.journeys.take(2).forEach {
        column.addContent(
            Chip.Builder(
                context,
                ModifiersBuilders.Clickable.Builder().build(),
                deviceParameters,
            )
                .setWidth(DimensionBuilders.ExpandedDimensionProp.Builder().build())
                .setChipColors(
                    ChipColors(
                        it.legs.first().transportation.getTransportMode()?.color?.toArgb()
                            ?: surface,
                        onSurface
                    )
                )
                .setCustomContent(
                    Column.Builder()
                        .setWidth(DimensionBuilders.ExpandedDimensionProp.Builder().build())
                        .addContent(
                            Row.Builder()
                                .setWidth(
                                    DimensionBuilders.ExpandedDimensionProp.Builder().build()
                                )
                                .addContent(
                                    Row.Builder()
                                        .setWidth(
                                            DimensionBuilders.ExpandedDimensionProp.Builder()
                                                .build()
                                        )
                                        .addContent(
                                            Text.Builder(
                                                context,
                                                formatUserTime(context, it.getDepartureEst(), true)
                                            )
                                                .setColor(onSurfaceProp)
                                                .setTypography(Typography.TYPOGRAPHY_CAPTION1)
                                                .build()
                                        )
                                        .build()
                                )
                                .addContent(
                                    Box.Builder()
                                        .setHorizontalAlignment(HORIZONTAL_ALIGN_END)
                                        .addContent(
                                            tileTransportIcon(it.legs[0].transportation)
                                        )
                                        .build()
                                )
                                .build()
                        )
                        .addContent(
                            Row.Builder()
                                .setWidth(
                                    DimensionBuilders.ExpandedDimensionProp.Builder().build()
                                )
                                .addContent(
                                    Row.Builder()
                                        .setWidth(
                                            DimensionBuilders.ExpandedDimensionProp.Builder()
                                                .build()
                                        )
                                        .addContent(
                                            Text.Builder(
                                                context,
                                                formatUserTime(context, it.getArrivalEst(), true)
                                            )
                                                .setColor(onSurfaceProp)
                                                .setTypography(Typography.TYPOGRAPHY_CAPTION2)
                                                .build()
                                        )
                                        .build()
                                )
                                .addContent(
                                    Text.Builder(
                                        context,
                                        getHoursMinutesDiff(
                                            it.getDepartureEst(),
                                            it.getArrivalEst()
                                        )
                                    )
                                        .setColor(onSurfaceProp)
                                        .setTypography(Typography.TYPOGRAPHY_CAPTION2)
                                        .build()
                                )
                                .build()
                        )
                        .build()
                )
                .build()
        )
    }
    return PrimaryLayout.Builder(deviceParameters)
        .setContent(
            column
                .build()
        )
        .build()
}

private fun tileTransportIcon(
    transportation: TripPlannerTransportation
): LayoutElement {
    return LayoutElementBuilders.Text.Builder()
        .setModifiers(
            ModifiersBuilders.Modifiers.Builder()
                .setBorder(
                    ModifiersBuilders.Border.Builder()
                        .setWidth(DimensionBuilders.dp(1f))
                        .setColor(onSurfaceProp)
                        .build()
                )
                .setPadding(
                    ModifiersBuilders.Padding.Builder()
                        .setAll(DimensionBuilders.dp(4f))
                        .build()
                )
                .setBackground(
                    ModifiersBuilders.Background.Builder()
                        .setCorner(
                            ModifiersBuilders.Corner.Builder()
                                .setRadius(
                                    DimensionBuilders.dp(20f)
                                )
                                .build()
                        )
                        .build()
                )
                .build()
        )
        .setText(transportation.getTransportText(false))
        .build()
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun TripTilePreview() {
    val context = LocalContext.current
    LayoutRootPreview(
        tileLayout(
            context,
            context.deviceParams(),
            TripUiState.Success(
                getTripPlannerResponseExample()
            )
        )
    )
}


@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun EmptyTilePreview() {
    val context = LocalContext.current
    LayoutRootPreview(
        emptyTileLayout(
            context,
            context.deviceParams()
        )
    )
}


private fun Context.deviceParams() = buildDeviceParameters(resources)
