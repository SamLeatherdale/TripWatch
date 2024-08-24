package com.samleatherdale.tripwatch.wear.ui.util

import android.content.Context
import android.os.*

fun infiniteVibrate(context: Context): () -> Unit {
    val pattern = longArrayOf(500, 500)
    val vibrationEffect = VibrationEffect.createWaveform(pattern, 0)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibrationManager =
            context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vibrationManager.vibrate(
            CombinedVibration.createParallel(vibrationEffect),
            VibrationAttributes.Builder().setUsage(VibrationAttributes.USAGE_ALARM).build()
        )
        return { vibrationManager.cancel() }
    } else {
        @Suppress("DEPRECATION")
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        vibrator.vibrate(vibrationEffect)
        return { vibrator.cancel() }
    }

}