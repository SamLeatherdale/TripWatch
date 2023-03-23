package com.samleatherdale.tripwatch.wear.ui.activity.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.wear.ui.components.ScalingLazyColumnWithRotary
import com.samleatherdale.tripwatch.wear.ui.components.TransportIcon
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme

@Composable
fun ModeSelectionScreen(
    state: ScalingLazyListState,
    excludedModes: Set<String>,
    onChange: (value: TransportMode, on: Boolean) -> Unit,
    isPreview: Boolean = false,
) {
    val modes = listOf(
        TransportMode.TRAIN,
        TransportMode.METRO,
        TransportMode.LIGHT_RAIL,
        TransportMode.FERRY,
        TransportMode.BUS,
        TransportMode.SCHOOL_BUS,
        TransportMode.COACH,

        )
    ScalingLazyColumnWithRotary(
        isPreview = isPreview,
        modifier = Modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colors.background),
        verticalArrangement = Arrangement.spacedBy(
            4.dp,
            alignment = Alignment.CenterVertically
        ),
        state = state
    ) {
        item(key = "settings_modes_title") {
            Text(text = "Select transit modes")
        }
        items(modes.size) {
            val mode = modes[it]
            ModeSelectionChip(
                mode = mode,
                onChange = onChange,
                checked = !excludedModes.contains(mode.value.toString())
            )
        }
    }
}

@Composable
fun ModeSelectionChip(
    mode: TransportMode,
    checked: Boolean,
    onChange: (value: TransportMode, on: Boolean) -> Unit
) {
    val color = mode.color
    ToggleChip(
        modifier = Modifier.fillMaxWidth(),
        checked = checked,
        onCheckedChange = { onChange(mode, it) },
        colors = ToggleChipDefaults.toggleChipColors(
            checkedStartBackgroundColor = color,
            checkedEndBackgroundColor = color,
            checkedToggleControlColor = Color.White,
            checkedContentColor = Color.White,
            uncheckedContentColor = Color.White,
        ),
        label = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TransportIcon(
                    color = color,
                    text = mode.letter
                )
                Text(mode.niceName)
            }

        },
        toggleControl = {
            Icon(
                imageVector = ToggleChipDefaults.checkboxIcon(
                    checked = checked
                ),
                contentDescription = if (checked) "On" else "Off"
            )
        }
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun ModeSelectionPreview() {
    AppTheme {
        ModeSelectionScreen(
            isPreview = true,
            state = rememberScalingLazyListState(),
            excludedModes = setOf(),
            onChange = { _, _ -> }
        )
    }
}