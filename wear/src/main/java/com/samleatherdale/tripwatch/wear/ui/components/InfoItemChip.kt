package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*

data class InfoItem(
    val title: String,
    val icon: ImageVector,
    val body: String? = null,
    val content: (@Composable () -> Unit)? = null
)

@Composable
fun InfoItemChip(
    item: InfoItem,
    onClick: () -> Unit = { }
) {
    Chip(
        modifier = Modifier.fillMaxWidth(),
        colors = ChipDefaults.chipColors(backgroundColor = MaterialTheme.colors.surface),
        onClick = onClick,
        icon = {
            Icon(
                imageVector = item.icon,
                contentDescription = item.icon.name,
                modifier = Modifier.size(24.dp)
            )
        },
        label = {
            Text(text = item.title)
        },
        secondaryLabel = {
            item.content?.invoke() ?: item.body?.let { Text(text = item.body) }
        }
    )
}