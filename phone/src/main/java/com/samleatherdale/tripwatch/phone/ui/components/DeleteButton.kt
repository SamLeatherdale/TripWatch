package com.samleatherdale.tripwatch.phone.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun DeleteButton(
    onClick: () -> Unit,
) {
    FilledIconButton(
        onClick = onClick,
        colors = IconButtonDefaults.filledIconButtonColors(MaterialTheme.colorScheme.error)
    ) {
        Icon(
            imageVector = Icons.Default.Delete,
            contentDescription = "Delete",
        )
    }
}