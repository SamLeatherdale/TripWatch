package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.wear.compose.material.Text
import com.google.firebase.crashlytics.CustomKeysAndValues
import com.google.firebase.crashlytics.ktx.crashlytics
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.delay

@Composable
fun AutoscrollText(
    modifier: Modifier = Modifier,
    route: String,
    text: String,
    maxLines: Int = 1
) {
    val autoscroll = AutoscrollProps.autoScrollState(route)
    Text(
        modifier = modifier
            .horizontalScroll(
                state = autoscroll.state,
                enabled = false
            ),
        text = text,
        maxLines = maxLines
    )
}

data class AutoscrollProps(
    val state: ScrollState,
    val flingBehavior: FlingBehavior
) {
    companion object {
        @Composable
        fun autoScrollState(route: String): AutoscrollProps {
            val state = rememberScrollState()
            val flingKey = remember { mutableStateOf(1) }
            val flingDirection = remember { mutableStateOf(0f) }
            val flingBehavior = object : FlingBehavior {
                override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
                    flingKey.value = flingKey.value + 1
                    flingDirection.value = initialVelocity
                    return initialVelocity
                }
            }
            LaunchedEffect(route) {
                state.scrollTo(0)
            }
            LaunchedEffect(route, flingKey.value) {
                val speed = 15
                val delayMs = 1000
                val duration = (state.maxValue * speed) + delayMs * 2
                val target = state.maxValue * 1f
                try {
                    if (flingDirection.value != 0f) {
                        if (flingDirection.value > 0f) {
                            state.animateScrollTo(
                                state.maxValue,
                                animationSpec = tween((state.maxValue - state.value) * speed)
                            )
                            delay(delayMs.toLong())
                        }
                        state.animateScrollTo(0, animationSpec = tween(state.value * speed))
                        delay(delayMs.toLong())
                    }
                    state.animateScrollTo(
                        value = state.maxValue,
                        animationSpec = infiniteRepeatable(
                            repeatMode = RepeatMode.Reverse,
                            animation = keyframes {
                                durationMillis = duration
                                0f at delayMs
                                target at (duration - delayMs) with LinearEasing
                            },
                        )
                    )
                } catch (e: RuntimeException) {
                    Firebase.crashlytics.setCustomKeys(
                        CustomKeysAndValues.Builder()
                            .putInt("value", state.value)
                            .putInt("maxValue", state.maxValue)
                            .putInt("duration", duration)
                            .build()
                    )
                    Firebase.crashlytics.recordException(e)
                }
            }
            return AutoscrollProps(
                state = state,
                flingBehavior = flingBehavior
            )
        }
    }
}