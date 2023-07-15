package com.samleatherdale.tripwatch.wear.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material.Colors
import androidx.wear.compose.material.MaterialTheme
import com.samleatherdale.tripwatch.common.model.ChangeoverStatus
import com.samleatherdale.tripwatch.common.model.TripPlannerTransportation
import com.samleatherdale.tripwatch.common.theme.*


val colors: Colors = Colors(
    primary = trainColor,
    primaryVariant = trainColor,
    secondary = Orange850,
    secondaryVariant = Orange850,
    error = Red500,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onError = Color.White
)

val Colors.success: Color
    get() = Green500

@Composable
fun getLineColor(transport: TripPlannerTransportation) =
    maybeGetLineColor(transport) ?: MaterialTheme.colors.surface

@Composable
fun getStationColor(modes: List<Int>) = maybeGetStationColor(modes) ?: MaterialTheme.colors.surface

@Composable
fun getChangeoverColor(changeoverStatus: ChangeoverStatus?) = when (changeoverStatus) {
    ChangeoverStatus.Warning -> {
        Yellow400
    }

    ChangeoverStatus.Impossible -> {
        Red500
    }

    else -> {
        Color.White
    }
}