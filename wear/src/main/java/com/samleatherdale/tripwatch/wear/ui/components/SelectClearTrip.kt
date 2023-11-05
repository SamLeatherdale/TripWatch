package com.samleatherdale.tripwatch.wear.ui.components

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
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
import com.samleatherdale.tripwatch.common.icons.*
import com.samleatherdale.tripwatch.common.model.ChangeoverStatus
import com.samleatherdale.tripwatch.common.model.ScheduledTripSettings
import com.samleatherdale.tripwatch.common.theme.Green500
import com.samleatherdale.tripwatch.wear.ui.activity.main.getScheduledText
import com.samleatherdale.tripwatch.wear.ui.activity.settings.SettingsActivity
import com.samleatherdale.tripwatch.wear.ui.activity.settings.SettingsScreenRoute
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.getChangeoverColor

@Composable
fun SelectClearTripChip(
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val text = "Watch trip".takeUnless { isSelected } ?: "Unwatch trip"
    CompactChip(
        onClick = onClick,
        colors = ChipDefaults.chipColors(
            backgroundColor = Green500.takeUnless { isSelected } ?: MaterialTheme.colors.primary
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
    isLoading: Boolean,
    onClick: () -> Unit,
) {
    ChevronChip(
        isTop = isTop,
        onClick = onClick,
        label = "Load ${if (isPrev) "Previous" else "Next"}",
        isLoading = isLoading
    )
}

@Composable
fun ChevronChip(
    isTop: Boolean,
    isLoading: Boolean,
    onClick: () -> Unit,
    label: String
) {
    CompactChip(
        onClick = onClick,
        colors = ChipDefaults.chipColors(MaterialTheme.colors.surface),
        label = { Text(text = label) },
        icon = {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    imageVector = if (isTop) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = label
                )
            }
        }
    )
}

@Composable
fun ChangeoverChip(
    changeoverStatus: ChangeoverStatus,
    onClick: () -> Unit,
) {
    val label = "${changeoverStatus.message} transfer"
    CompactChip(
        onClick = onClick,
        label = {
            Text(text = label)
        },
        colors = ChipDefaults.chipColors(
            getChangeoverColor(changeoverStatus = changeoverStatus)
        ),
        icon = {
            Icon(
                modifier = Modifier.size(16.dp),
                imageVector = Warning.takeIf { changeoverStatus == ChangeoverStatus.Warning }
                    ?: Error,
                contentDescription = label
            )
        },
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
    AppTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SelectClearTripChip(isSelected = true) {}
            SelectClearTripChip(isSelected = false) {}
        }
    }
}

@Preview
@Composable
private fun GetMoreChipPreview() {
    Column {
        GetMoreChip(isTop = true, isPrev = true, isLoading = false) {}
        GetMoreChip(isTop = false, isPrev = false, isLoading = false) {}
        GetMoreChip(isTop = false, isPrev = false, isLoading = true) {}
    }
}

@Preview
@Composable
private fun ChangeoverChipPreview() {
    AppTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ChangeoverChip(changeoverStatus = ChangeoverStatus.Warning) {}
            ChangeoverChip(changeoverStatus = ChangeoverStatus.Impossible) {}
        }
    }
}