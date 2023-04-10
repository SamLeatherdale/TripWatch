package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp

@Composable
fun HorizontalDivider() {
    Divider(
        modifier = Modifier
            .padding(vertical = 4.dp)
            .fillMaxWidth()
            .height(1.dp)
    )
}

@Composable
fun VerticalDivider() {
    Divider(
        modifier = Modifier
            .width(1.dp)
            .fillMaxHeight()
    )
}

@Composable
private fun Divider(
    modifier: Modifier,
) {
    Box(
        modifier = modifier
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.5F),
                shape = RectangleShape
            )
    )
}