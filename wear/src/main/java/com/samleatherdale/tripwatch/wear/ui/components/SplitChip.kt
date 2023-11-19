package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.myiconpack.ChevronRight
import com.samleatherdale.tripwatch.common.theme.leftBorder
import com.samleatherdale.tripwatch.wear.ui.theme.AppThemeBg

object SplitChipDefaults {
    val height = 52.dp
    val secondaryWidth = 32.dp
    val secondaryControlSpacing = 4.dp
    val contentPadding = PaddingValues(start = 14.dp, end = 0.dp, top = 6.dp, bottom = 6.dp)
}

@Composable
fun SplitChip(
    modifier: Modifier = Modifier,
    label: @Composable RowScope.() -> Unit,
    icon: @Composable (RowScope.() -> Unit)? = null,
    onClick: () -> Unit,
    onClickSecondary: () -> Unit,
    secondaryControl: @Composable (RowScope.() -> Unit)?,
    secondaryLabel: @Composable (RowScope.() -> Unit)? = null,
    secondaryWidth: Dp = SplitChipDefaults.secondaryWidth,
    colors: SplitToggleChipColors = ToggleChipDefaults.splitToggleChipColors(),
    enabled: Boolean = true,
    secondaryEnabled: Boolean = enabled,
    contentPadding: PaddingValues = SplitChipDefaults.contentPadding,
    shape: Shape = MaterialTheme.shapes.small,
    border: ChipBorder = ChipDefaults.chipBorder(),
) {
    val checkedAppearance = false
    val borderStroke = border.borderStroke(enabled = enabled).value
    val primaryModifier = modifier
        .defaultMinSize(minHeight = ChipDefaults.Height)
        .height(IntrinsicSize.Min)
        .width(IntrinsicSize.Max)
        .clip(shape = shape)
        .background(colors.backgroundColor(enabled = enabled).value)
    Box(
        modifier = primaryModifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxHeight()
        ) {
            Row(
                modifier = Modifier
                    .clickable(
                        enabled = enabled,
                        onClick = onClick,
                    )
                    .fillMaxHeight()
                    .padding(
                        start = contentPadding
                            .calculateStartPadding(LocalLayoutDirection.current),
                        end = 0.dp,
                        top = contentPadding.calculateTopPadding(),
                        bottom = contentPadding.calculateBottomPadding()
                    )
                    .weight(1.0f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (icon != null) {
                    CompositionLocalProvider(
                        LocalContentColor provides colors.contentColor(enabled = true).value,
                    ) {
                        Row(modifier = Modifier.padding(end = 6.dp)) {
                            icon()
                        }
                    }
                }
                Labels(
                    contentColor = colors.contentColor(enabled = true).value,
                    label = label,
                    secondaryLabel = secondaryLabel,
                )
                Spacer(
                    modifier = Modifier
                        .size(SplitChipDefaults.secondaryControlSpacing)
                )
            }
            var secondaryModifier = Modifier.clickable(
                enabled = secondaryEnabled,
                onClick = onClickSecondary,
            )
            val splitBackgroundOverlayColor = colors.splitBackgroundOverlay(
                enabled = secondaryEnabled,
                checked = checkedAppearance,
            ).value
            secondaryModifier = secondaryModifier
                .fillMaxHeight()
                .background(splitBackgroundOverlayColor.takeIf { secondaryEnabled }
                    ?: MaterialTheme.colors.surface)
                .drawWithContent {
                    drawContent()
//                    drawRect(color = splitBackgroundOverlayColor)
                }
                .align(Alignment.CenterVertically)
                .wrapContentHeight(align = Alignment.CenterVertically)
                .wrapContentWidth(align = Alignment.End)
            if (borderStroke != null) {
                secondaryModifier = secondaryModifier.leftBorder(
                    strokeWidth = borderStroke.width,
                    brush = borderStroke.brush,
                )
            }

            secondaryModifier = (if (secondaryWidth != Dp.Unspecified) {
                secondaryModifier.width(secondaryWidth)
            } else {
                secondaryModifier.weight(1.0f)
            }).padding(
                start = 0.dp,
                end = contentPadding
                    .calculateEndPadding(
                        layoutDirection = LocalLayoutDirection.current
                    ),
                top = contentPadding.calculateTopPadding(),
                bottom = contentPadding.calculateBottomPadding()
            )
            if (secondaryControl != null) {
                Box(
                    modifier = secondaryModifier,
                    contentAlignment = Alignment.Center
                ) {
                    CompositionLocalProvider(
                        LocalContentColor provides
                                colors.toggleControlColor(
                                    enabled = secondaryEnabled,
                                    checked = checkedAppearance
                                ).value,
                        LocalContentAlpha provides
                                colors.toggleControlColor(
                                    enabled = secondaryEnabled,
                                    checked = checkedAppearance
                                ).value.alpha,
                    ) {
                        this@Row.secondaryControl()
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.Labels(
    contentColor: Color,
    label: @Composable RowScope.() -> Unit,
    secondaryLabel: @Composable (RowScope.() -> Unit)?
) {
    Column(modifier = Modifier.weight(1.0f)) {
        Row {
            CompositionLocalProvider(
                LocalContentColor provides
                        contentColor,
                LocalTextStyle provides MaterialTheme.typography.button,
                LocalContentAlpha provides
                        contentColor.alpha,
            ) {
                label()
            }
        }
        if (secondaryLabel != null) {
            Row {
                CompositionLocalProvider(
                    LocalContentColor provides
                            contentColor,
                    LocalTextStyle provides MaterialTheme.typography.caption2,
                    LocalContentAlpha provides
                            contentColor.alpha,
                ) {
                    secondaryLabel()
                }
            }
        }
    }
}

@Preview
@Composable
private fun SplitChipPreview() {
    AppThemeBg(
        modifier = Modifier.width(200.dp)
    ) {
        SplitChip(
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Preview") },
            onClick = { },
            onClickSecondary = { },
            secondaryControl = {
                Icon(imageVector = ChevronRight, contentDescription = "Details")
            },
        )
    }
}
