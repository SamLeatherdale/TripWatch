package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.samleatherdale.tripwatch.wear.R
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.Text
import com.samleatherdale.tripwatch.common.model.AlarmSettings
import com.samleatherdale.tripwatch.common.model.getParraTrip
import com.samleatherdale.tripwatch.common.model.getT1Leg
import com.samleatherdale.tripwatch.common.myiconpack.Alarm
import com.samleatherdale.tripwatch.wear.AlarmRingService
import com.samleatherdale.tripwatch.wear.ui.components.CenterRow
import com.samleatherdale.tripwatch.wear.ui.components.ConfirmationDialog
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen

@Composable
fun RingAlarmScreen(
    alarm: AlarmSettings,
    onDismiss: () -> Unit,
    isAmbient: Boolean,
) {
    TrackedScreen(name = "RingAlarmScreen")
    val context = LocalContext.current
    DisposableEffect(alarm.alarmId) {
        onDispose {
            if (AlarmRingService.isRinging) {
                AlarmRingService.stop(context)
            }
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
                    contentDescription = stringResource(R.string.cd_alarm),
                    modifier = Modifier.size(12.dp)
                )
                Text(text = stringResource(R.string.alarm_trip_alarm))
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

@WearPreview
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

@WearPreview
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
