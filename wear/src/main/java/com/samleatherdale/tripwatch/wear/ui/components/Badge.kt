package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Text

@Composable
fun Badge(
    bgColor: Color = Color.Transparent,
    fgColor: Color = Color.White,
    text: String,
    shape: Shape = CircleShape,
    paddingValues: PaddingValues = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
) {
    Row(
        modifier = Modifier
            .background(
                color = bgColor,
                shape = shape
            )
            .border(
                width = 1.dp, color = fgColor, shape = shape
            )
            .height(18.dp)
            .widthIn(min = 18.dp)
            .padding(paddingValues),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            lineHeight = 10.sp,
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = fgColor
        )
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun BadgePreview() {
    CenterColumn {
        CenterRow {
            Badge(
                bgColor = Color.White,
                fgColor = Color.Black,
                text = "1"
            )
        }
    }
}