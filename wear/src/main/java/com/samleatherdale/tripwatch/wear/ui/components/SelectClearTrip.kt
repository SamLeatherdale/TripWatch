package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.icons.Directions
import com.samleatherdale.tripwatch.common.icons.DirectionsOff
import com.samleatherdale.tripwatch.common.icons.Visibility
import com.samleatherdale.tripwatch.common.icons.VisibilityOff
import com.samleatherdale.tripwatch.common.theme.Green500
import com.samleatherdale.tripwatch.common.util.then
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
                    imageVector = (isSelected then VisibilityOff) ?: Visibility,
                    contentDescription = "Select"
                )
                Text(
                    fontStyle = textStyle,
                    text = (isSelected then "Unwatch") ?: "Watch"
                )
            }
        },
        secondaryControl = {
            CenterColumn {
                Icon(
                    modifier = iconModifier,
                    imageVector = (isNavigation then DirectionsOff) ?: Directions,
                    contentDescription = "Start"
                )
                Text(
                    fontStyle = textStyle,
                    text = (isNavigation then "Stop") ?: "Start"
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
    modifier: Modifier = Modifier,
    isPrev: Boolean,
    onClick: () -> Unit
) {
    CompactChip(
        modifier = modifier,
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

@Preview
@Composable
private fun WatchStartNavigationChipPreviewSelected() {
    WatchStartNavigationChip(
        isSelected = true,
        isNavigation = true,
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
        onSelect = {},
        onStart = {}
    )
}