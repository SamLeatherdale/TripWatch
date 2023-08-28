package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.Text
import com.samleatherdale.tripwatch.common.icons.Alarm
import com.samleatherdale.tripwatch.common.model.AlarmSettings
import com.samleatherdale.tripwatch.common.model.getParraTrip
import com.samleatherdale.tripwatch.common.model.getT1Leg
import com.samleatherdale.tripwatch.wear.ui.components.CenterRow
import com.samleatherdale.tripwatch.wear.ui.components.ConfirmationDialog
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen
import com.samleatherdale.tripwatch.wear.ui.util.infiniteVibrate

@Composable
fun RingAlarmScreen(
    alarm: AlarmSettings,
    onDismiss: () -> Unit,
    isAmbient: Boolean,
) {
    TrackedScreen(name = "RingAlarmScreen")
    val context = LocalContext.current
    DisposableEffect(alarm.tripId) {
        val cancelVibration = infiniteVibrate(context)
        onDispose {
            cancelVibration()
        }
    }
    ConfirmationDialog(
        showDismiss = false,
        showConfirm = !isAmbient,
        title = {
            CenterRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
            ) {
                Icon(
                    imageVector = Alarm,
                    contentDescription = "Alarm",
                    modifier = Modifier.size(12.dp)
                )
                Text(text = "Trip alarm")
            }
        },
        message = {
            Text(
                text = alarm.getNotificationMessage(context),
                textAlign = TextAlign.Center,
            )
        },
        onClose = {
            onDismiss()
        },
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun RingAlarmPreview() {
    AppTheme {
        RingAlarmScreen(
            alarm = AlarmSettings().setTrip(getParraTrip(), getT1Leg()),
            onDismiss = {},
            isAmbient = false
        )
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun RingAlarmPreviewAmbient() {
    AppTheme {
        RingAlarmScreen(
            alarm = AlarmSettings().setTrip(getParraTrip(), getT1Leg()),
            onDismiss = {},
            isAmbient = true
        )
    }
}