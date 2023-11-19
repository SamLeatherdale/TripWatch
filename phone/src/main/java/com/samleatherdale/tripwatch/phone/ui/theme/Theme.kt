package com.samleatherdale.tripwatch.phone.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import com.samleatherdale.tripwatch.common.theme.Orange100
import com.samleatherdale.tripwatch.common.theme.Teal200
import com.samleatherdale.tripwatch.common.theme.trainColor

private val DarkColorScheme = darkColorScheme(
    primary = trainColor,
    primaryContainer = trainColor,
    onPrimary = Color.Black,
    secondary = Teal200,
    tertiary = Orange100
)

private val LightColorScheme = lightColorScheme(
    primary = trainColor,
    primaryContainer = trainColor,
    onPrimary = Color.Black,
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
    MaterialTheme(
        colorScheme = getColorScheme(darkTheme = darkTheme, dynamicColor = dynamicColor),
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
