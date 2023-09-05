package com.samleatherdale.tripwatch.wear.ui.tile

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.wear.protolayout.ColorBuilders.ColorProp
import androidx.wear.protolayout.DeviceParametersBuilders.DeviceParameters
import androidx.wear.protolayout.DimensionBuilders
import androidx.wear.protolayout.LayoutElementBuilders.*
import androidx.wear.protolayout.ModifiersBuilders
import androidx.wear.protolayout.material.Text
import androidx.wear.protolayout.material.Typography
import androidx.wear.protolayout.material.layouts.PrimaryLayout
import com.google.android.horologist.compose.tools.LayoutRootPreview
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.common.model.TripPlannerTransportation
import com.samleatherdale.tripwatch.common.model.getTripPlannerResponseExample
import com.samleatherdale.tripwatch.common.model.walkTransportation
import com.samleatherdale.tripwatch.common.theme.maybeGetLineColor
import com.samleatherdale.tripwatch.common.util.formatStationName
import com.samleatherdale.tripwatch.common.util.formatUserTime
import com.samleatherdale.tripwatch.common.util.getPlatformName
import com.samleatherdale.tripwatch.wear.ui.activity.main.TripUiState
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview
import java.time.ZonedDateTime
import java.time.temporal.Temporal

fun currentTripLayout(
    context: Context,
    deviceParameters: DeviceParameters,
    trip: TripPlannerJourney,
    updateTime: Temporal?
): PrimaryLayout {
    val column = Column.Builder()
        .setWidth(DimensionBuilders.ExpandedDimensionProp.Builder().build())
    if (updateTime != null) {
        column.addContent(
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
    }

    column.addContent(
        stopRow(context, trip.getFromName(), trip.legs.first().transportation)
    )
    column.addContent(
        timeRow(context, trip.legs.first().getDepartureEst())
    )
    column.addContent(
        stopRow(context, trip.getToName(), trip.legs.last().transportation)
    )
    return PrimaryLayout.Builder(deviceParameters)
        .setContent(
            column.build()
        ).build()
}

private fun stopRow(
    context: Context,
    name: String,
    transportation: TripPlannerTransportation
): LayoutElement {
    val stationName = formatStationName(name, true)
    val row = Row.Builder()
    val mode = transportation.getTransportMode()
    if (mode?.icon != null) {
        row.addContent(
            modeIcon(mode)
        )
    } else {
        row.addContent(
            tileTransportIcon(
                context,
                maybeGetLineColor(transportation)?.let {
                    ColorProp.Builder(it.toArgb()).build()
                } ?: surfaceProp,
                transportation.getTransportText(false)
            )
        )
    }
    row.addContent(
        Spacer.Builder()
            .setWidth(DimensionBuilders.dp(4f))
            .build()
    )
    val platform = getPlatformName(name)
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
    row.addContent(
        Box.Builder()
            .addContent(
                Text.Builder(
                    context,
                    stationName
                )
                    .setTypography(Typography.TYPOGRAPHY_BODY1)
                    .setColor(onSurfaceProp)
                    .build()
            ).build()
    )
    return row.build()
}

private fun timeRow(
    context: Context,
    time: ZonedDateTime
): LayoutElement {
    val extra = " / ${formatUserTime(context, time, true)}"
    return Text.Builder(
        context,
        getDynamicDepartString(context, time, extra),
        getDynamicDepartConstraint(extra)
            .setAlignment(TEXT_ALIGN_CENTER)
            .build()
    )
        .setColor(onSurfaceProp)
        .setTypography(Typography.TYPOGRAPHY_TITLE2)
        .build()
}

@WearPreview
@Composable
private fun CurrentTripTilePreview() {
    val context = LocalContext.current
    LayoutRootPreview(
        tileResourcesFn = getResources,
        root = currentTripLayout(
            context,
            context.deviceParams(),
            getTripPlannerResponseExample().mapIndexed { index, trip ->
                if (index == 1) {
                    trip.copy(
                        legs = trip.legs.mapIndexed { legIdx, leg ->
                            if (legIdx == 1) {
                                leg.copy(
                                    transportation = walkTransportation,
                                    destination = leg.destination.copy(
                                        name = "Really long stop name that should be truncated",
                                        disassembledName = "Really long stop name that should be truncated"
                                    )
                                )
                            } else {
                                leg
                            }
                        }
                    )
                } else {
                    trip
                }
            }[1],
            TripUiState.Success(listOf()).fetchTime
        )
    )
}


