package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.icons.Visibility
import com.samleatherdale.tripwatch.common.icons.VisibilityOff
import com.samleatherdale.tripwatch.common.theme.Green500
import com.samleatherdale.tripwatch.wear.ui.theme.AppThemeBg

@Composable
fun SelectClearTripChip(
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val text = "Watch trip".takeUnless { isSelected } ?: "Unwatch trip"
    Chip(
        modifier = Modifier.fillMaxWidth(),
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


@Preview
@Composable
private fun SelectTripPreview() {
    AppThemeBg(
        modifier = Modifier.width(200.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SelectClearTripChip(isSelected = true) {}
            SelectClearTripChip(isSelected = false) {}
        }
    }
}

