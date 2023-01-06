package com.samleatherdale.trainwatch.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.samleatherdale.trainwatch.model.TransportMode
import com.samleatherdale.trainwatch.model.TripPlannerTransportation
import com.samleatherdale.trainwatch.presentation.theme.*

@Composable
fun LineIcon(transport: TripPlannerTransportation) {
    LineIconCustom(color = getLineColor(transport), text = transport.resolveName())
}

@Composable
fun LineIconCustom(
    color: Color,
    text: String
) {
    Row(
        modifier = Modifier
            .background(
                color = color,
                shape = CircleShape
            )
            .border(
                width = 1.dp, color = Color.White, shape = CircleShape
            )
            .height(18.dp)
            .widthIn(min = 18.dp)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(
            lineHeight = 10.sp,
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Preview(device = Devices.WEAR_OS_LARGE_ROUND, showSystemUi = true)
@Composable
fun LineItemPreview() {
    CenterColumn {
        TransportMode.values().forEach { _ ->
            CenterRow {
                val items = TransportMode.values()
                items.shuffle()
                items.forEach {
                    LineIconCustom(
                        color = productColors[it] ?: MaterialTheme.colors.surface,
                        text = it.name.substring(0, 1)
                    )
                }
            }
        }
    }
}