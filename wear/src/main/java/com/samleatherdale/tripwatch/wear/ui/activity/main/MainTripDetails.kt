package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Text
import com.samleatherdale.tripwatch.common.icons.*
import com.samleatherdale.tripwatch.common.model.SavedTripPlannerJourney
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.common.util.parseApiDateTime
import com.samleatherdale.tripwatch.wear.ui.components.CenterRow
import com.samleatherdale.tripwatch.wear.ui.util.getRelativeTimeInfo
import java.time.ZonedDateTime

data class TripUiElements(
    val tripListIcon: ImageVector,
    val tripDurationStart: ZonedDateTime? = null,
    val journey: TripPlannerJourney? = null
)

@Composable
fun mainTripDetails(
    model: TripViewModelInterface,
    journeys: List<TripPlannerJourney>
): TripUiElements? {
    var journey = journeys.firstOrNull()
    var tripListIcon = ListGo

    // First, check which trip we're taking
    val savedTrip = model.savedTrip
    if (savedTrip != null) {
        val selectedTrip = findTrackedTrip(savedTrip, journeys)
        if (selectedTrip != null || model.isNavigation) {
            journey = model.tripTrackState ?: savedTrip.journey
        }
        tripListIcon = if (selectedTrip == null) ListCross else ListCheck
    }

    if (journey == null) {
        CenterRow {
            Text(text = "No trips found 🤷")
        }
        return null
    }

    // Default to trip overview mode
    val currentLeg = journey.legs.first()
    val lastLeg = journey.legs.last()
    var onFinalLeg = false

    val fromInfo = LegInfo(
        name = journey.getFromName(),
        transport = currentLeg.transportation,
        icon = LineStart
    )
    val toInfo = LegInfo(
        name = journey.getToName(),
        transport = if (journey.legs.size > 1) lastLeg.transportation else null,
        icon = LineEnd
    )
    var timeEst = journey.getDepartureEst()
    var timePlan = journey.getDeparturePlanned()

    var tripDurationStart = journey.getDepartureEst()

    // If navigation is on, use turn by turn navigation mode
    if (model.isNavigation) {
        val currentLegInfo =
            journey.getLiveLegInfo(model.testOverrideNavTime ?: ZonedDateTime.now())
        val nextLeg = currentLegInfo.next
        val futureLeg = currentLegInfo.future

        val now = ZonedDateTime.now()
        if (now.isAfter(tripDurationStart)) {
            tripDurationStart = ZonedDateTime.now()
        }
        fromInfo.name = nextLeg.origin.resolveName()
        fromInfo.transport = nextLeg.transportation
        toInfo.name = nextLeg.destination.resolveName()
        toInfo.transport = futureLeg?.transportation
        timeEst = parseApiDateTime(nextLeg.origin.departureTimeEstimated)
        timePlan = parseApiDateTime(nextLeg.origin.departureTimePlanned)

        if (!currentLegInfo.isFirst) {
            fromInfo.icon = Change
        }
        if (!currentLegInfo.isLast) {
            toInfo.icon = Change
        }
        if (currentLegInfo.onFinalLeg) {
            onFinalLeg = true
            timeEst = parseApiDateTime(nextLeg.destination.arrivalTimeEstimated)
            timePlan = parseApiDateTime(nextLeg.destination.arrivalTimePlanned)
        }
    }

    StopInfo(info = fromInfo, isNavigation = model.isNavigation)
    NextEventTime(
        isError = model.hasError() || journey.hasRealtime == false,
        isArrival = onFinalLeg,
        departureEst = timeEst,
        departurePlanned = timePlan
    )
    StopInfo(info = toInfo, isNavigation = model.isNavigation)
    return TripUiElements(
        tripListIcon = tripListIcon,
        tripDurationStart = tripDurationStart,
        journey = journey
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
    isArrival: Boolean = false
) {
    val info = getRelativeTimeInfo(departureEst, departurePlanned)
    val text = if (isArrival) {
        val arrivalText = if (info.isUpcoming) "arriving" else "arrived"
        "$arrivalText ${info.relTime}"
    } else {
        "${info.relTime} / ${info.absTime}"
    }
    Text(
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
        color = if (isError || (isArrival && !info.isUpcoming)) Color.Unspecified else info.color.fg,
        text = text,
        fontSize = if (LocalConfiguration.current.screenHeightDp >= 200) 18.sp else 16.sp
    )
}