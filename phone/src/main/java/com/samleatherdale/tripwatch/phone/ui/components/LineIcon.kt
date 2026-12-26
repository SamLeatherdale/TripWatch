package com.samleatherdale.tripwatch.phone.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.samleatherdale.tripwatch.phone.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.TripPlannerTransportation
import com.samleatherdale.tripwatch.common.model.getTransportMode
import com.samleatherdale.tripwatch.common.myiconpack.PinLocation
import com.samleatherdale.tripwatch.phone.ui.theme.getLineColor

@Composable
fun TransportIcon(transport: TripPlannerTransportation, letterOnly: Boolean = false) {
    val mode = getTransportMode(transport)
    val text = transport.getTransportText(letterOnly)
    TransportIcon(
        color = getLineColor(transport),
        text = if (letterOnly) text.substring(0, 1) else text,
        mode = mode
    )
}

@Composable
fun StopIcon(mode: TransportMode?) {
    if (mode != null) {
        TransportIcon(mode = mode)
    } else {
        Icon(
            modifier = Modifier.size(18.dp),
            imageVector = PinLocation,
            contentDescription = stringResource(R.string.cd_stop)
        )
    }
}

@Composable
fun TransportIcon(mode: TransportMode) {
    Image(
        painter = painterResource(id = mode.drawable),
        contentDescription = stringResource(mode.labelRes),
        modifier = Modifier.size(18.dp)//.padding(1.dp)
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
        val icon = mode?.icon
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = Color.White,
                modifier = Modifier.size(11.dp)
            )
        } else {
            Text(
                lineHeight = 10.sp,
                text = text,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 6.sp,
                    maxFontSize = 10.sp,
                    stepSize = 0.5.sp
                )
            )
        }
    }
}

@Preview
@Composable
private fun TransportIconPreview() {
    CenterColumn {
        TransportMode.entries.forEach { _ ->
            CenterRow {
                val items = TransportMode.entries.toTypedArray()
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

@Preview(showBackground = true, backgroundColor = 0xff000000, fontScale = 1.5f, group = "AutoSize")
@Composable
private fun BadgeAutoSizeLargeFontPreview() {
    CenterRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        listOf("T1", "B1", "N100", "P16").forEach { label ->
            TransportIcon(
                color = TransportMode.TRAIN.color,
                text = label
            )
        }
    }
}
