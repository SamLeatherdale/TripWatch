package com.samleatherdale.tripwatch.wear.ui.tile

import androidx.compose.ui.graphics.toArgb
import androidx.wear.protolayout.ColorBuilders
import androidx.wear.protolayout.material3.ButtonColors
import androidx.wear.protolayout.material3.ColorScheme
import androidx.wear.protolayout.types.LayoutColor
import com.samleatherdale.tripwatch.common.theme.Green500
import com.samleatherdale.tripwatch.common.theme.trainColor

internal val primary = trainColor.toArgb()
internal const val onPrimary = 0xFF000000.toInt()
internal const val surface = 0xFF303133.toInt()
internal const val onSurface = 0xFFFFFFFF.toInt()
internal val primaryProp = ColorBuilders.ColorProp.Builder(primary).build()
internal val surfaceProp = ColorBuilders.ColorProp.Builder(surface).build()
internal val onSurfaceProp = ColorBuilders.ColorProp.Builder(onSurface).build()

internal val primaryLayoutColor = LayoutColor(primary)
internal val onPrimaryLayoutColor = LayoutColor(onPrimary)
internal val surfaceLayoutColor = LayoutColor(surface)
internal val onSurfaceLayoutColor = LayoutColor(onSurface)

internal val tileColorScheme = ColorScheme(
    primary = primaryLayoutColor,
    onPrimary = onPrimaryLayoutColor,
    surfaceContainer = surfaceLayoutColor,
    onSurface = onSurfaceLayoutColor,
)

internal val m3ButtonColors = ButtonColors(
    containerColor = primaryLayoutColor,
    iconColor = onPrimaryLayoutColor,
    labelColor = onPrimaryLayoutColor,
)

internal val m3SelectedButtonColors = ButtonColors(
    containerColor = LayoutColor(Green500.toArgb()),
    iconColor = onSurfaceLayoutColor,
    labelColor = onSurfaceLayoutColor,
)
