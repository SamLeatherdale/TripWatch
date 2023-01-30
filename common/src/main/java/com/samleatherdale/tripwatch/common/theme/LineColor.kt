package com.samleatherdale.tripwatch.common.theme

import androidx.compose.ui.graphics.Color
import com.samleatherdale.tripwatch.common.model.TripPlannerTransportation
import com.samleatherdale.tripwatch.common.model.getTransportMode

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
    "BMT" to Color(0xFFf99a1c),
    "CCN" to Color(0xFFD1192D),
    "HUN" to Color(0xFF833134),
    "SCO" to Color(0xFF005aa3),
    "SHL" to Color(0xFF00954C),
)

fun maybeGetLineColor(transport: TripPlannerTransportation): Color? {
    val name = transport.disassembledName
    if (name != null) {
        val trainColor = trainLineColors[name]
        if (trainColor != null) {
            return trainColor
        }
    }
    return getTransportMode(transport)?.color
}

fun maybeGetStationColor(modes: List<Int>): Color? {
    return getTransportMode(modes)?.color
}