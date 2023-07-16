package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Icon
import com.samleatherdale.tripwatch.common.icons.ChevronRight

@Composable
fun ChevronLabel(
    content: @Composable RowScope.() -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        content()
        Icon(
            imageVector = ChevronRight,
            modifier = Modifier.size(20.dp),
            contentDescription = "More"
        )
    }
}