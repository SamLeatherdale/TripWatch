package com.samleatherdale.tripwatch.wear.ui.components

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.Text
import com.samleatherdale.tripwatch.common.model.ScheduledTripSettings
import com.samleatherdale.tripwatch.common.myiconpack.Schedule
import com.samleatherdale.tripwatch.wear.ui.activity.settings.SettingsActivity
import com.samleatherdale.tripwatch.wear.ui.activity.settings.SettingsScreenRoute
import com.samleatherdale.tripwatch.wear.ui.theme.AppThemeBg
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun SetScheduleChip(
    scheduledTrip: ScheduledTripSettings,
) {
    val context = LocalContext.current
    Chip(
        modifier = Modifier.fillMaxWidth(),
        onClick = {
            openScheduleScreen(context)
        },
        icon = {
            Icon(
                imageVector = Schedule,
                contentDescription = androidx.compose.ui.res.stringResource(
                    com.samleatherdale.tripwatch.wear.R.string.cd_schedule
                ),
                modifier = Modifier.size(24.dp)
            )
        },
        label = {
            Text(text = scheduledTrip.getDepartLabelLong(context))
        },
        secondaryLabel = {
            Text(text = scheduledTrip.printDateTime(context))
        }
    )
}

private fun openScheduleScreen(context: android.content.Context) {
    context.startActivity(
        Intent(context, SettingsActivity::class.java)
            .putExtra(
                SettingsActivity.EXTRA_START_DESTINATION,
                SettingsScreenRoute.serialize(SettingsScreenRoute.ScheduleTrip)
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
                )
            )
        }
    }
}
