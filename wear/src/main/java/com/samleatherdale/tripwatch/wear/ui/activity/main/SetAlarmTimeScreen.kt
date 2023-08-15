package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.common.model.AlarmSettings
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.common.model.getParraTrip
import com.samleatherdale.tripwatch.wear.ui.components.MultiColumnPicker
import com.samleatherdale.tripwatch.wear.ui.components.PickerColumn
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

val allOptions = ((0..15).toList() + (20..60 step 5).toList())

@Composable
fun SetAlarmTimeScreen(
    alarm: AlarmSettings,
    trip: TripPlannerJourney,
    onChange: (alarm: AlarmSettings) -> Unit,
) {
    TrackedScreen(name = "SetAlarmTimeScreen")
    val now = remember {
        ZonedDateTime.now()
    }
    val isDepartAllowed = now.isBefore(trip.getDepartureEst())
    val offsetTypes = if (isDepartAllowed) listOf("depart", "arrive") else listOf("arrive")
    val selectedType = if (alarm.isDeparture && isDepartAllowed) 0 else offsetTypes.lastIndex

    val tripTimes = if (isDepartAllowed) listOf(
        trip.getDepartureEst(),
        trip.getArrivalEst()
    ) else listOf(trip.getArrivalEst())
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
    val minsIndex = availableMins.indexOf(alarm.offsetMinutes).takeIf { it >= 0 }
    // Default to the last item in the list
        ?: (availableMins.size - 1)

    MultiColumnPicker(
        title = "Mins before",
        columns = listOf(
            PickerColumn(
                description = "Type",
                modifier = Modifier.width(100.dp),
                selectedItem = selectedType,
                count = { offsetTypes.size }) {
                offsetTypes.getOrElse(it) { offsetTypes.last() }
            },
            PickerColumn(
                description = "Minutes",
                modifier = Modifier.width(40.dp),
                selectedItem = minsIndex,
                count = {
                    val typeIndex = it[0]
                    val minutes = validMins[typeIndex]
                    minutes.size
                }) {
                "%02d".format(allOptions[it])
            }
        ),
        onSelect = { indexes ->
            val isDeparture = offsetTypes[indexes[0]] == "depart"
            val offsetMinutes = allOptions[indexes[1]]
            onChange(alarm.create(offsetMinutes, isDeparture, trip))
        }
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun SetAlarmTimePreview() {
    AppTheme {
        SetAlarmTimeScreen(
            onChange = { },
            alarm = AlarmSettings(),
            trip = getParraTrip()
        )
    }
}