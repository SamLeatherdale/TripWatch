package com.samleatherdale.tripwatch.wear.ui.tile

import android.content.ComponentName
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.wear.protolayout.ActionBuilders
import androidx.wear.protolayout.ColorBuilders.ColorProp
import androidx.wear.protolayout.DeviceParametersBuilders.DeviceParameters
import androidx.wear.protolayout.DimensionBuilders
import androidx.wear.protolayout.LayoutElementBuilders.*
import androidx.wear.protolayout.ModifiersBuilders
import androidx.wear.protolayout.TypeBuilders
import androidx.wear.protolayout.TypeBuilders.StringLayoutConstraint
import androidx.wear.protolayout.expression.DynamicBuilders
import androidx.wear.protolayout.expression.DynamicBuilders.DynamicInstant
import androidx.wear.protolayout.material.Chip
import androidx.wear.protolayout.material.ChipColors
import androidx.wear.protolayout.material.Text
import androidx.wear.protolayout.material.Typography
import androidx.wear.protolayout.material.layouts.PrimaryLayout
import androidx.wear.tooling.preview.devices.WearDevices
import com.google.android.horologist.compose.tools.LayoutRootPreview
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.common.model.getTripPlannerResponseExample
import com.samleatherdale.tripwatch.common.theme.maybeGetLineColor
import com.samleatherdale.tripwatch.common.util.formatUserTime
import com.samleatherdale.tripwatch.common.util.getHoursMinutesDiff
import com.samleatherdale.tripwatch.common.util.getPlatformName
import com.samleatherdale.tripwatch.wear.ui.activity.main.MainActivity
import com.samleatherdale.tripwatch.wear.ui.activity.main.MainActivityRoute
import com.samleatherdale.tripwatch.wear.ui.activity.main.TripUiState
import java.time.temporal.Temporal

