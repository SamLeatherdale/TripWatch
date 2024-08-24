package com.samleatherdale.tripwatch.wear.ui.tile.layouts

import android.content.Context
import androidx.compose.ui.graphics.toArgb
import androidx.wear.protolayout.ColorBuilders.ColorProp
import androidx.wear.protolayout.DeviceParametersBuilders.DeviceParameters
import androidx.wear.protolayout.DimensionBuilders
import androidx.wear.protolayout.LayoutElementBuilders.*
import androidx.wear.protolayout.ModifiersBuilders
import androidx.wear.protolayout.material.Button
import androidx.wear.protolayout.material.ButtonColors
import androidx.wear.protolayout.material.Text
import androidx.wear.protolayout.material.Typography
import androidx.wear.protolayout.material.layouts.EdgeContentLayout
import androidx.wear.tiles.tooling.preview.TilePreviewData
import androidx.wear.tiles.tooling.preview.TilePreviewHelper
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.common.model.TripPlannerTransportation
import com.samleatherdale.tripwatch.common.model.getTripPlannerResponseExample
import com.samleatherdale.tripwatch.common.model.walkTransportation
import com.samleatherdale.tripwatch.common.theme.maybeGetLineColor
import com.samleatherdale.tripwatch.common.util.firstToLower
import com.samleatherdale.tripwatch.common.util.formatStationName
import com.samleatherdale.tripwatch.common.util.formatUserTime
import com.samleatherdale.tripwatch.common.util.getPlatformName
import com.samleatherdale.tripwatch.wear.ui.activity.main.JourneyDetails
import com.samleatherdale.tripwatch.wear.ui.activity.main.MainActivityRoute
import com.samleatherdale.tripwatch.wear.ui.activity.main.getNavigationJourneyDetails
import com.samleatherdale.tripwatch.wear.ui.activity.settings.SettingsActivity
import com.samleatherdale.tripwatch.wear.ui.tile.*
import com.samleatherdale.tripwatch.wear.ui.tile.components.*
import java.time.ZonedDateTime

fun currentTripLayout(
    context: Context,
    deviceParameters: DeviceParameters,
    trip: TripPlannerJourney,
    journeyDetails: JourneyDetails,
    isSelected: Boolean,
    isNavigating: Boolean
): LayoutElement {
    val column = Column.Builder()
        .setModifiers(
            ModifiersBuilders.Modifiers.Builder()
                .setPadding(
                    ModifiersBuilders.Padding.Builder()
                        .setStart(DimensionBuilders.dp(8f))
                        .setEnd(DimensionBuilders.dp(8f))
                        .build()
                )
                .setClickable(
                    getLaunchActivityClickable(context)
                )
                .build()
        )
        .setWidth(DimensionBuilders.ExpandedDimensionProp.Builder().build())
    column.addContent(
        Spacer.Builder()
            .setHeight(DimensionBuilders.dp(8f))
            .build()
    )
    column.addContent(
        infoRow(context, trip, isNavigating)
    )
    column.addContent(
        Spacer.Builder()
            .setHeight(DimensionBuilders.dp(4f))
            .build()
    )
    column.addContent(
        stopRow(context, journeyDetails.fromInfo.name, journeyDetails.fromInfo.transport)
    )
    column.addContent(
        timeRow(context, journeyDetails.timeEst, journeyDetails.verb.firstToLower())
    )
    column.addContent(
        stopRow(context, journeyDetails.toInfo.name, journeyDetails.toInfo.transport)
    )
    column.addContent(
        Spacer.Builder()
            .setHeight(DimensionBuilders.dp(8f))
            .build()
    )
    column.addContent(
        buttonRow(context, deviceParameters, trip.getId(), isSelected)
    )
    return EdgeContentLayout.Builder(deviceParameters)
        .setResponsiveContentInsetEnabled(true)
        .setEdgeContent(
            column.build()
        ).build()
}

