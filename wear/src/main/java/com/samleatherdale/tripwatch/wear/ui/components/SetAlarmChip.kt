package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.wear.R
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.Text
import com.samleatherdale.tripwatch.common.model.AlarmSettings
import com.samleatherdale.tripwatch.common.myiconpack.Alarm

@Composable
fun SetAlarmChip(
    alarm: AlarmSettings?,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    val context = LocalContext.current
    val setAlarmLabel = stringResource(R.string.alarm_set)
    Chip(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        enabled = enabled,
        icon = {
            Icon(
                modifier = Modifier.size(24.dp),
                imageVector = Alarm,
                contentDescription = setAlarmLabel,
            )
        },
        label = {
            Text(text = alarm?.primaryLabel(context) ?: setAlarmLabel)
        },
        secondaryLabel = alarm?.let {
            {
                Text(text = it.secondaryLabel(LocalContext.current))
            }
        },
    )
}
