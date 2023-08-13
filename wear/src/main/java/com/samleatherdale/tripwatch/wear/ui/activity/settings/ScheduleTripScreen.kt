package com.samleatherdale.tripwatch.wear.ui.activity.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.google.android.horologist.composables.DatePicker
import com.google.android.horologist.composables.TimePickerWith12HourClock
import com.samleatherdale.tripwatch.common.icons.Schedule
import com.samleatherdale.tripwatch.common.model.ScheduledTripSettings
import com.samleatherdale.tripwatch.common.model.isScheduleActive
import com.samleatherdale.tripwatch.common.theme.Red500
import com.samleatherdale.tripwatch.common.util.formatUserTime
import com.samleatherdale.tripwatch.wear.ui.components.ChevronLabel
import com.samleatherdale.tripwatch.wear.ui.components.ScalingLazyColumnWithRotary
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen
import java.time.LocalDate
import java.time.LocalDateTime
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
    fun getSettings(): ScheduledTripSettings {
        return scheduledTrip ?: ScheduledTripSettings()
    }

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
            Text(text = "Schedule trip")
        }
        item(key = "settings_schedule_enabled") {
            ToggleChip(
                modifier = chipModifier,
                checked = isActive,
                onCheckedChange = {
                    val modified = getSettings().modified
                    var settings = getSettings().copy(isActive = it, modified = LocalDateTime.now())
                    if (it && modified.isBefore(LocalDateTime.now().minusHours(12))) {
                        settings = ScheduledTripSettings()
                    }
                    onChange(settings)
                },
                label = { Text(text = "Enable schedule") },
                toggleControl = {
                    Icon(
                        imageVector = ToggleChipDefaults.switchIcon(
                            checked = isActive
                        ),
                        contentDescription = if (isActive) "On" else "Off"
                    )
                }
            )
        }
        item(key = "settings_schedule_time") {
            Chip(
                modifier = chipModifier,
                onClick = { navController.navigate(route = SettingsScreenRoute.ScheduleTime.route) },
                enabled = isActive,
                label = {
                    ChevronLabel {
                        Text(text = "Set time")
                    }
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
                        contentDescription = "Set time",
                        modifier = iconModifier
                    )
                }
            )
        }
        item(key = "settings_schedule_date") {
            Chip(
                modifier = chipModifier,
                onClick = { navController.navigate(route = SettingsScreenRoute.ScheduleDate.route) },
                enabled = isActive,
                label = {
                    ChevronLabel {
                        Text(text = "Set date")
                    }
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
                        contentDescription = "Set date",
                        modifier = iconModifier
                    )
                }
            )
        }
        val isDeparture = scheduledTrip == null || scheduledTrip.isDeparture
        item(key = "settings_schedule_departure") {
            ToggleChip(
                modifier = chipModifier,
                checked = isDeparture,
                enabled = isActive,
                onCheckedChange = {
                    if (it) {
                        onChange(
                            getSettings().copy(
                                isDeparture = true,
                                modified = LocalDateTime.now()
                            )
                        )
                    }
                },
                label = { Text(text = "Departure") },
                toggleControl = {
                    Icon(
                        imageVector = ToggleChipDefaults.radioIcon(
                            checked = isDeparture
                        ),
                        contentDescription = "Departure"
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
                            getSettings().copy(
                                isDeparture = false,
                                modified = LocalDateTime.now()
                            )
                        )
                    }
                },
                label = { Text(text = "Arrival") },
                toggleControl = {
                    Icon(
                        imageVector = ToggleChipDefaults.radioIcon(
                            checked = !isDeparture
                        ),
                        contentDescription = "Arrival"
                    )
                }
            )
        }
        item(key = "settings_schedule_reset") {
            Chip(
                modifier = chipModifier,
                onClick = { onChange(null) },
                colors = ChipDefaults.chipColors(backgroundColor = Red500),
                label = {
                    Text(text = "Reset schedule")
                },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Reset schedule",
                        modifier = iconModifier
                    )
                }
            )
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
        date = date ?: LocalDate.now()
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

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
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

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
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

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun ScheduleDatePreview() {
    AppTheme {
        ScheduleDateScreen(
            onChange = { },
            date = null
        )
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun ScheduleTimePreview() {
    AppTheme {
        ScheduleTimeScreen(
            onChange = { },
            time = null
        )
    }
}