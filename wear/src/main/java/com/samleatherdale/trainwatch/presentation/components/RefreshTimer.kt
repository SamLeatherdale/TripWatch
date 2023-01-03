package com.samleatherdale.trainwatch.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.wear.compose.material.CircularProgressIndicator
import androidx.wear.compose.material.MaterialTheme
import java.time.LocalDateTime

@Composable
fun RefreshTimer(lastRefresh: LocalDateTime?) {
    val animatedPercentage = remember(lastRefresh) { Animatable(initialValue = 0f) }
    LaunchedEffect(lastRefresh) {
        animatedPercentage.snapTo(targetValue = 0f)
        animatedPercentage.animateTo(
            targetValue = 1f, animationSpec = tween(
                durationMillis = 30000,
                easing = LinearEasing
            )
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .zIndex(-2f)
            .background(MaterialTheme.colors.background)
    ) {
        CircularProgressIndicator(
            progress = animatedPercentage.value,
            modifier = Modifier.fillMaxSize(),
            strokeWidth = 4.dp
        )
    }
}