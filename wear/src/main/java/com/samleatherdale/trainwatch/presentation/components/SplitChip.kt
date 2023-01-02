package com.samleatherdale.trainwatch.presentation.components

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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*

val DefaultHeight = 52.dp
val DefaultSecondaryWidth = 32.dp
val ToggleControlSpacing = 4.dp

@Composable
fun SplitChip(
    label: @Composable RowScope.() -> Unit,
    onClick: () -> Unit,
    onClickSecondary: () -> Unit,
    secondaryControl: @Composable BoxScope.() -> Unit,
    modifier: Modifier = Modifier,
    secondaryLabel: @Composable (RowScope.() -> Unit)? = null,
    secondaryWidth: Dp = DefaultSecondaryWidth,
    colors: SplitToggleChipColors = ToggleChipDefaults.splitToggleChipColors(),
    enabled: Boolean = true,
    contentPadding: PaddingValues = ToggleChipDefaults.ContentPadding,
    shape: Shape = MaterialTheme.shapes.small,
) {
    val checkedAppearance = false
    Box(
        modifier = modifier
            .height(DefaultHeight)
            .width(IntrinsicSize.Max)
            .clip(shape = shape)
            .background(colors.backgroundColor(enabled = enabled).value)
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
                Labels(
                    contentColor = colors.contentColor(enabled).value,
                    label = label,
                    secondaryLabel = secondaryLabel,
                )
                Spacer(
                    modifier = Modifier
                        .size(ToggleControlSpacing)
                )
            }
            var secondaryModifier = Modifier.clickable(
                enabled = enabled,
                onClick = onClickSecondary,
            )
            val splitBackgroundOverlayColor = colors.splitBackgroundOverlay(
                enabled = enabled,
                checked = checkedAppearance,
            ).value
            secondaryModifier = secondaryModifier
                .fillMaxHeight()
                .drawWithContent {
                    drawContent()
                    drawRect(color = splitBackgroundOverlayColor)
                }
                .align(Alignment.CenterVertically)
                .width(secondaryWidth)
                .wrapContentHeight(align = Alignment.CenterVertically)
                .wrapContentWidth(align = Alignment.End)
                .padding(
                    start = 0.dp,
                    end = contentPadding
                        .calculateEndPadding(
                            layoutDirection = LocalLayoutDirection.current
                        ),
                    top = contentPadding.calculateTopPadding(),
                    bottom = contentPadding.calculateBottomPadding()
                )
            Box(
                modifier = secondaryModifier,
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides
                            colors.toggleControlColor(
                                enabled = enabled,
                                checked = checkedAppearance
                            ).value,
                    LocalContentAlpha provides
                            colors.toggleControlColor(
                                enabled = enabled,
                                checked = checkedAppearance
                            ).value.alpha,
                ) {
                    secondaryControl()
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
                    LocalTextStyle provides MaterialTheme.typography.caption2,
                ) {
                    secondaryLabel()
                }
            }
        }
    }
}