package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.icons.Alarm
import com.samleatherdale.tripwatch.common.model.AlarmSettings
import com.samleatherdale.tripwatch.wear.ui.components.ChevronLabel
import com.samleatherdale.tripwatch.wear.ui.components.ScalingLazyColumnWithRotary
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen

private val iconModifier = Modifier.size(24.dp)

@Composable
fun ScheduleAlarmScreen(
    state: ScalingLazyListState,
    alarm: AlarmSettings?,
    onChange: (settings: AlarmSettings) -> Unit,
    onSetTime: () -> Unit,
    supportsExactAlarm: Boolean = false,
) {
    TrackedScreen(name = "ScheduleAlarmScreen")

    val chipModifier = Modifier.fillMaxWidth()
    val isActive = alarm?.isActive == true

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
            Text(text = "Set trip alarm")
        }
        item(key = "settings_schedule_enabled") {
            ToggleChip(
                modifier = chipModifier,
                checked = isActive,
                onCheckedChange = {
                    if (alarm == null) {
                        onSetTime()
                    } else {
                        onChange(alarm.toggleActive(it))
                    }
                },
                label = { Text(text = "Enable alarm") },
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
                onClick = onSetTime,
                enabled = isActive,
                label = {
                    ChevronLabel {
                        Text(text = alarm?.primaryLabel() ?: "Set alarm")
                    }
                },
                secondaryLabel = alarm?.let {
                    {
                        Text(
                            text = it.secondaryLabel(LocalContext.current)
                        )
                    }
                },
                icon = {
                    Icon(
                        imageVector = Alarm,
                        contentDescription = "Set alarm",
                        modifier = iconModifier
                    )
                }
            )
        }
        if (!supportsExactAlarm) {
            item(key = "settings_schedule_exact") {
                Text(
                    text = "Warning: Exact alarms are not supported on this device. Alarms may be delivered late.",
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}


@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun ScheduleTripScreenActivePreview() {
    AppTheme {
        ScheduleAlarmScreen(
            state = rememberScalingLazyListState(),
            alarm = AlarmSettings(),
            onChange = {},
            onSetTime = {}
        )
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun ScheduleTripScreenInactivePreview() {
    AppTheme {
        ScheduleAlarmScreen(
            state = rememberScalingLazyListState(),
            alarm = null,
            onChange = {},
            onSetTime = {}
        )
    }
}

