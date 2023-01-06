package com.samleatherdale.trainwatch.presentation.components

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
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.Text
import com.samleatherdale.trainwatch.materialicons.Walk
import com.samleatherdale.trainwatch.model.TransportMode
import com.samleatherdale.trainwatch.model.TripPlannerTransportation
import com.samleatherdale.trainwatch.presentation.theme.*

@Composable
fun TransportIcon(transport: TripPlannerTransportation, useMode: Boolean = false) {
    val mode = if (useMode) getTransportMode(transport) else null
    val text = mode?.letter ?: transport.resolveName()
    TransportIcon(
        color = getLineColor(transport),
        text = if (useMode) text.substring(0, 1) else text,
        mode = mode
    )
}

@Composable
fun TransportIcon(
    color: Color,
    text: String,
    mode: TransportMode? = null,
    shape: Shape = CircleShape,
    paddingValues: PaddingValues = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
) {
    Row(
        modifier = Modifier
            .background(
                color = color,
                shape = shape
            )
            .border(
                width = 1.dp, color = Color.White, shape = shape
            )
            .height(18.dp)
            .widthIn(min = 18.dp)
            .padding(paddingValues),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (mode == TransportMode.WALK || text == TransportMode.WALK.niceName) {
            Icon(imageVector = Walk, contentDescription = text, modifier = Modifier.size(11.dp))
        } else {
            Text(
                lineHeight = 10.sp,
                text = text,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Preview(device = Devices.WEAR_OS_LARGE_ROUND, showSystemUi = true)
@Composable
fun TransportIconPreview() {
    CenterColumn {
        TransportMode.values().forEach { _ ->
            CenterRow {
                val items = TransportMode.values()
                items.shuffle()
                items.forEach {
                    TransportIcon(
                        color = it.color,
                        mode = it,
                        text = it.letter
                    )
                }
            }
        }
    }
}