fun emptyTripList(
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

fun tripListLayout(
    context: Context,
    deviceParameters: DeviceParameters,
    trips: List<TripPlannerJourney>,
    updateTime: Temporal
): PrimaryLayout {
    val column =
        Column.Builder()
            .setWidth(DimensionBuilders.ExpandedDimensionProp.Builder().build())
            .addContent(
                Text.Builder(
                    context,
                    "Last refreshed ${formatUserTime(context, updateTime, true)}"
                )
                    .setTypography(Typography.TYPOGRAPHY_CAPTION3)
                    .setColor(onSurfaceProp)
                    .setModifiers(
                        ModifiersBuilders.Modifiers.Builder()
                            .setPadding(
                                ModifiersBuilders.Padding.Builder()
                                    .setAll(DimensionBuilders.dp(4f))
                                    .build()
                            ).build()
                    ).build()
            )
    trips.forEachIndexed { index, it ->
        column.addContent(
            tileChip(context, deviceParameters, it)
        )
        if (index == 0) {
            column.addContent(
                Spacer.Builder()
                    .setHeight(DimensionBuilders.dp(2f))
                    .build()
            )
        }
    }
    return PrimaryLayout.Builder(deviceParameters)
        .setContent(
            column.build()
        ).build()
}

private fun tileChip(
    context: Context,
    deviceParameters: DeviceParameters,
    trip: TripPlannerJourney
): Chip {
    val mainActivityComponent = ComponentName(
        context,
        MainActivity::class.java
    )
    val intentExtras = mapOf(
        Pair(
            MainActivity.EXTRA_START_DESTINATION,
            ActionBuilders.stringExtra(MainActivityRoute.TripDetails.buildRoute(trip.getId()))
        )
    )
    val clickable = ModifiersBuilders.Clickable.Builder()
        .setOnClick(
            ActionBuilders.launchAction(
                mainActivityComponent,
                intentExtras
            )
        ).build()

    fun firstRow(): Row {
        val row = Row.Builder()
            .setWidth(
                DimensionBuilders.ExpandedDimensionProp.Builder().build()
            ).addContent(
                Row.Builder()
                    .setWidth(
                        DimensionBuilders.ExpandedDimensionProp.Builder().build()
                    ).addContent(
                        getDynamicDepartText(context, trip)
                    )
                    .build()
            )
        val platform = getPlatformName(trip.getFromName())
        if (platform.isNotEmpty()) {
            row.addContent(
                platformIcon(context, platform)
            )
            row.addContent(
                Spacer.Builder()
                    .setWidth(DimensionBuilders.dp(4f))
                    .build()
            )
        }
        val icons = trip.legs.take(2)
        val shouldShowMore = icons.size < trip.legs.size
        icons.forEachIndexed { index, it ->
            if (index > 0) {
                row.addContent(
                    Spacer.Builder()
                        .setWidth(DimensionBuilders.dp(1f))
                        .build()
                )
            }
            if (shouldShowMore && index == icons.lastIndex) {
                row.addContent(
                    tileTransportIcon(
                        context,
                        surfaceProp,
                        "+${trip.legs.size - icons.size + 1}"
                    )
                )
            } else {
                row.addContent(
                    tileTransportIcon(
                        context,
                        maybeGetLineColor(it.transportation)?.let {
                            ColorProp.Builder(it.toArgb()).build()
                        } ?: surfaceProp,
                        it.transportation.getTransportText(false)
                    )
                )
            }

        }
        return row.build()
    }

    fun secondRow(): Row {
        return Row.Builder()
            .setWidth(
                DimensionBuilders.ExpandedDimensionProp.Builder().build()
            ).addContent(
                Row.Builder()
                    .setWidth(
                        DimensionBuilders.ExpandedDimensionProp.Builder()
                            .build()
                    ).addContent(
                        Text.Builder(
                            context,
                            trip.getDepartureArrivalString(context)
                        )
                            .setColor(onSurfaceProp)
                            .setTypography(Typography.TYPOGRAPHY_CAPTION2)
                            .build()
                    ).build()
            ).addContent(
                Text.Builder(
                    context,
                    getHoursMinutesDiff(
                        trip.getDepartureEst(),
                        trip.getArrivalEst()
                    )
                )
                    .setColor(onSurfaceProp)
                    .setTypography(Typography.TYPOGRAPHY_CAPTION2)
                    .build()
            ).build()
    }

    return Chip.Builder(
        context,
        clickable,
        deviceParameters,
    )
        .setWidth(DimensionBuilders.ExpandedDimensionProp.Builder().build())
        .setChipColors(
            ChipColors(
                maybeGetLineColor(trip.legs.first().transportation)?.toArgb()
                    ?: surface,
                onSurface
            )
        )
        .setCustomContent(
            Column.Builder()
                .setWidth(DimensionBuilders.ExpandedDimensionProp.Builder().build())
                .addContent(firstRow())
                .addContent(secondRow())
                .build()
        ).build()
}

fun getDynamicDepartText(
    context: Context,
    trip: TripPlannerJourney
): Text {
    val departureTime = DynamicInstant.withSecondsPrecision(trip.getDepartureEst().toInstant())
    val duration = DynamicInstant.platformTimeWithSecondsPrecision().durationUntil(departureTime)
    val dynamicString = TypeBuilders.StringProp.Builder(
        formatUserTime(context, trip.getDepartureEst(), true)
    )
        .setDynamicValue(
            DynamicBuilders.DynamicString
                .constant("in ")
                .concat(
                    duration.toIntMinutes().format()
                ).concat(
                    DynamicBuilders.DynamicString.constant("m")
                )
        ).build()
    return Text.Builder(
        context,
        dynamicString,
        StringLayoutConstraint.Builder("in 9999m")
            .setAlignment(TEXT_ALIGN_START)
            .build()
    )
        .setColor(onSurfaceProp)
        .setTypography(Typography.TYPOGRAPHY_CAPTION1)
        .build()
}

private fun platformIcon(
    context: Context,
    platformName: String
): LayoutElement {
    return Box.Builder()
        .setModifiers(
            ModifiersBuilders.Modifiers.Builder()
                .setBorder(
                    ModifiersBuilders.Border.Builder()
                        .setWidth(DimensionBuilders.dp(1f))
                        .setColor(onSurfaceProp)
                        .build()
                ).setPadding(
                    ModifiersBuilders.Padding.Builder()
                        .setStart(DimensionBuilders.dp(4f))
                        .setEnd(DimensionBuilders.dp(4f))
                        .setBottom(DimensionBuilders.dp(2f))
                        .setTop(DimensionBuilders.dp(2f))
                        .build()
                ).build()
        ).addContent(
            Text.Builder(
                context,
                platformName
            )
                .setColor(onSurfaceProp)
                .setTypography(Typography.TYPOGRAPHY_CAPTION3)
                .build()
        ).build()
}

private fun tileTransportIcon(
    context: Context,
    backgroundColor: ColorProp,
    text: String
): LayoutElement {
    return Box.Builder()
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
                        .setStart(DimensionBuilders.dp(4f))
                        .setEnd(DimensionBuilders.dp(4f))
                        .setBottom(DimensionBuilders.dp(2f))
                        .setTop(DimensionBuilders.dp(2f))
                        .build()
                )
                .setBackground(
                    ModifiersBuilders.Background.Builder()
                        .setColor(backgroundColor)
                        .setCorner(
                            ModifiersBuilders.Corner.Builder()
                                .setRadius(
                                    DimensionBuilders.dp(20f)
                                ).build()
                        ).build()
                ).build()
        ).addContent(
            Text.Builder(
                context,
                text
            )
                .setColor(onSurfaceProp)
                .setTypography(Typography.TYPOGRAPHY_CAPTION3)
                .build()
        ).build()
}

@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
private fun TripListTilePreview() {
    val context = LocalContext.current
    LayoutRootPreview(
        tripListLayout(
            context,
            context.deviceParams(),
            getTripPlannerResponseExample(),
            TripUiState.Success(listOf()).fetchTime
        )
    )
}


@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
private fun EmptyListTilePreview() {
    val context = LocalContext.current
    LayoutRootPreview(
        emptyTripList(
            context,
            context.deviceParams()
        )
    )
}
