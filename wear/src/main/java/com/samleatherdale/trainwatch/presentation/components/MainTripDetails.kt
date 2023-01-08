package com.samleatherdale.trainwatch.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.wear.compose.material.Text
import com.samleatherdale.trainwatch.materialicons.*
import com.samleatherdale.trainwatch.model.SavedTripPlannerJourney
import com.samleatherdale.trainwatch.model.TripPlannerJourney
import com.samleatherdale.trainwatch.presentation.LegInfo
import com.samleatherdale.trainwatch.presentation.NextEventTime
import com.samleatherdale.trainwatch.presentation.StopInfo
import com.samleatherdale.trainwatch.presentation.parseApiDateTime
import com.samleatherdale.trainwatch.presentation.viewmodel.TripUiState
import com.samleatherdale.trainwatch.presentation.viewmodel.TripViewModelInterface
import java.time.ZonedDateTime

data class TripUiElements(
    val tripListIcon: ImageVector,
    val tripDurationStart: ZonedDateTime? = null,
    val journey: TripPlannerJourney? = null
)

@Composable
fun mainTripDetails(
    model: TripViewModelInterface,
    uiState: TripUiState.Success
): TripUiElements? {
    if (uiState.journeys.isEmpty()) {
        CenterRow {
            Text(text = "No trips found 🤷")
        }
        return null
    }
    var journey = uiState.journeys.first()
    var tripListIcon = ListGo

    // First, check which trip we're taking
    val savedTrip = model.savedTrip
    if (savedTrip != null) {
        val selectedTrip = findTrackedTrip(savedTrip, uiState.journeys)
        if (selectedTrip == null) {
            tripListIcon = ListCross
            if (model.isNavigation) {
                // We can't find the navigating trip, this is bad
                MissingTrackedTrip()
                return TripUiElements(
                    tripListIcon = tripListIcon
                )
            }
        } else {
            tripListIcon = ListCheck
            journey = selectedTrip
        }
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
        isError = model.isError != null,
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

@Composable
fun MissingTrackedTrip() {
    Text(text = "Can't find watched trip 🤷")
    Text(text = "Refresh or select new trip")
}

fun findTrackedTrip(
    savedTrip: SavedTripPlannerJourney,
    journeys: List<TripPlannerJourney>
) = journeys.find {
    it.getId() == savedTrip.realtimeId
}