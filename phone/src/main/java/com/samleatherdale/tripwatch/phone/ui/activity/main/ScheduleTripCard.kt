package com.samleatherdale.tripwatch.phone.ui.activity.main

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.common.model.ScheduledTripSettings
import com.samleatherdale.tripwatch.common.model.isScheduleActive
import com.samleatherdale.tripwatch.common.myiconpack.Schedule
import com.samleatherdale.tripwatch.common.util.formatUserTime
import com.samleatherdale.tripwatch.phone.ui.components.*
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme
import com.samleatherdale.tripwatch.phone.ui.theme.previewDevice
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun ScheduleTripCard(
    schedule: ScheduledTripSettings?,
    onChange: (ScheduledTripSettings?) -> Unit
) {
    val showDatePicker = remember { mutableStateOf(false) }
    val showTimePicker = remember { mutableStateOf(false) }
    val iconModifier = Modifier
        .size(24.dp)
        .padding(end = 4.dp)

    fun getSchedule() = schedule ?: ScheduledTripSettings()
    fun updateSchedule() = getSchedule().setModified()

    val isActive = schedule.isScheduleActive()

    Card {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Schedule trip", style = MaterialTheme.typography.titleLarge)

                ButtonRow {
                    if (!schedule.isDefaultOrCleared()) {
                        FilledIconButton(onClick = { onChange(null) }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset",
                            )
                        }
                    }
                    Switch(
                        checked = isActive,
                        onCheckedChange = {
                            onChange(
                                updateSchedule().copy(
                                    isActive = it
                                ).fixStale()
                            )
                        }
                    )
                }
            }
            HorizontalDivider(
                modifier = Modifier.padding(top = 8.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val radioButtonModifier = Modifier.width(128.dp)
                RadioButtonLabelled(
                    modifier = radioButtonModifier,
                    selected = getSchedule().isDeparture,
                    onSelected = {
                        onChange(updateSchedule().copy(isDeparture = true))
                    },
                    text = "Depart at",
                    enabled = isActive
                )
                RadioButtonLabelled(
                    modifier = radioButtonModifier,
                    selected = !getSchedule().isDeparture,
                    onSelected = {
                        onChange(updateSchedule().copy(isDeparture = false))
                    },
                    text = "Arrive by",
                    enabled = isActive
                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        showTimePicker.value = true
                    },
                    enabled = isActive
                ) {
                    Icon(
                        imageVector = Schedule,
                        contentDescription = "Set time",
                        modifier = iconModifier
                    )
                    Text(schedule?.time?.let {
                        formatUserTime(
                            LocalContext.current,
                            it,
                            true
                        )
                    } ?: "Set time")
                }
                if (showTimePicker.value) {
                    TimePickerModal(
                        initialTime = schedule?.time,
                        onTimeSelected = {
                            onChange(updateSchedule().copy(time = it))
                            showTimePicker.value = false
                        },
                        onDismiss = {
                            showTimePicker.value = false
                        }
                    )
                }

                Button(
                    onClick = {
                        showDatePicker.value = true
                    },
                    enabled = isActive
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Set date",
                        modifier = iconModifier
                    )
                    Text(schedule?.date?.let {
                        DateTimeFormatter
                            .ofLocalizedDate(FormatStyle.SHORT)
                            .format(it)
                    } ?: "Set date")
                }
                if (showDatePicker.value) {
                    DatePickerModal(
                        initialDate = schedule?.date,
                        onDateSelected = {
                            onChange(updateSchedule().copy(date = it))
                            showDatePicker.value = false
                        },
                        onDismiss = {
                            showDatePicker.value = false
                        }
                    )
                }
            }
        }
    }
}

private fun ScheduledTripSettings?.isDefaultOrCleared(): Boolean {
    if (this == null) return true
    // The default schedule object is active with no time or date. That still
    // shows "Set time" and "Set date", so there is nothing to reset.
    return time == null && date == null
}

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun PreviewEmpty() {
    TripWatchTheme(darkTheme = true) {
        ScheduleTripCard(
            schedule = null,
            onChange = {}
        )
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun PreviewPopulated() {
    TripWatchTheme(darkTheme = true) {
        ScheduleTripCard(
            schedule = ScheduledTripSettings(
                isActive = true,
                time = LocalTime.now(),
                date = LocalDate.now(),
                isDeparture = false
            ),
            onChange = {}
        )
    }
}