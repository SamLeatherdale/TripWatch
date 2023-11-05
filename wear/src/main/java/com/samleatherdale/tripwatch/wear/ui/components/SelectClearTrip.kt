package com.samleatherdale.tripwatch.wear.ui.components

import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.icons.Schedule
import com.samleatherdale.tripwatch.common.icons.Visibility
import com.samleatherdale.tripwatch.common.icons.VisibilityOff
import com.samleatherdale.tripwatch.common.model.ScheduledTripSettings
import com.samleatherdale.tripwatch.common.theme.Green500
import com.samleatherdale.tripwatch.wear.ui.activity.main.getScheduledText
import com.samleatherdale.tripwatch.wear.ui.activity.settings.SettingsActivity
import com.samleatherdale.tripwatch.wear.ui.activity.settings.SettingsScreenRoute

@Composable
fun SelectClearTripChip(
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val text = "Watch trip".takeUnless { isSelected } ?: "Unwatch trip"
    CompactChip(
        onClick = onClick,
        colors = ChipDefaults.chipColors(
            backgroundColor = Green500.takeUnless { isSelected } ?: MaterialTheme.colors.error
        ),
        label = { Text(text = text) },
        icon = {
            Icon(
                modifier = Modifier.size(24.dp),
                imageVector = Visibility.takeUnless { isSelected } ?: VisibilityOff,
                contentDescription = text
            )
        }
    )
}

@Composable
fun GetMoreChip(
    isTop: Boolean,
    isPrev: Boolean,
    onClick: () -> Unit
) {
    CompactChip(
        onClick = onClick,
        colors = ChipDefaults.chipColors(MaterialTheme.colors.surface),
        label = { Text(text = "Load ${if (isPrev) "Previous" else "Next"}") },
        icon = {
            Icon(
                imageVector = if (isTop) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = "Clear"
            )
        }
    )
}

@Composable
fun SetScheduleChip(
    scheduledTrip: ScheduledTripSettings
) {
    val context = LocalContext.current
    Chip(
        modifier = Modifier.fillMaxWidth(),
        onClick = {
            context.startActivity(
                Intent(context, SettingsActivity::class.java)
                    .putExtra(
                        SettingsActivity.EXTRA_START_DESTINATION,
                        SettingsScreenRoute.ScheduleTrip.route
                    )
            )
        },
        icon = {
            Icon(
                imageVector = Schedule,
                contentDescription = "Schedule",
                modifier = Modifier.size(16.dp)
            )
        },
        label = {
            Text(text = scheduledTrip.getDepartLabelLong())
        },
        secondaryLabel = {
            Text(text = getScheduledText(scheduledTrip))
        }
    )
}


@Preview
@Composable
private fun SelectTripPreview() {
    SelectClearTripChip(isSelected = false) {

    }
}

@Preview
@Composable
private fun ClearTripPreview() {
    SelectClearTripChip(isSelected = true) {

    }
}

@Preview
@Composable
private fun GetMoreChipPreview() {
    Column {
        GetMoreChip(isTop = true, isPrev = true) {}
        GetMoreChip(isTop = false, isPrev = false) {}
    }
}