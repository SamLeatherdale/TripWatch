package com.samleatherdale.tripwatch.wear.ui.components

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.Text
import com.samleatherdale.tripwatch.common.icons.Schedule
import com.samleatherdale.tripwatch.common.model.ScheduledTripSettings
import com.samleatherdale.tripwatch.wear.ui.activity.main.getScheduledText
import com.samleatherdale.tripwatch.wear.ui.activity.settings.SettingsActivity
import com.samleatherdale.tripwatch.wear.ui.activity.settings.SettingsScreenRoute
import com.samleatherdale.tripwatch.wear.ui.theme.AppThemeBg
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun SetScheduleChip(
    scheduledTrip: ScheduledTripSettings,
    isSavedTrip: Boolean,
    onClick: () -> Unit = {},
) {
    Chip(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        icon = {
            Icon(
                imageVector = Schedule,
                contentDescription = "Schedule",
                modifier = Modifier.size(24.dp)
            )
        },
        label = {
            Text(text = scheduledTrip.getDepartLabelLong().takeUnless { isSavedTrip }
                ?: "Watched trip")
        },
        secondaryLabel = {
            Text(text = getScheduledText(scheduledTrip))
        }
    )
}

fun openScheduleScreen(context: android.content.Context) {
    context.startActivity(
        Intent(context, SettingsActivity::class.java)
            .putExtra(
                SettingsActivity.EXTRA_START_DESTINATION,
                SettingsScreenRoute.ScheduleTrip.route
            )
    )
}

@Preview
@Composable
private fun SetSchedulePreview() {
    AppThemeBg(
        modifier = Modifier.width(200.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SetScheduleChip(
                scheduledTrip = ScheduledTripSettings(
                    date = LocalDate.now(),
                    time = LocalTime.now()
                ),
                isSavedTrip = false
            )
            SetScheduleChip(
                scheduledTrip = ScheduledTripSettings(
                    date = LocalDate.now(),
                    time = LocalTime.now()
                ),
                isSavedTrip = true
            )
        }
    }
}