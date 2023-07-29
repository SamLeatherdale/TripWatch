package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.icons.ChevronRight

@Composable
fun ChevronChip(
    modifier: Modifier = Modifier,
    label: @Composable RowScope.() -> Unit,
    icon: @Composable (RowScope.() -> Unit)? = null,
    onClick: () -> Unit,
    secondaryLabel: @Composable (RowScope.() -> Unit)? = null,
    color: Color = MaterialTheme.colors.primary,
    contentPadding: PaddingValues = SplitChipDefaults.contentPadding,
    shape: Shape = MaterialTheme.shapes.small,
    border: ChipBorder = ChipDefaults.chipBorder(),
) {
    SplitChip(
        modifier = modifier,
        label = label,
        icon = icon,
        secondaryLabel = secondaryLabel,
        onClick = onClick,
        onClickSecondary = onClick,
        colors = ToggleChipDefaults.splitToggleChipColors(
            backgroundColor = color,
            contentColor = contentColorFor(backgroundColor = color),
            secondaryContentColor = contentColorFor(backgroundColor = color),
            splitBackgroundOverlayColor = color
        ),
        secondaryWidth = 24.dp,
        secondaryControl = {
            Icon(
                modifier = Modifier.size(24.dp),
                imageVector = ChevronRight,
                contentDescription = "More"
            )
        },
        contentPadding = contentPadding,
        shape = shape,
        border = border,
    )
}