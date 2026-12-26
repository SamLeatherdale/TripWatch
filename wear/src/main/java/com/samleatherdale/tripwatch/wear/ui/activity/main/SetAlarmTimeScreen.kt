package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.common.model.*
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.ui.components.MultiColumnPicker
import com.samleatherdale.tripwatch.wear.ui.components.PickerColumn
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

val allOptions = ((0..20).toList() + (25..60 step 5).toList())

enum class AlarmType {
    DEPART,
    ARRIVE
}

@Composable
fun SetAlarmTimeScreen(
    alarm: AlarmSettings,
    trip: TripPlannerJourney,
    leg: TripPlannerLeg?,
    onChange: (alarm: AlarmSettings) -> Unit,
) {
    TrackedScreen(name = "SetAlarmTimeScreen")
    val now = remember {
        ZonedDateTime.now()
    }
    val segment = leg ?: trip
    val isDepartAllowed = now.isBefore(segment.getDepartureEst())
    val isArriveAllowed = !trip.isDepartureOnly
    val offsetTypes = if (!isArriveAllowed) listOf(AlarmType.DEPART)
    else if (!isDepartAllowed) listOf(AlarmType.ARRIVE)
    else listOf(AlarmType.DEPART, AlarmType.ARRIVE)
    val selectedType = if (alarm.isDeparture && isDepartAllowed) {
        offsetTypes.indexOf(AlarmType.DEPART)
    } else offsetTypes.lastIndex

    val tripTimes = offsetTypes.map {
        if (it == AlarmType.DEPART) segment.getDepartureEst() else segment.getArrivalEst()
    }
    val validMins = tripTimes.map { compare ->
        // Get mins between now and event time
        val maxMinutes = now.until(compare, ChronoUnit.MINUTES)

        var minutes = allOptions.filter {
            it <= maxMinutes
        }
        if (minutes.isEmpty()) {
            // This shouldn't happen, but prevent empty list causing crash
            minutes = listOf(0)
        }
        minutes
    }

    val availableMins = validMins[selectedType]
    val currentMinsIndex = availableMins.indexOf(alarm.offsetMinutes).takeIf { it >= 0 }
    // Default to the last item in the list
        ?: (availableMins.size - 1)

    val departLabel = stringResource(R.string.alarm_type_depart)
    val arriveLabel = stringResource(R.string.alarm_type_arrive)

    MultiColumnPicker(
        title = stringResource(R.string.alarm_mins_before),
        columns = listOf(
            PickerColumn(
                description = stringResource(R.string.alarm_picker_type),
                modifier = Modifier.width(100.dp),
                selectedItem = selectedType,
                count = { offsetTypes.size }) {
                when (offsetTypes.getOrElse(it) { offsetTypes.last() }) {
                    AlarmType.DEPART -> departLabel
                    AlarmType.ARRIVE -> arriveLabel
                }
            },
            PickerColumn(
                description = stringResource(R.string.alarm_picker_minutes),
                modifier = Modifier.width(40.dp),
                selectedItem = currentMinsIndex,
                count = {
                    val typeIndex = it[0]
                    val minutes = validMins[typeIndex]
                    minutes.size
                }) {
                "%02d".format(allOptions[it])
            }
        ),
        onSelect = {
            val typeIndex = it[0]
            val minsIndex = it[1]
            val isDeparture = offsetTypes[typeIndex] == AlarmType.DEPART
            val offsetMinutes = allOptions[minsIndex]
            onChange(alarm.create(offsetMinutes, isDeparture, trip, leg))
        }
    )
}

@WearPreview
@Composable
private fun SetAlarmTimePreview() {
    AppTheme {
        SetAlarmTimeScreen(
            onChange = { },
            alarm = AlarmSettings(),
            trip = getParraTrip(),
            leg = getT1Leg()
        )
    }
}
