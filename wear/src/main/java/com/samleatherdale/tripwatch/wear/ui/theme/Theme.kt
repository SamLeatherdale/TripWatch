package com.samleatherdale.tripwatch.wear.ui.theme

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.wear.compose.material.MaterialTheme

@Composable
fun AppTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colors = colors,
        typography = Typography,
        // For shapes, we generally recommend using the default Material Wear shapes which are
        // optimized for round and non-round devices.
        content = content
    )
}

@Composable
fun AppThemeBg(
    @SuppressLint("ModifierParameter") modifier: Modifier = Modifier.fillMaxSize(),
    content: @Composable () -> Unit
) {
    AppTheme {
        Box(
            modifier = modifier
                .background(MaterialTheme.colors.background)
        ) {
            content()
        }
    }
}