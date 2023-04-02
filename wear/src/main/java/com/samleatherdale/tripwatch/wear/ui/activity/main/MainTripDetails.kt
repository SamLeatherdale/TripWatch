package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.samleatherdale.tripwatch.common.model.SavedTripPlannerJourney
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.common.util.formatStationName
import com.samleatherdale.tripwatch.common.util.getPlatformName
import com.samleatherdale.tripwatch.wear.ui.components.TransportIcon
import com.samleatherdale.tripwatch.wear.ui.util.getDepartureTimeInfo
import java.time.ZonedDateTime

@Composable
fun MainTripDetails(
    model: TripViewModelInterface,
    journey: TripPlannerJourney,
    journeyDetails: JourneyDetails
) {
    StopInfo(
        info = journeyDetails.fromInfo,
        isNavigation = model.hasSelectedTrip(),
        isAmbient = model.isAmbient()
    )
    NextEventTime(
        isError = model.hasError() || journey.hasRealtime != true || !model.isFresh(5000),
        isAmbient = model.isAmbient(),
        isArrival = journeyDetails.onFinalLeg,
        departureEst = journeyDetails.timeEst,
        departurePlanned = journeyDetails.timePlan
    )
    StopInfo(
        info = journeyDetails.toInfo,
        isNavigation = model.hasSelectedTrip(),
        isAmbient = model.isAmbient()
    )
}

fun findTrackedTrip(
    savedTrip: SavedTripPlannerJourney,
    journeys: List<TripPlannerJourney>
) = journeys.find {
    it.getId() == savedTrip.journey.getId()
}

@Composable
private fun NextEventTime(
    departureEst: ZonedDateTime,
    departurePlanned: ZonedDateTime,
    isError: Boolean,
    isAmbient: Boolean,
    isArrival: Boolean,
) {
    val info = getDepartureTimeInfo(departureEst, departurePlanned)
    val text = if (isArrival) {
        val arrivalText = if (info.isUpcoming) "arriving" else "arrived"
        "$arrivalText ${info.relTime}"
    } else {
        "${info.relTime} / ${info.absTime}"
    }
    Text(
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
        color = if (isError || isAmbient || (isArrival && !info.isUpcoming)) Color.Unspecified else info.color.fg,
        text = text,
        fontSize = if (LocalConfiguration.current.screenHeightDp >= 200) 18.sp else 16.sp
    )
}

@Composable
fun StopInfo(info: LegInfo, isNavigation: Boolean, isAmbient: Boolean) {
    val platform = getPlatformName(info.name)
    val name = formatStationName(info.name, platform.isNotEmpty())
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
    ) {
        val maximumWidth = maxWidth
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isNavigation) {
                Icon(
                    imageVector = info.icon,
                    contentDescription = info.icon.name,
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .size(18.dp),
                    tint = Color.Gray
                )
            }
            StopName(
                name = name,
                modifier = Modifier.widthIn(max = maximumWidth - 80.dp)
            )
            if (platform.isNotEmpty()) {
                Box(modifier = Modifier.padding(start = 4.dp)) {
                    TransportIcon(
                        color = MaterialTheme.colors.background,
                        text = platform,
                        shape = RectangleShape,
                    )
                }
            }
            val transport = info.transport
            if (transport != null && transport.getLineName().isNotEmpty()) {
                Box(modifier = Modifier.padding(start = 4.dp)) {
                    TransportIcon(transport = transport, isAmbient = isAmbient)
                }
            }
        }
    }
}

@Composable
fun StopName(name: String, modifier: Modifier = Modifier) {
    Text(
        modifier = modifier,
        text = name,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}