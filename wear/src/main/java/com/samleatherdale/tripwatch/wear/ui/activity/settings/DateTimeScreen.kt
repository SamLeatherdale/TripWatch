package com.samleatherdale.tripwatch.wear.ui.activity.settings

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.android.horologist.composables.TimePickerWith12HourClock
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import java.time.LocalTime

@Composable
fun DateTimeScreen(
    onChange: (dateTime: LocalTime) -> Unit,
    time: LocalTime?
) {
    TimePickerWith12HourClock(
        modifier = Modifier.padding(top = 4.dp),
        onTimeConfirm = onChange,
        time = time ?: LocalTime.now()
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun DateTimePreview() {
    AppTheme {
        DateTimeScreen(
            onChange = { },
            time = null
        )
    }
}