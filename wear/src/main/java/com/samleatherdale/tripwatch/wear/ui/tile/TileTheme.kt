package com.samleatherdale.tripwatch.wear.ui.tile

import android.content.Context
import androidx.wear.protolayout.ColorBuilders
import com.google.android.horologist.compose.tools.buildDeviceParameters

internal const val surface = 0xFF303133.toInt()
internal val surfaceProp = ColorBuilders.ColorProp.Builder(surface).build()
internal const val onSurface = 0xFFFAFAFA.toInt()
internal val onSurfaceProp = ColorBuilders.ColorProp.Builder(onSurface).build()
internal fun Context.deviceParams() = buildDeviceParameters(resources)