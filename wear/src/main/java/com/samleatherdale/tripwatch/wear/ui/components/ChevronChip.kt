package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.wear.R
import androidx.wear.compose.material.*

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
        label = stringResource(
            if (isPrev) R.string.trip_list_load_past else R.string.trip_list_load_next
        ),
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

@Preview
@Composable
private fun GetMoreChipPreview() {
    Column {
        GetMoreChip(isTop = true, isPrev = true, isLoading = false) {}
        GetMoreChip(isTop = false, isPrev = false, isLoading = false) {}
        GetMoreChip(isTop = false, isPrev = false, isLoading = true) {}
    }
}