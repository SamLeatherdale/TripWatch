package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Used to add padding to the bottom of a scrollable list,
 * to prevent text from getting cut off and being unreadable.
 */
@Composable
fun ScrollPadding() {
    Box(
        modifier = Modifier.height(12.dp)
    )
}