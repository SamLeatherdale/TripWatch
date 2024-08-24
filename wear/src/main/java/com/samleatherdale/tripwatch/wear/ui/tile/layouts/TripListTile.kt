package com.samleatherdale.tripwatch.wear.ui.tile.layouts

import android.content.Context
import androidx.compose.ui.graphics.toArgb
import androidx.wear.protolayout.ColorBuilders.ColorProp
import androidx.wear.protolayout.DeviceParametersBuilders.DeviceParameters
import androidx.wear.protolayout.DimensionBuilders
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.LayoutElementBuilders.Column
import androidx.wear.protolayout.LayoutElementBuilders.LayoutElement
import androidx.wear.protolayout.LayoutElementBuilders.Row
import androidx.wear.protolayout.LayoutElementBuilders.Spacer
import androidx.wear.protolayout.ModifiersBuilders
import androidx.wear.protolayout.material.Chip
import androidx.wear.protolayout.material.ChipColors
import androidx.wear.protolayout.material.Text
import androidx.wear.protolayout.material.Typography
import androidx.wear.protolayout.material.layouts.EdgeContentLayout
import androidx.wear.tiles.tooling.preview.TilePreviewData
import androidx.wear.tiles.tooling.preview.TilePreviewHelper
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.common.model.getTripPlannerResponseExample
import com.samleatherdale.tripwatch.common.model.walkTransportation
import com.samleatherdale.tripwatch.common.theme.maybeGetLineColor
import com.samleatherdale.tripwatch.common.util.getHoursMinutesDiff
import com.samleatherdale.tripwatch.common.util.getPlatformName
import com.samleatherdale.tripwatch.wear.ui.activity.main.MainActivityRoute
import com.samleatherdale.tripwatch.wear.ui.tile.*
import com.samleatherdale.tripwatch.wear.ui.tile.components.*

fun tripListLayout(
    context: Context,
    deviceParameters: DeviceParameters,
    trips: List<TripPlannerJourney>,
    selectedTrip: TripPlannerJourney?
): LayoutElement {
    val column =
        Column.Builder()
            .setWidth(DimensionBuilders.ExpandedDimensionProp.Builder().build())
            .setModifiers(
                ModifiersBuilders.Modifiers.Builder()
                    .setPadding(
                        ModifiersBuilders.Padding.Builder()
                            .setStart(DimensionBuilders.dp(16f))
                            .setEnd(DimensionBuilders.dp(16f))
                            .build()
                    ).build()
            )
    trips.forEachIndexed { index, it ->
        val isSelected = it.getId() == selectedTrip?.getId()
        column.addContent(
            tileChip(context, deviceParameters, it, isSelected)
        )
        if (index < trips.lastIndex) {
            column.addContent(
                Spacer.Builder()
                    .setHeight(DimensionBuilders.dp(2f))
                    .build()
            )
        }
    }
    return EdgeContentLayout.Builder(deviceParameters)
        .setResponsiveContentInsetEnabled(true)
        .setEdgeContent(
            column.build()
        ).build()
}

private fun tileChip(
    context: Context,
    deviceParameters: DeviceParameters,
    trip: TripPlannerJourney,
    isSelected: Boolean
): LayoutElement {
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
                            .setItalic(isSelected)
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
                            .setItalic(isSelected)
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
                    .setItalic(isSelected)
                    .build()
            ).build()
    }

    return Chip.Builder(
        context,
        getLaunchActivityClickable(context, MainActivityRoute.TripDetails(trip.getId())),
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

@WearTilePreviewAll
private fun tripListTilePreview(context: Context) = TilePreviewData(
    onTileResourceRequest = onTilePreviewResourceRequest,
    onTileRequest = { request ->
        val trips = getTripPlannerResponseExample().mapIndexed { index, trip ->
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
        }
        val selectedTrip = trips.first()
        TilePreviewHelper.singleTimelineEntryTileBuilder(
            tripListLayout(
                context = context,
                deviceParameters = request.deviceConfiguration,
                trips = trips,
                selectedTrip = selectedTrip
            )
        ).build()
    }
)

