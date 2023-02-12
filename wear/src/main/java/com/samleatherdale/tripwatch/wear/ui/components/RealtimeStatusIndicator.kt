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
import androidx.wear.compose.material.Icon
import com.samleatherdale.tripwatch.common.icons.CloudOff

@Composable
fun RealtimeStatusIndicator(
    color: Color,
    isError: Boolean,
    isRealtime: Boolean = true,
) {
    val modifier = Modifier
        .padding(end = 4.dp)
        .size(8.dp)
    if (isError) {
        Icon(
            modifier = Modifier
                .padding(top = 2.dp, end = 2.dp)
                .size(14.dp), imageVector = CloudOff, contentDescription = "No realtime data"
        )
    } else if (isRealtime) {
        Box(
            modifier = modifier
                .background(color)
                .border(
                    color = Color.White,
                    shape = RectangleShape,
                    width = 1.dp
                )
        )
    } else {
        // Show a placeholder to take up the same space
        Box(
            modifier = modifier
        )
    }
}