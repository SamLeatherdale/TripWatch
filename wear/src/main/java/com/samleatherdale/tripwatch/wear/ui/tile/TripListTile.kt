package com.samleatherdale.tripwatch.wear.ui.tile

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.wear.protolayout.ColorBuilders.ColorProp
import androidx.wear.protolayout.DeviceParametersBuilders.DeviceParameters
import androidx.wear.protolayout.DimensionBuilders
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.LayoutElementBuilders.Column
import androidx.wear.protolayout.LayoutElementBuilders.Row
import androidx.wear.protolayout.LayoutElementBuilders.Spacer
import androidx.wear.protolayout.ModifiersBuilders
import androidx.wear.protolayout.material.Chip
import androidx.wear.protolayout.material.ChipColors
import androidx.wear.protolayout.material.Text
import androidx.wear.protolayout.material.Typography
import androidx.wear.protolayout.material.layouts.PrimaryLayout
import com.google.android.horologist.compose.tools.LayoutRootPreview
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.common.model.getTripPlannerResponseExample
import com.samleatherdale.tripwatch.common.model.walkTransportation
import com.samleatherdale.tripwatch.common.theme.maybeGetLineColor
import com.samleatherdale.tripwatch.common.util.formatUserTime
import com.samleatherdale.tripwatch.common.util.getHoursMinutesDiff
import com.samleatherdale.tripwatch.common.util.getPlatformName
import com.samleatherdale.tripwatch.wear.ui.activity.main.MainActivityRoute
import com.samleatherdale.tripwatch.wear.ui.activity.main.TripUiState
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview
import java.time.temporal.Temporal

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
    fun firstRow(): Row {
        val row = Row.Builder()
            .setWidth(
                DimensionBuilders.ExpandedDimensionProp.Builder().build()
            ).addContent(
                Row.Builder()
                    .setWidth(
                        DimensionBuilders.ExpandedDimensionProp.Builder().build()
                    ).addContent(
                        Text.Builder(
                            context,
                            getDynamicDepartString(context, trip.getDepartureEst()),
                            getDynamicDepartConstraint()
                                .setAlignment(LayoutElementBuilders.TEXT_ALIGN_START)
                                .build()
                        )
                            .setColor(onSurfaceProp)
                            .setTypography(Typography.TYPOGRAPHY_CAPTION1)
                            .build()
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
            } else if (it.transportation.isWalk()) {
                row.addContent(
                    modeIcon(TransportMode.WALK)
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
        getLaunchActivityClickable(context, MainActivityRoute.TripDetails.buildRoute(trip.getId())),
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

@WearPreview
@Composable
private fun TripListTilePreview() {
    val context = LocalContext.current
    LayoutRootPreview(
        tileResourcesFn = getResources,
        root = tripListLayout(
            context,
            context.deviceParams(),
            getTripPlannerResponseExample().mapIndexed { index, trip ->
                if (index == 1) {
                    trip.copy(
                        legs = trip.legs.mapIndexed { legIdx, leg ->
                            if (legIdx == 1) {
                                leg.copy(
                                    transportation = walkTransportation
                                )
                            } else {
                                leg
                            }
                        }
                    )
                } else {
                    trip
                }
            },
            TripUiState.Success(listOf()).fetchTime
        )
    )
}


