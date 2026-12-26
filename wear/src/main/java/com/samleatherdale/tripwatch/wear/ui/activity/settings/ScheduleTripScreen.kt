package com.samleatherdale.tripwatch.wear.ui.activity.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.wear.R
import androidx.navigation.NavController
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.google.android.horologist.composables.DatePicker
import com.google.android.horologist.composables.TimePickerWith12HourClock
import com.samleatherdale.tripwatch.common.model.ScheduledTripSettings
import com.samleatherdale.tripwatch.common.model.hasScheduleCustomization
import com.samleatherdale.tripwatch.common.model.isScheduleActive
import com.samleatherdale.tripwatch.common.myiconpack.Schedule
import com.samleatherdale.tripwatch.common.theme.Red500
import com.samleatherdale.tripwatch.common.util.formatUserTime
import com.samleatherdale.tripwatch.wear.ui.components.ScalingLazyColumnWithRotary
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun ScheduleTripScreen(
    navController: NavController,
    state: ScalingLazyListState,
    scheduledTrip: ScheduledTripSettings?,
    onChange: (settings: ScheduledTripSettings?) -> Unit
) {
    TrackedScreen(name = "ScheduleTripScreen")
    fun getSchedule() = scheduledTrip ?: ScheduledTripSettings()
    fun updateSchedule() = getSchedule().setModified()

    val iconModifier = Modifier.size(24.dp)
    val chipModifier = Modifier.fillMaxWidth()
    val isActive = scheduledTrip.isScheduleActive()

    ScalingLazyColumnWithRotary(
        modifier = Modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colors.background),
        verticalArrangement = Arrangement.spacedBy(
            4.dp,
            alignment = Alignment.CenterVertically
        ),
        state = state
    ) {
        item(key = "settings_schedule_label") {
            Text(text = stringResource(R.string.label_schedule_trip))
        }
        item(key = "settings_schedule_enabled") {
            ToggleChip(
                modifier = chipModifier,
                checked = isActive,
                onCheckedChange = {
                    onChange(
                        updateSchedule().copy(
                            isActive = it,
                        ).fixStale()
                    )
                },
                label = { Text(text = stringResource(R.string.schedule_enable)) },
                toggleControl = {
                    Icon(
                        imageVector = ToggleChipDefaults.switchIcon(
                            checked = isActive
                        ),
                        contentDescription = stringResource(
                            if (isActive) R.string.cd_on else R.string.cd_off
                        )
                    )
                }
            )
        }
        item(key = "settings_schedule_time") {
            Chip(
                modifier = chipModifier,
                onClick = { navController.navigate(route = SettingsScreenRoute.ScheduleTime) },
                enabled = isActive,
                label = {
                    Text(text = stringResource(R.string.schedule_set_time))
                },
                secondaryLabel = if (scheduledTrip?.time != null) {
                    {
                        Text(
                            text = formatUserTime(LocalContext.current, scheduledTrip.time!!, true)
                        )

                    }
                } else null,
                icon = {
                    Icon(
                        imageVector = Schedule,
                        contentDescription = stringResource(R.string.schedule_set_time),
                        modifier = iconModifier
                    )
                }
            )
        }
        item(key = "settings_schedule_date") {
            Chip(
                modifier = chipModifier,
                onClick = { navController.navigate(route = SettingsScreenRoute.ScheduleDate) },
                enabled = isActive,
                label = {
                    Text(text = stringResource(R.string.schedule_set_date))
                },
                secondaryLabel = if (scheduledTrip?.date != null) {
                    {
                        Text(
                            text = DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT)
                                .format(scheduledTrip.date)
                        )
                    }
                } else null,
                icon = {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = stringResource(R.string.schedule_set_date),
                        modifier = iconModifier
                    )
                }
            )
        }
        val isDeparture = getSchedule().isDeparture
        item(key = "settings_schedule_departure") {
            ToggleChip(
                modifier = chipModifier,
                checked = isDeparture,
                enabled = isActive,
                onCheckedChange = {
                    if (it) {
                        onChange(
                            updateSchedule().copy(
                                isDeparture = true
                            )
                        )
                    }
                },
                label = { Text(text = stringResource(com.samleatherdale.tripwatch.common.R.string.common_schedule_departure)) },
                toggleControl = {
                    Icon(
                        imageVector = ToggleChipDefaults.radioIcon(
                            checked = isDeparture
                        ),
                        contentDescription = stringResource(com.samleatherdale.tripwatch.common.R.string.common_schedule_departure)
                    )
                }
            )
        }
        item(key = "settings_schedule_arrival") {
            ToggleChip(
                modifier = chipModifier,
                checked = !isDeparture,
                enabled = isActive,
                onCheckedChange = {
                    if (it) {
                        onChange(
                            updateSchedule().copy(
                                isDeparture = false
                            )
                        )
                    }
                },
                label = { Text(text = stringResource(com.samleatherdale.tripwatch.common.R.string.common_schedule_arrival)) },
                toggleControl = {
                    Icon(
                        imageVector = ToggleChipDefaults.radioIcon(
                            checked = !isDeparture
                        ),
                        contentDescription = stringResource(com.samleatherdale.tripwatch.common.R.string.common_schedule_arrival)
                    )
                }
            )
        }
        if (scheduledTrip.hasScheduleCustomization()) {
            item(key = "settings_schedule_reset") {
                Chip(
                    modifier = chipModifier,
                    onClick = { onChange(null) },
                    colors = ChipDefaults.chipColors(backgroundColor = Red500),
                    label = {
                        Text(text = stringResource(R.string.schedule_reset))
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.schedule_reset),
                            modifier = iconModifier
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun ScheduleDateScreen(
    onChange: (dateTime: LocalDate) -> Unit,
    date: LocalDate?
) {
    TrackedScreen(name = "ScheduleDateScreen")
    DatePicker(
        modifier = Modifier.padding(top = 4.dp),
        onDateConfirm = onChange,
        date = date ?: LocalDate.now(),
        fromDate = LocalDate.now().minusDays(1)
    )
}

@Composable
fun ScheduleTimeScreen(
    onChange: (dateTime: LocalTime) -> Unit,
    time: LocalTime?
) {
    TrackedScreen(name = "ScheduleTimeScreen")
    TimePickerWith12HourClock(
        modifier = Modifier.padding(top = 4.dp),
        onTimeConfirm = onChange,
        time = time ?: LocalTime.now()
    )
}

@WearPreview
@Composable
private fun ScheduleTripScreenActivePreview() {
    AppTheme {
        ScheduleTripScreen(
            onChange = {},
            navController = rememberSwipeDismissableNavController(),
            state = rememberScalingLazyListState(),
            scheduledTrip = ScheduledTripSettings(
                date = LocalDate.now(),
                time = LocalTime.now()
            ),
        )
    }
}

@WearPreview
@Composable
private fun ScheduleTripScreenInactivePreview() {
    AppTheme {
        ScheduleTripScreen(
            onChange = {},
            navController = rememberSwipeDismissableNavController(),
            state = rememberScalingLazyListState(),
            scheduledTrip = null,
        )
    }
}

@WearPreview
@Composable
private fun ScheduleDatePreview() {
    AppTheme {
        ScheduleDateScreen(
            onChange = { },
            date = null
        )
    }
}

@WearPreview
@Composable
private fun ScheduleTimePreview() {
    AppTheme {
        ScheduleTimeScreen(
            onChange = { },
            time = null
        )
    }
}
