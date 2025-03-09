package com.samleatherdale.tripwatch.phone.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme
import com.samleatherdale.tripwatch.phone.ui.theme.previewDevice
import java.time.LocalTime
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerModal(
    onDismiss: () -> Unit,
    onTimeSelected: (LocalTime) -> Unit,
    initialTime: LocalTime?,
) {
    val currentTime = Calendar.getInstance()

    val timePickerState = rememberTimePickerState(
        initialHour = initialTime?.hour ?: currentTime.get(Calendar.HOUR_OF_DAY),
        initialMinute = initialTime?.minute ?: currentTime.get(Calendar.MINUTE),
    )

    TimePickerDialog(
        onDismissRequest = onDismiss,
        // TODO: These are deliberately backwards until the library fixes the ordering
        // https://issuetracker.google.com/issues/401594952
        confirmButton = {
            TextButton(onClick = { onDismiss() }) {
                Text("Dismiss")
            }
        },
        dismissButton = {
            TextButton(onClick = {
                onTimeSelected(
                    LocalTime.of(
                        timePickerState.hour,
                        timePickerState.minute
                    )
                )
            }) {
                Text("OK")
            }
        },
        title = {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                text = "Select time",
                style = MaterialTheme.typography.labelMedium
            )
        }
    ) {
        TimePicker(
            state = timePickerState,
        )
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun TimePickerModalPreview() {
    TripWatchTheme(darkTheme = true) {
        TimePickerModal(
            onDismiss = {},
            onTimeSelected = {},
            initialTime = null
        )
    }
}