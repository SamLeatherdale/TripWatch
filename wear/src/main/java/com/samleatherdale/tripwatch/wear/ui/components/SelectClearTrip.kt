package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.theme.FgBgColor
import com.samleatherdale.tripwatch.common.theme.Green500

@Composable
fun SelectTripChip(
    onSelectTrip: () -> Unit
) {
    CompactChip(
        onClick = onSelectTrip,
        colors = ChipDefaults.chipColors(backgroundColor = Green500),
        icon = {
            Icon(imageVector = Icons.Default.Check, contentDescription = "Select")
        },
        label = {
            Text(text = "Track trip")
        }
    )
}

@Composable
fun ClearTripChip(
    modifier: Modifier = Modifier,
    onClearTrip: () -> Unit
) {
    CompactChip(
        modifier = modifier,
        onClick = onClearTrip,
        colors = ChipDefaults.chipColors(backgroundColor = FgBgColor.VeryLate.bg),
        label = { Text(text = "Clear tracked trip") },
        icon = {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Clear"
            )
        }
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