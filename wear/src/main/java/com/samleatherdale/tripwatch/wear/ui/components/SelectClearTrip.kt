package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.CompactChip
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.Text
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
            Text(text = "Select trip")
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
        label = { Text(text = "Clear selected trip") },
        icon = {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Clear"
            )
        }
    )
}