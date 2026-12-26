package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLocaleList
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.text.style.TextAlign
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
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview
import com.samleatherdale.tripwatch.wear.ui.theme.getLineColor

private val fontSize = 10.sp
private val lineHeight = 10.sp
private val fontWeight = FontWeight.Bold
private val paddingValues = PaddingValues(horizontal = 4.dp, vertical = 2.dp)

@Composable
fun TransportIcon(
    transport: TripPlannerTransportation,
    letterOnly: Boolean = false,
    isAmbient: Boolean = false
) {
    val mode = getTransportMode(transport)
    val text = transport.getTransportText(letterOnly = letterOnly)
    TransportIcon(
        color = if (isAmbient) MaterialTheme.colors.background else getLineColor(transport),
        text = if (letterOnly) text.substring(0, 1) else text,
        mode = mode
    )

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
fun PlatformIconWithDetail(
    platform: String,
    detail: String
) {
    CenterRow(
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
    ) {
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
            BasicText(
                text = text,
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 6.sp,
                    maxFontSize = fontSize,
                    stepSize = 0.5.sp
                ),
                style = TextStyle(
                    lineHeight = lineHeight,
                    fontSize = fontSize,
                    fontWeight = fontWeight,
                    color = Color.White
                )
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
    Text(
        modifier = Modifier,
        text = buildAnnotatedString {
            appendInlineContent("[icon]")
            append(text)
        },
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
    val text = transport.getTransportText(letterOnly)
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
            annotations = listOf(),
            density = LocalDensity.current,
            fontFamilyResolver = createFontFamilyResolver(LocalContext.current),
            placeholders = listOf(),
            softWrap = false,
            defaultLocaleList = LocalLocaleList.current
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

@WearPreview
@Composable
private fun TransportIconPreview() {
    CenterColumn {
        TransportMode.entries.forEach { _ ->
            CenterRow {
                val items = TransportMode.entries.toTypedArray()
                items.shuffle()
                items.forEach {
                    TransportIcon(mode = it)
                }
            }
        }
    }
}

@WearPreview
@Composable
private fun AnnotatedStringPreview() {
    CenterColumn {
        (1..5)
            .asSequence()
            .map { "M".repeat(it) }
            .forEach { text ->
                Text(
                    text = buildAnnotatedString {
                        appendInlineContent("[icon]")
                    },
                    inlineContent = mapOf(
                        "[icon]" to InlineTextContent(placeholder = getTransportIconPlaceholder(text)) {
                            TransportIcon(color = trainColor, text = text)
                        }
                    )
                )
            }
    }
}

@Preview(
    device = "id:wearos_small_round",
    backgroundColor = 0xff000000,
    showBackground = true,
    fontScale = 1.5f,
    group = "AutoSize"
)
@Composable
private fun BadgeAutoSizeLargeFontPreview() {
    CenterColumn {
        CenterRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TransportIcon(color = trainColor, text = "T1")
            TransportIcon(color = trainColor, text = "M1")
            TransportIcon(color = trainColor, text = "N100")
            PlatformIcon(text = "P16")
        }
    }
}

