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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.samleatherdale.tripwatch.phone.R
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.common.model.ScheduledTripSettings
import com.samleatherdale.tripwatch.common.model.hasScheduleCustomization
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
                Text(
                    text = stringResource(R.string.schedule_trip_title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                )

                ButtonRow {
                    if (schedule.hasScheduleCustomization()) {
                        FilledIconButton(onClick = { onChange(null) }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = stringResource(R.string.cd_reset),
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
                val radioButtonModifier = Modifier.weight(1f)
                RadioButtonLabelled(
                    modifier = radioButtonModifier,
                    selected = getSchedule().isDeparture,
                    onSelected = {
                        onChange(updateSchedule().copy(isDeparture = true))
                    },
                    text = stringResource(R.string.schedule_depart_at),
                    enabled = isActive
                )
                RadioButtonLabelled(
                    modifier = radioButtonModifier,
                    selected = !getSchedule().isDeparture,
                    onSelected = {
                        onChange(updateSchedule().copy(isDeparture = false))
                    },
                    text = stringResource(R.string.schedule_arrive_by),
                    enabled = isActive
                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        showTimePicker.value = true
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    enabled = isActive
                ) {
                    Icon(
                        imageVector = Schedule,
                        contentDescription = stringResource(R.string.schedule_set_time),
                        modifier = iconModifier
                    )
                    Text(
                        text = schedule?.time?.let {
                            formatUserTime(
                                LocalContext.current,
                                it,
                                true
                            )
                        } ?: stringResource(R.string.schedule_set_time),
                        textAlign = TextAlign.Center,
                    )
                }

                Button(
                    onClick = {
                        showDatePicker.value = true
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    enabled = isActive
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = stringResource(R.string.schedule_set_date),
                        modifier = iconModifier
                    )
                    Text(
                        text = schedule?.date?.let {
                            DateTimeFormatter
                                .ofLocalizedDate(FormatStyle.SHORT)
                                .format(it)
                        } ?: stringResource(R.string.schedule_set_date),
                        textAlign = TextAlign.Center,
                    )
                }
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