package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp

@Composable
fun RealtimeStatusIndicator(
    color: Color,
    visible: Boolean = true
) {
    var modifier = Modifier
        .padding(end = 4.dp)
        .size(8.dp)
    if (visible) {
        modifier = modifier
            .background(color)
            .border(
                color = Color.White,
                shape = RectangleShape,
                width = 1.dp
            )
    }
    Box(
        modifier = modifier
    )
}