package com.samleatherdale.tripwatch.wear.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.icons.*
import com.samleatherdale.tripwatch.common.model.ScheduledTripSettings
import com.samleatherdale.tripwatch.common.theme.Green500
import com.samleatherdale.tripwatch.wear.ui.activity.main.getScheduledText
import com.samleatherdale.tripwatch.wear.ui.activity.settings.SettingsActivity
import com.samleatherdale.tripwatch.wear.ui.activity.settings.SettingsScreenRoute
import com.samleatherdale.tripwatch.wear.ui.theme.colors
import com.samleatherdale.tripwatch.wear.ui.theme.success

@Composable
fun SelectTripChip(
    onSelectTrip: () -> Unit
) {
    CompactChip(
        onClick = onSelectTrip,
        colors = ChipDefaults.chipColors(backgroundColor = Green500),
        icon = {
            Icon(imageVector = Visibility, contentDescription = "Select")
        },
        label = {
            Text(text = "Watch trip")
        }
    )
}

@Composable
fun ClearTripChip(
    onClearTrip: () -> Unit
) {
    CompactChip(
        onClick = onClearTrip,
        colors = ChipDefaults.chipColors(backgroundColor = MaterialTheme.colors.error),
        label = { Text(text = "Clear trip") },
        icon = {
            Icon(
                modifier = Modifier.size(24.dp),
                imageVector = Icons.Default.Delete,
                contentDescription = "Clear"
            )
        }
    )
}

@Composable
fun StartNavigationChip(
    onSelectTrip: () -> Unit
) {
    CompactChip(
        onClick = onSelectTrip,
        colors = ChipDefaults.chipColors(backgroundColor = Green500),
        icon = {
            Icon(imageVector = Directions, contentDescription = "Start")
        },
        label = {
            Text(text = "Start trip")
        }
    )
}

@Composable
fun StopNavigationChip(
    onClearTrip: () -> Unit
) {
    CompactChip(
        onClick = onClearTrip,
        colors = ChipDefaults.chipColors(backgroundColor = MaterialTheme.colors.error),
        label = { Text(text = "Stop trip") },
        icon = {
            Icon(
                imageVector = DirectionsOff,
                contentDescription = "Stop"
            )
        }
    )
}

@Composable
fun WatchStartNavigationChip(
    modifier: Modifier = Modifier,
    isSelected: Boolean,
    isNavigation: Boolean,
    secondaryEnabled: Boolean,
    onSelect: () -> Unit,
    onStart: () -> Unit
) {
    val iconModifier = Modifier.size(18.dp)
    val textStyle = MaterialTheme.typography.caption2.fontStyle
    SplitChip(
        modifier = modifier,
        label = {
            CenterColumn {
                Icon(
                    modifier = iconModifier,
                    imageVector = Visibility.takeUnless { isSelected } ?: VisibilityOff,
                    contentDescription = "Select"
                )
                Text(
                    fontStyle = textStyle,
                    text = "Watch".takeUnless { isSelected } ?: "Unwatch"
                )
            }
        },
        secondaryEnabled = secondaryEnabled,
        secondaryControl = {
            CenterColumn {
                Icon(
                    modifier = iconModifier,
                    imageVector = Directions.takeUnless { isNavigation } ?: DirectionsOff,
                    contentDescription = "Start"
                )
                Text(
                    fontStyle = textStyle,
                    text = "Start".takeUnless { isNavigation } ?: "Stop"
                )
            }
        },
        colors = ToggleChipDefaults.splitToggleChipColors(
            backgroundColor = if (isSelected) colors.error else colors.success,
            splitBackgroundOverlayColor = (if (isNavigation) colors.error else colors.success).copy(
                alpha = 0.9f
            )
        ),
        onClick = onSelect,
        onClickSecondary = onStart,
        border = ChipDefaults.chipBorder(
            borderStroke = BorderStroke(
                1.dp,
                Color.White.copy(alpha = 0.5f)
            )
        )
    )
}

@Composable
fun GetMoreChip(
    isPrev: Boolean,
    onClick: () -> Unit
) {
    CompactChip(
        onClick = onClick,
        colors = ChipDefaults.chipColors(MaterialTheme.colors.surface),
        label = { Text(text = "Load ${if (isPrev) "Previous" else "Next"}") },
        icon = {
            Icon(
                imageVector = if (isPrev) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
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
            ChevronLabel {
                Text(text = scheduledTrip.getDepartLabelLong())
            }
        },
        secondaryLabel = {
            Text(text = getScheduledText(scheduledTrip))
        }
    )
}

@Preview
@Composable
private fun WatchStartNavigationChipPreviewSelected() {
    WatchStartNavigationChip(
        isSelected = true,
        isNavigation = true,
        secondaryEnabled = true,
        onSelect = {},
        onStart = {}
    )
}

@Preview
@Composable
private fun WatchStartNavigationChipPreview() {
    WatchStartNavigationChip(
        isSelected = false,
        isNavigation = false,
        secondaryEnabled = true,
        onSelect = {},
        onStart = {}
    )
}

@Preview
@Composable
private fun WatchStartNavigationChipPreviewSplit() {
    WatchStartNavigationChip(
        isSelected = true,
        isNavigation = false,
        secondaryEnabled = true,
        onSelect = {},
        onStart = {}
    )
}

@Preview
@Composable
private fun WatchStartNavigationChipPreviewDisabled() {
    WatchStartNavigationChip(
        isSelected = true,
        isNavigation = false,
        secondaryEnabled = false,
        onSelect = {},
        onStart = {}
    )
}