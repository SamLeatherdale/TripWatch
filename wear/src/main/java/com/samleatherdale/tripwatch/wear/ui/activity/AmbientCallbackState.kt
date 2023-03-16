package com.samleatherdale.tripwatch.wear.ui.activity

import android.os.Bundle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.wear.ambient.AmbientModeSupport
import java.time.Clock
import java.time.Instant

/**
 * A description of the current ambient state of the app.
 */
sealed interface AmbientState {
    /**
     * The app is interactive.
     */
    object Interactive : AmbientState

    /**
     * The app is in ambient mode, with the given parameters.
     */
    data class Ambient(
        /**
         * If the display is low-bit in ambient mode. i.e. it requires anti-aliased fonts.
         */
        val isLowBitAmbient: Boolean,

        /**
         * If the display requires burn-in protection in ambient mode, rendered pixels need to be
         * intermittently offset to avoid screen burn-in.
         */
        val doBurnInProtection: Boolean,
        val ambientUpdateTimestamp: Instant = Instant.now(clock)
    ) : AmbientState
}

internal var clock: Clock = Clock.systemDefaultZone()

/**
 * @see <a href="https://github.com/android/wear-os-samples/blob/main/AlwaysOnKotlin/compose/src/main/java/com/example/android/wearable/wear/alwayson/AmbientState.kt">AlwaysOnKotlin</a>
 */
class AmbientCallbackState(
    val onEnterAmbient: (state: AmbientState.Ambient) -> Unit,
    val onExitAmbient: (state: AmbientState.Interactive) -> Unit
) : AmbientModeSupport.AmbientCallback() {

    /**
     * The current [AmbientState].
     */
    var ambientState by mutableStateOf<AmbientState>(AmbientState.Interactive)

    /**
     * Prepares the UI for ambient mode.
     */
    override fun onEnterAmbient(ambientDetails: Bundle) {
        super.onEnterAmbient(ambientDetails)
        val isLowBitAmbient = ambientDetails.getBoolean(
            AmbientModeSupport.EXTRA_LOWBIT_AMBIENT,
            false
        )
        val doBurnInProtection = ambientDetails.getBoolean(
            AmbientModeSupport.EXTRA_BURN_IN_PROTECTION,
            false
        )

        val state = AmbientState.Ambient(
            isLowBitAmbient = isLowBitAmbient,
            doBurnInProtection = doBurnInProtection
        )
        ambientState = state
        onEnterAmbient(state)
    }

    /**
     * Updates the display in ambient mode on the standard interval.
     */
    override fun onUpdateAmbient() {
        super.onUpdateAmbient()
        val currentState = ambientState
        ambientState = if (currentState is AmbientState.Ambient) currentState.copy(
            ambientUpdateTimestamp = Instant.now(
                clock
            )
        ) else currentState
    }

    /**
     * Restores the UI to active (non-ambient) mode.
     */
    override fun onExitAmbient() {
        super.onExitAmbient()
        val state = AmbientState.Interactive
        ambientState = state
        onExitAmbient(state)
    }
}