private fun stopRow(
    context: Context,
    name: String,
    transportation: TripPlannerTransportation?
): LayoutElement {
    val stationName = formatStationName(name, true)
    val row = Row.Builder()
    val mode = transportation?.getTransportMode()
    if (mode?.icon != null) {
        row.addContent(
            modeIcon(mode)
        )
    } else if (transportation != null) {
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
    time: ZonedDateTime,
    verb: String
): LayoutElement {
    val startExtra = "$verb "
//    val endExtra = " / ${formatUserTime(context, time, true)}"
    val endExtra = ""
    return Text.Builder(
        context,
        getDynamicDepartString(
            context = context,
            dateTime = time,
            startExtra = startExtra,
            endExtra = endExtra
        ),
        getDynamicDepartConstraint(startExtra = startExtra, endExtra = endExtra)
            .setAlignment(TEXT_ALIGN_CENTER)
            .build()
    )
        .setColor(onSurfaceProp)
        .setTypography(Typography.TYPOGRAPHY_TITLE3)
        .build()
}

private fun buttonRow(
    context: Context,
    deviceParameters: DeviceParameters,
    tripId: String,
    isSelected: Boolean
): LayoutElement {
    val buttonSize = DimensionBuilders.dp(32f)
    val iconSize = DimensionBuilders.dp(20f)
    val buttonColors = ButtonColors.primaryButtonColors(buttonColors)
    val selectedButtonColors = ButtonColors.primaryButtonColors(selectedButtonColors)
    val buttonCount = 3
    val spacerWidth =
        (deviceParameters.screenWidthDp - (buttonSize.value * buttonCount)) / buttonCount / 2
    val spacer = Spacer.Builder()
        .setWidth(DimensionBuilders.dp(spacerWidth))
        .build()
    return Row.Builder()
        .addContent(
            Button.Builder(
                context,
                getLaunchActivityClickable(context, MainActivityRoute.TripList)
            )
                .setSize(buttonSize)
                .setButtonColors(buttonColors)
                .setIconContent(RESOURCE_LIST, iconSize)
                .build()
        )
        .addContent(spacer)
        .addContent(
            Button.Builder(
                context,
                getLaunchActivityClickable(
                    context,
                    MainActivityRoute.TripDetails(tripId)
                )
            )
                .setSize(buttonSize)
                .setButtonColors(buttonColors.takeUnless { isSelected } ?: selectedButtonColors)
                .setIconContent(RESOURCE_ROUTE, iconSize)
                .build()
        )
        .addContent(spacer).addContent(
            Button.Builder(
                context,
                getLaunchActivityClickable(context, activity = SettingsActivity::class.java)
            )
                .setSize(buttonSize)
                .setButtonColors(buttonColors)
                .setIconContent(RESOURCE_SETTINGS, iconSize)
                .build()
        ).build()

}

private fun infoRow(
    context: Context,
    trip: TripPlannerJourney,
    isNavigating: Boolean
): LayoutElement {
    val iconSize = DimensionBuilders.dp(20f)
    return Row.Builder()
        .addContent(
            Image.Builder()
                .setWidth(iconSize)
                .setHeight(iconSize)
                .setResourceId(RESOURCE_DEPART)
                .build()
        )
        .addContent(
            Text.Builder(
                context,
                getDynamicDurationString(
                    context,
                    trip.getArrivalEst(),
                    trip.getDepartureEst().takeUnless { isNavigating }),
                getDynamicDurationConstraint()
                    .setAlignment(TEXT_ALIGN_START)
                    .build()
            )
                .setTypography(Typography.TYPOGRAPHY_CAPTION3)
                .setColor(onSurfaceProp)
                .build()
        )
        .addContent(
            Spacer.Builder()
                .setWidth(DimensionBuilders.dp(8f))
                .build()
        )
        .addContent(
            Image.Builder()
                .setWidth(iconSize)
                .setHeight(iconSize)
                .setResourceId(RESOURCE_ARRIVE)
                .build()
        )
        .addContent(
            Text.Builder(
                context,
                formatUserTime(context, trip.getArrivalEst(), true)
            )
                .setTypography(Typography.TYPOGRAPHY_CAPTION3)
                .setColor(onSurfaceProp)
                .build()
        )
        .build()
}

val trip = getTripPlannerResponseExample().mapIndexed { index, trip ->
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
}[1]
val journeyDetails = trip.getAllLegInfo(trip.getLegsWithChangeovers()).map {
    getNavigationJourneyDetails(it)
}

@WearTilePreviewAll
private fun currentTripTilePreview(context: Context) = TilePreviewData(
    onTileResourceRequest = onTilePreviewResourceRequest,
    onTileRequest = { request ->
        TilePreviewHelper.singleTimelineEntryTileBuilder(
            currentTripLayout(
                context = context,
                deviceParameters = request.deviceConfiguration,
                trip = trip,
                journeyDetails = journeyDetails[0],
                isSelected = true,
                isNavigating = true
            )
        ).build()
    })


