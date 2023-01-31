package com.samleatherdale.tripwatch.phone.ui.theme

import androidx.compose.runtime.Composable
import com.samleatherdale.tripwatch.common.model.TripPlannerTransportation
import com.samleatherdale.tripwatch.common.theme.maybeGetLineColor
import com.samleatherdale.tripwatch.common.theme.maybeGetStationColor

@Composable
fun getLineColor(transport: TripPlannerTransportation) =
    maybeGetLineColor(transport) ?: getColorScheme().surface

@Composable
fun getStationColor(modes: List<Int>) = maybeGetStationColor(modes) ?: getColorScheme().surface