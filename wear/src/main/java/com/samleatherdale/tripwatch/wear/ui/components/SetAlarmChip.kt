package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.Text
import com.samleatherdale.tripwatch.common.icons.Alarm
import com.samleatherdale.tripwatch.common.model.AlarmSettings

@Composable
fun SetAlarmChip(
    alarm: AlarmSettings?,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    Chip(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        enabled = enabled,
        icon = {
            Icon(
                modifier = Modifier.size(24.dp),
                imageVector = Alarm,
                contentDescription = "Set alarm",
            )
        },
        label = {
            ChevronLabel {
                Text(text = alarm?.primaryLabel() ?: "Set alarm")
            }
        },
        secondaryLabel = alarm?.let {
            {
                Text(text = it.secondaryLabel(LocalContext.current))
            }
        },
    )
}