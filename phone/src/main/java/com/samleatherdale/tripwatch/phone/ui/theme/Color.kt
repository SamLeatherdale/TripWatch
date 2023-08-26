package com.samleatherdale.tripwatch.phone.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.samleatherdale.tripwatch.common.model.TripPlannerTransportation
import com.samleatherdale.tripwatch.common.theme.maybeGetLineColor
import com.samleatherdale.tripwatch.common.theme.maybeGetStationColor

@Composable
fun getLineColor(transport: TripPlannerTransportation) =
    maybeGetLineColor(transport) ?: MaterialTheme.colorScheme.surface

@Composable
fun getStationColor(modes: List<Int>) = maybeGetStationColor(modes) ?: MaterialTheme.colorScheme.surface