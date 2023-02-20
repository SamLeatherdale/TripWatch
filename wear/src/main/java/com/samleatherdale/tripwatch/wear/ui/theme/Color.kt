package com.samleatherdale.tripwatch.wear.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material.Colors
import androidx.wear.compose.material.MaterialTheme
import com.samleatherdale.tripwatch.common.model.TripPlannerTransportation
import com.samleatherdale.tripwatch.common.theme.*

internal val wearColorPalette: Colors = Colors(
    primary = trainColor,
    primaryVariant = trainColor,
    secondary = Orange850,
    secondaryVariant = Orange850,
    error = Red400,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onError = Color.Black
)

@Composable
fun getLineColor(transport: TripPlannerTransportation) =
    maybeGetLineColor(transport) ?: MaterialTheme.colors.surface

@Composable
fun getStationColor(modes: List<Int>) = maybeGetStationColor(modes) ?: MaterialTheme.colors.surface