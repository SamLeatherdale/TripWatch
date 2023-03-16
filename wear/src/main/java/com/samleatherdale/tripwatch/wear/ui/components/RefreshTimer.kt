package com.samleatherdale.tripwatch.wear.ui.components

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.CircularProgressIndicator
import androidx.wear.compose.material.MaterialTheme
import com.google.android.horologist.composables.ExperimentalHorologistComposablesApi
import com.google.android.horologist.composables.ProgressIndicatorSegment
import com.google.android.horologist.composables.SquareSegmentedProgressIndicator
import java.time.Duration
import java.time.LocalDateTime

@OptIn(ExperimentalHorologistComposablesApi::class)
@Composable
fun RefreshTimer(
    lastRefresh: LocalDateTime?,
    elapsed: Long,
    durationMillis: Long,
    isLoading: Boolean,
    modifier: Modifier? = Modifier,
    content: (@Composable () -> Unit)? = null
) {
    // We could already be part way to the next load

    val animatedPercentage = remember(lastRefresh) {
        Animatable(initialValue = 0f)
    }
    val isRound = LocalContext.current.resources.configuration.isScreenRound
    LaunchedEffect(lastRefresh) {
        val remaining = (durationMillis - elapsed).coerceAtLeast(0).toInt()
        val target = elapsed / durationMillis.toFloat()
        animatedPercentage.snapTo(targetValue = target)
        animatedPercentage.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = remaining,
                easing = LinearEasing
            )
        )
    }

    BoxWithConstraints(
        modifier = (modifier ?: Modifier.fillMaxSize())
            .background(MaterialTheme.colors.background)
    ) {
        if (content != null) {
            content()
        }
        if (isLoading && isRound) {
            // Show indeterminate
            CircularProgressIndicator(
                modifier = Modifier.fillMaxSize(),
                strokeWidth = 4.dp,
                indicatorColor = MaterialTheme.colors.primary,
                trackColor = Color.Unspecified
            )
        } else if (isRound) {
            CircularProgressIndicator(
                progress = animatedPercentage.value,
                modifier = Modifier.fillMaxSize(),
                strokeWidth = 4.dp,
                indicatorColor = MaterialTheme.colors.primary,
            )
        } else {
            SquareSegmentedProgressIndicator(
                progress = if (!isLoading) animatedPercentage.value else 1f,
                trackSegments = listOf(
                    ProgressIndicatorSegment(
                        weight = 1f,
                        indicatorColor = MaterialTheme.colors.primary,
                    )
                )
            )
        }
    }
}