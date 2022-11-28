package com.samleatherdale.trainwatch.presentation.theme

import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material.Colors

val Purple200 = Color(0xFFBB86FC)
val Purple700 = Color(0xFF3700B3)
val Orange300 = Color(0xFFF79210)
val Teal200 = Color(0xFF03DAC5)
val Red400 = Color(0xFFCF6679)

internal val wearColorPalette: Colors = Colors(
    primary = Orange300,
    primaryVariant = Purple700,
    secondary = Teal200,
    secondaryVariant = Teal200,
    error = Red400,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onError = Color.Black
)

val trainLineColors = mapOf(
    "M" to Color(0xFF05969f),
    "T1" to Color(0xFFf79210),
    "T2" to Color(0xFF0798d2),
    "T3" to Color(0xFFf35c19),
    "T4" to Color(0xFF1f57a9),
    "T5" to Color(0xFFc51191),
    "T7" to Color(0xFF6a7d8b),
    "T8" to Color(0xFF0b974a),
    "T9" to Color(0xFFd31b2e),
)