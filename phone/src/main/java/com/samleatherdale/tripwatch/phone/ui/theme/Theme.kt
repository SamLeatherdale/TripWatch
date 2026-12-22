package com.samleatherdale.tripwatch.phone.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowCompat
import com.samleatherdale.tripwatch.common.theme.Orange100
import com.samleatherdale.tripwatch.common.theme.Teal200
import com.samleatherdale.tripwatch.common.theme.trainColor

private val DarkColorScheme = darkColorScheme(
    primary = trainColor,
    primaryContainer = trainColor,
    onPrimary = Color.Black,
    onPrimaryContainer = Color.Black,
    secondary = Teal200,
    tertiary = Orange100
)

private val LightColorScheme = lightColorScheme(
    primary = trainColor,
    primaryContainer = trainColor,
    onPrimary = Color.Black,
    onPrimaryContainer = Color.Black,
    secondary = Teal200,
    tertiary = Orange100

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

val success = Color(0xFFA0D57B)
val onSuccess = Color(0xFF163800)

@Composable
fun TripWatchTheme(
    darkTheme: Boolean? = null,
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = getColorScheme(darkTheme = darkTheme, dynamicColor = dynamicColor)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val useLightBars = colorScheme.background.luminance() > 0.5f
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = useLightBars
                isAppearanceLightNavigationBars = useLightBars
            }
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
private fun getColorScheme(
    darkTheme: Boolean?,
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
) = when {
    darkTheme == true -> DarkColorScheme
    darkTheme == false -> LightColorScheme
    dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (isSystemInDarkTheme()) dynamicDarkColorScheme(context) else dynamicLightColorScheme(
            context
        )
    }

    else -> LightColorScheme
}

const val previewDevice = Devices.PIXEL_4

@Preview(
    device = previewDevice,
    showBackground = true,
    group = "Devices - Pixel 4",
)
annotation class PhonePreview
