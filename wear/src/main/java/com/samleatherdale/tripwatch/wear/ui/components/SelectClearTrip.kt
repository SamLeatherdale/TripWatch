package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.samleatherdale.tripwatch.wear.R
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.ToggleChipDefaults
import androidx.wear.compose.material.dialog.Dialog
import com.samleatherdale.tripwatch.common.model.ScheduledTripSettings
import com.samleatherdale.tripwatch.common.myiconpack.Help
import com.samleatherdale.tripwatch.common.myiconpack.Visibility
import com.samleatherdale.tripwatch.common.myiconpack.VisibilityOff
import com.samleatherdale.tripwatch.common.theme.Green500
import com.samleatherdale.tripwatch.wear.ui.theme.AppThemeBg
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun SelectClearTripChip(
    scheduledTripSettings: ScheduledTripSettings? = null,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    val text = stringResource(
        if (isSelected) R.string.trip_unwatch else R.string.trip_watch
    )

    var showScheduleDialog by remember { mutableStateOf(false) }
    Dialog(
        showDialog = showScheduleDialog,
        onDismissRequest = { showScheduleDialog = false }
    ) {
        WatchedTripInfoDialog(
            onDismissRequest = { showScheduleDialog = false }
        )
    }
    SplitChip(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        colors = ToggleChipDefaults.splitToggleChipColors(
            backgroundColor = Green500.takeUnless { isSelected } ?: MaterialTheme.colors.primary,
            contentColor = Color.Companion.White.takeUnless { isSelected }
                ?: MaterialTheme.colors.onPrimary
        ),
        label = { Text(text = text) },
        secondaryLabel = if (scheduledTripSettings?.time != null) {
            {
                Text(
                    text = scheduledTripSettings.formatTime(context) ?: "",
                )
            }
        } else null,
        icon = {
            Icon(
                modifier = Modifier.size(24.dp),
                imageVector = Visibility.takeUnless { isSelected } ?: VisibilityOff,
                contentDescription = text
            )
        },
        onClickSecondary = {
            showScheduleDialog = true
        },
        secondaryControl = if (scheduledTripSettings != null) {
            {
                Icon(
                    modifier = Modifier.size(18.dp),
                    imageVector = Help,
                    contentDescription = stringResource(R.string.cd_info)
                )
            }
        } else null
    )
}

@Composable
private fun WatchedTripInfoDialog(
    onDismissRequest: () -> Unit
) {
    ConfirmationDialog(
        title = {},
        message = {
            Text(
                stringResource(R.string.trip_watch_help),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(stringResource(R.string.trip_unwatch_help), textAlign = TextAlign.Center)
        },
        showDismiss = false,
        onClose = { onDismissRequest() }
    )
}


@Preview
@Composable
private fun SelectTripPreview() {
    AppThemeBg(
        modifier = Modifier.width(200.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SelectClearTripChip(isSelected = false) {}
            SelectClearTripChip(isSelected = true) {}
            SelectClearTripChip(
                isSelected = true,
                scheduledTripSettings = ScheduledTripSettings(
                    date = LocalDate.now(),
                    time = LocalTime.now()
                )
            ) {}
        }
    }
}

@WearPreview
@Composable
private fun WatchedTripInfoDialogPreview() {
    AppThemeBg {
        WatchedTripInfoDialog(onDismissRequest = {})
    }
}
