package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.TripPlannerTransportation
import com.samleatherdale.tripwatch.common.model.getTransportMode
import com.samleatherdale.tripwatch.common.theme.trainColor
import com.samleatherdale.tripwatch.common.util.pixelsToSp
import com.samleatherdale.tripwatch.wear.ui.theme.getLineColor

val fontSize = 10.sp
val lineHeight = 10.sp
val fontWeight = FontWeight.Bold
val paddingValues = PaddingValues(horizontal = 4.dp, vertical = 2.dp)

@Composable
fun TransportIcon(
    transport: TripPlannerTransportation,
    letterOnly: Boolean = false,
    isAmbient: Boolean = false
) {
    val mode = getTransportMode(transport)
    val text = getTransportText(transport = transport, mode = mode, letterOnly = letterOnly)
    if (mode != null && letterOnly) {
        TransportIcon(mode = mode)
    } else {
        TransportIcon(
            color = if (isAmbient) MaterialTheme.colors.background else getLineColor(transport),
            text = if (letterOnly) text.substring(0, 1) else text,
            mode = mode
        )
    }

}

@Composable
fun TransportIcon(mode: TransportMode) {
    Image(
        painter = painterResource(id = mode.drawable),
        contentDescription = mode.niceName,
        modifier = Modifier.size(18.dp)//.padding(1.dp)
    )
}

@Composable
fun PlatformIconWithDetail(
    platform: String,
    detail: String
) {
    CenterRow {
        if (detail.isNotEmpty()) {
            Text(detail)
        }
        if (platform.isNotEmpty()) {
            PlatformIcon(platform)
        }
    }
}

@Composable
fun PlatformIcon(
    text: String,
    color: Color = Color.Transparent,
) {
    TransportIcon(
        color = color,
        text = text,
        shape = RectangleShape
    )
}

@Composable
fun TransportIcon(
    color: Color,
    text: String,
    mode: TransportMode? = null,
    shape: Shape = CircleShape,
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
                modifier = Modifier.size(11.dp)
            )
        } else {
            Text(
                lineHeight = lineHeight,
                text = text,
                fontSize = fontSize,
                fontWeight = fontWeight,
                color = Color.White
            )
        }
    }
}

@Composable
fun TransportIconRow(
    modes: List<TransportMode>,
    alignment: Alignment.Horizontal = Alignment.CenterHorizontally
) {
    CenterRow(
        modifier = Modifier.padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(
            space = 4.dp,
            alignment = alignment
        )
    ) {
        modes.forEach {
            TransportIcon(mode = it)
        }
    }
}

@Composable
fun AnnotatedTransportIcon(transport: TripPlannerTransportation, text: String, maxLines: Int = 1) {
    val annotated = AnnotatedString.Builder()
    annotated.appendInlineContent("[icon]")
    annotated.append(
        text
    )
    Text(
        modifier = Modifier,
        text = annotated.toAnnotatedString(),
        textAlign = TextAlign.Center,
        maxLines = maxLines,
        inlineContent = mapOf(
            "[icon]" to InlineTextContent(
                placeholder = getTransportIconPlaceholder(
                    transport = transport,
                    padding = 8
                )
            ) {
                TransportIcon(transport = transport)
            }
        )
    )
}

@Composable
fun getTransportIconPlaceholder(
    transport: TripPlannerTransportation,
    letterOnly: Boolean = false,
    padding: Int = 0
): Placeholder {
    val text = getTransportText(transport, getTransportMode(transport), letterOnly)
    return getTransportIconPlaceholder(text = text, padding = padding)
}

@Composable
/**
 * @see <a href="https://medium.com/@banmarkovic/autosize-textfield-in-android-jetpack-compose-7d2a601636f5">Auto-size TextField</a>
 */
private fun getTransportIconPlaceholder(text: String, padding: Int = 0): Placeholder {
    val calculateIntrinsics = @Composable {
        ParagraphIntrinsics(
            text = text,
            style = TextStyle(
                fontSize = fontSize,
                fontWeight = fontWeight,
                lineHeight = lineHeight,
            ),
            density = LocalDensity.current,
            fontFamilyResolver = createFontFamilyResolver(LocalContext.current)
        )
    }

    val intrinsics = calculateIntrinsics()
    val pixels = (intrinsics.maxIntrinsicWidth + padding)
    val intrinsicPadding =
        paddingValues.calculateLeftPadding(LayoutDirection.Ltr) + paddingValues.calculateRightPadding(
            LayoutDirection.Ltr
        )
    return Placeholder(
        width = (pixels.pixelsToSp(LocalContext.current) + intrinsicPadding.value).sp,
        height = 18.sp,
        placeholderVerticalAlign = PlaceholderVerticalAlign.Center
    )
}

private fun getTransportText(
    transport: TripPlannerTransportation,
    mode: TransportMode?,
    letterOnly: Boolean
): String {
    return if (letterOnly && mode != null) mode.letter else transport.getLineName()
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun TransportIconPreview() {
    CenterColumn {
        TransportMode.values().forEach { _ ->
            CenterRow {
                val items = TransportMode.values()
                items.shuffle()
                items.forEach {
                    TransportIcon(mode = it)
                }
            }
        }
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun AnnotatedStringPreview() {
    CenterColumn {
        for (i in 1..5) {
            val annotatedString = AnnotatedString.Builder()
            annotatedString.appendInlineContent("[icon]")
            val text = "M".repeat(i)

            Text(
                text = annotatedString.toAnnotatedString(),
                inlineContent = mapOf(
                    "[icon]" to InlineTextContent(placeholder = getTransportIconPlaceholder(text)) {
                        TransportIcon(color = trainColor, text = text)
                    }
                )
            )
        }
    }
}

