package com.samleatherdale.tripwatch.phone.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ButtonRow(
    content: @Composable () -> Unit
) {
    CenterRow(
        modifier = Modifier.Companion.padding(start = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        content()
    }
}