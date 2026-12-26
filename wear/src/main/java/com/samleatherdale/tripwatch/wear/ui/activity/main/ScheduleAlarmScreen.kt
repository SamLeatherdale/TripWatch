package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.model.AlarmSettings
import com.samleatherdale.tripwatch.common.model.mocks.DocsFixtures
import com.samleatherdale.tripwatch.common.myiconpack.Warning
import com.samleatherdale.tripwatch.common.theme.Orange850
import com.samleatherdale.tripwatch.wear.WearApp
import com.samleatherdale.tripwatch.wear.ui.components.ScalingLazyColumnWithRotary
import com.samleatherdale.tripwatch.wear.ui.components.SetAlarmChip
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen

@Composable
fun ScheduleAlarmScreen(
    state: ScalingLazyListState,
    alarm: AlarmSettings?,
    isLeg: Boolean,
    onChange: (settings: AlarmSettings) -> Unit,
    onSetTime: () -> Unit,
    onRequestPermission: (callback: () -> Unit) -> Unit,
    supportsExactAlarm: Boolean,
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
            Text(text = "Set ${if (isLeg) "trip leg" else "trip"} alarm")
        }
        item(key = "settings_schedule_enabled") {
            ToggleChip(
                modifier = chipModifier,
                checked = isActive,
                onCheckedChange = { isChecked ->
                    val callback = {
                        if (alarm == null) {
                            onSetTime()
                        } else {
                            onChange(alarm.toggleActive(isChecked))
                        }
                    }
                    if (isChecked) {
                        onRequestPermission(callback)
                    } else {
                        callback()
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
            SetAlarmChip(alarm = alarm, onClick = onSetTime, enabled = isActive)
        }
        if (!supportsExactAlarm) {
            item(key = "settings_schedule_exact") {
                ExactAlarmWarning()
            }
        }
    }
}

@Composable
private fun ExactAlarmWarning() {
    val iconModifier = Modifier
        .padding(top = 1.dp, end = 4.dp)
        .size(18.dp)
    TitleCard(
        onClick = { WearApp.getInstance().openAlarmSettings() },
        backgroundPainter = CardDefaults.cardBackgroundPainter(
            startBackgroundColor = Orange850
        ),
        contentColor = Color.White,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    modifier = iconModifier,
                    imageVector = Warning,
                    contentDescription = "Alarm warning"
                )
                Text(text = "Alarm setting")
            }
        },
        content = {
            Text(
                text = "Please enable the alarms permission, to avoid alarms activating late.",
            )
        }
    )
}


@WearPreview
@Composable
private fun ScheduleTripScreenActivePreview() {
    AppTheme {
        ScheduleAlarmScreen(
            state = rememberScalingLazyListState(),
            alarm = AlarmSettings(),
            isLeg = false,
            onChange = {},
            onSetTime = {},
            onRequestPermission = {},
            supportsExactAlarm = true
        )
    }
}

@WearPreview
@Composable
private fun ScheduleTripScreenInactivePreview() {
    AppTheme {
        ScheduleAlarmScreen(
            state = rememberScalingLazyListState(),
            alarm = null,
            isLeg = true,
            onChange = {},
            onSetTime = {},
            onRequestPermission = {},
            supportsExactAlarm = false
        )
    }
}

@WearPreview
@Composable
private fun ScheduleAlarmPermissionDeniedPreview() {
    AppTheme {
        ScheduleAlarmScreen(
            state = rememberScalingLazyListState(initialCenterItemIndex = 3),
            alarm = DocsFixtures.activeAlarm,
            isLeg = false,
            onChange = {},
            onSetTime = {},
            onRequestPermission = {},
            supportsExactAlarm = false,
        )
    }
}

