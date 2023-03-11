package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import com.samleatherdale.tripwatch.wear.ui.activity.AmbientState
import kotlin.random.Random

/**
 * Number of pixels to offset the content rendered in the display to prevent screen burn-in.
 */
const val BURN_IN_OFFSET_PX = 10

/**
 * If the screen requires burn-in protection, items must be shifted around periodically
 * in ambient mode. To ensure that content isn't shifted off the screen, avoid placing
 * content within 10 pixels of the edge of the screen.
 *
 * Activities should also avoid solid white areas to prevent pixel burn-in. Both of
 * these requirements only apply in ambient mode, and only when
 * [AmbientState.Ambient.doBurnInProtection] is set to true.
 * @see <a href="https://github.com/android/wear-os-samples/blob/main/AlwaysOnKotlin/compose/src/main/java/com/example/android/wearable/wear/alwayson/AlwaysOnScreen.kt">AlwaysOnKotlin</a>
 */
fun Modifier.burnInTranslation(
    ambientState: AmbientState,
): Modifier = composed {
    val translationX = rememberBurnInTranslation(ambientState)
    val translationY = rememberBurnInTranslation(ambientState)

    this
        .graphicsLayer {
            this.translationX = translationX
            this.translationY = translationY
        }
}

@Composable
private fun rememberBurnInTranslation(
    ambientState: AmbientState,
): Float =
    remember(
        ambientState,
        if (ambientState is AmbientState.Ambient) ambientState.ambientUpdateTimestamp else null
    ) {
        when (ambientState) {
            AmbientState.Interactive -> 0f
            is AmbientState.Ambient -> if (ambientState.doBurnInProtection) {
                Random.nextInt(-BURN_IN_OFFSET_PX, BURN_IN_OFFSET_PX + 1).toFloat()
            } else {
                0f
            }
        }
    }