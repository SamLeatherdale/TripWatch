package com.samleatherdale.tripwatch.wear.ui.tile.layouts

import android.content.Context
import androidx.compose.ui.graphics.toArgb
import androidx.wear.protolayout.ColorBuilders.ColorProp
import androidx.wear.protolayout.DimensionBuilders
import androidx.wear.protolayout.LayoutElementBuilders.*
import androidx.wear.protolayout.ModifiersBuilders
import androidx.wear.protolayout.layout.androidImageResource
import androidx.wear.protolayout.layout.imageResource
import androidx.wear.protolayout.material.Text
import androidx.wear.protolayout.material.Typography
import androidx.wear.protolayout.material.layouts.EdgeContentLayout
import androidx.wear.protolayout.material3.MaterialScope
import androidx.wear.protolayout.material3.icon
import androidx.wear.protolayout.material3.iconButton
import com.samleatherdale.tripwatch.common.R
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

fun MaterialScope.currentTripLayout(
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
        infoRow(trip, isNavigating)
    )
    column.addContent(
        Spacer.Builder()
            .setHeight(DimensionBuilders.dp(4f))
            .build()
    )
    column.addContent(
        stopRow(journeyDetails.fromInfo.name, journeyDetails.fromInfo.transport)
    )
    column.addContent(
        timeRow(context, journeyDetails.timeEst, journeyDetails.verb.firstToLower())
    )
    column.addContent(
        stopRow(journeyDetails.toInfo.name, journeyDetails.toInfo.transport)
    )
    column.addContent(
        Spacer.Builder()
            .setHeight(DimensionBuilders.dp(8f))
            .build()
    )
    column.addContent(
        buttonRow(trip.getId(), isSelected)
    )
    return EdgeContentLayout.Builder(deviceConfiguration)
        .setResponsiveContentInsetEnabled(true)
        .setEdgeContent(
            column.build()
        ).build()
}

private fun MaterialScope.stopRow(
    name: String,
    transportation: TripPlannerTransportation?
): LayoutElement {
    val stationName = formatStationName(name, true)
    val row = Row.Builder()
    val mode = transportation?.getTransportMode()
    if (mode?.icon != null) {
        row.addContent(
            modeIcon(protoLayoutScope, mode)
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
    return Text.Builder(
        context,
        getDynamicDepartString(
            context = context,
            dateTime = time,
            startExtra = startExtra,
        ),
        getDynamicDepartConstraint(startExtra = startExtra)
            .setAlignment(TEXT_ALIGN_CENTER)
            .build()
    )
        .setColor(onSurfaceProp)
        .setTypography(Typography.TYPOGRAPHY_TITLE3)
        .build()
}

private fun MaterialScope.buttonRow(
    tripId: String,
    isSelected: Boolean
): LayoutElement {
    val buttonSize = DimensionBuilders.dp(32f)
    val iconSize = DimensionBuilders.dp(20f)
    val buttonCount = 3
    val spacerWidth =
        (deviceConfiguration.screenWidthDp - (buttonSize.value * buttonCount)) / buttonCount / 2
    val spacer = Spacer.Builder()
        .setWidth(DimensionBuilders.dp(spacerWidth))
        .build()
    return Row.Builder()
        .addContent(
            iconButton(
                onClick = getLaunchActivityClickable(context, MainActivityRoute.TripList),
                width = buttonSize,
                height = buttonSize,
                colors = m3ButtonColors,
                iconContent = {
                    icon(
                        resource = imageResource(androidImageResource(R.drawable.list)),
                        width = iconSize,
                        height = iconSize,
                    )
                }
            )
        )
        .addContent(spacer)
        .addContent(
            iconButton(
                onClick = getLaunchActivityClickable(
                    context,
                    MainActivityRoute.TripDetails(tripId)
                ),
                width = buttonSize,
                height = buttonSize,
                colors = m3ButtonColors.takeUnless { isSelected } ?: m3SelectedButtonColors,
                iconContent = {
                    icon(
                        resource = imageResource(androidImageResource(R.drawable.route)),
                        width = iconSize,
                        height = iconSize,
                    )
                }
            )
        )
        .addContent(spacer)
        .addContent(
            iconButton(
                onClick = getLaunchActivityClickable(context, activity = SettingsActivity::class.java),
                width = buttonSize,
                height = buttonSize,
                colors = m3ButtonColors,
                iconContent = {
                    icon(
                        resource = imageResource(androidImageResource(R.drawable.settings)),
                        width = iconSize,
                        height = iconSize,
                    )
                }
            )
        ).build()
}

private fun MaterialScope.infoRow(
    trip: TripPlannerJourney,
    isNavigating: Boolean
): LayoutElement {
    val iconSize = DimensionBuilders.dp(20f)
    return Row.Builder()
        .addContent(
            Image.Builder(protoLayoutScope)
                .setWidth(iconSize)
                .setHeight(iconSize)
                .setImageResource(imageResource(androidImageResource(R.drawable.departure)))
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
            Image.Builder(protoLayoutScope)
                .setWidth(iconSize)
                .setHeight(iconSize)
                .setImageResource(imageResource(androidImageResource(R.drawable.arrive_location)))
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
private fun currentTripTilePreview(context: Context) = TilePreviewDataCompat.singleEntry(context) {
    currentTripLayout(
        trip = trip,
        journeyDetails = journeyDetails[0],
        isSelected = true,
        isNavigating = true
    )
}
