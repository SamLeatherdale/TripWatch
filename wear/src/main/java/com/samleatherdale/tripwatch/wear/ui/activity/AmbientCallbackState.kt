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
        val doBurnInProtection: Boolean
    ) : AmbientState
}

internal var clock: Clock = Clock.systemDefaultZone()

class AmbientCallbackState : AmbientModeSupport.AmbientCallback() {

    /**
     * A ticker state that increase whenever we get a call to `onUpdateAmbient`
     */
    var ambientUpdateTimestamp by mutableStateOf(Instant.now(clock))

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

        ambientState = AmbientState.Ambient(
            isLowBitAmbient = isLowBitAmbient,
            doBurnInProtection = doBurnInProtection
        )
    }

    /**
     * Updates the display in ambient mode on the standard interval. Since we're using a custom
     * refresh cycle, this method does NOT update the data in the display. Rather, this method
     * simply updates the positioning of the data in the screen to avoid burn-in, if the display
     * requires it.
     */
    override fun onUpdateAmbient() {
        super.onUpdateAmbient()
        ambientUpdateTimestamp = Instant.now(clock)
    }

    /**
     * Restores the UI to active (non-ambient) mode.
     */
    override fun onExitAmbient() {
        super.onExitAmbient()
        ambientState = AmbientState.Interactive
    }
}
