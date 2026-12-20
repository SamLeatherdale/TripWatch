package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.wear.compose.material.Text
import com.google.firebase.Firebase
import com.google.firebase.crashlytics.CustomKeysAndValues
import com.google.firebase.crashlytics.crashlytics
import com.samleatherdale.tripwatch.wear.ui.state.LocalRoute
import kotlinx.coroutines.delay

@Composable
fun AutoscrollText(
    modifier: Modifier = Modifier,
    text: String,
    maxLines: Int = 1,
    vertical: Boolean = false,
    textDecoration: TextDecoration? = null
) {
    val autoscroll = AutoscrollProps.autoScrollState(LocalRoute.current)
    Text(
        modifier = if (vertical) {
            modifier.verticalScroll(
                state = autoscroll.state,
                // TODO: Disabled as the clip bounds prevent interacting with content above and below
                enabled = false,
                flingBehavior = null
            )
        } else {
            modifier
                .horizontalScroll(
                    state = autoscroll.state,
                    // TODO: Disabled as the clip bounds prevent interacting with content above and below
                    enabled = false,
                    flingBehavior = null
                )
        },
        text = text,
        maxLines = maxLines,
        textDecoration = textDecoration
    )
}

data class AutoscrollProps(
    val state: ScrollState,
    val flingBehavior: FlingBehavior
) {
    companion object {
        @Composable
        fun autoScrollState(route: Any?): AutoscrollProps {
            val state = rememberScrollState()
            val flingKey = remember { mutableIntStateOf(1) }
            val flingDirection = remember { mutableFloatStateOf(0f) }
            val flingBehavior = object : FlingBehavior {
                override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
                    flingKey.intValue += 1
                    flingDirection.floatValue = initialVelocity
                    return initialVelocity
                }
            }
            LaunchedEffect(route) {
                state.scrollTo(0)
            }
            LaunchedEffect(route, flingKey.intValue) {
                val speed = 15
                val delayMs = 1000
                val duration = (state.maxValue * speed) + delayMs * 2
                val target = state.maxValue * 1f
                try {
                    if (flingDirection.floatValue != 0f) {
                        if (flingDirection.floatValue > 0f) {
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
                                target at (duration - delayMs) using LinearEasing
                            },
                        )
                    )
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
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
