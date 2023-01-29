package com.samleatherdale.tripwatch.wear.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material.Colors
import androidx.wear.compose.material.MaterialTheme
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.TripPlannerTransportation

val Purple200 = Color(0xFFBB86FC)
val Purple700 = Color(0xFF3700B3)
val Yellow400 = Color(0xFFFFEE58)
val Orange300 = Color(0xFFF79210)
val Orange400 = Color(0xFFFF7043)
val Orange800 = Color(0xFFD84315)
val Green200 = Color(0xFFA5D6A7)
val Green500 = Color(0xFF4CAF50)
val Blue200 = Color(0xFF9FA8DA)
val Blue400 = Color(0xFF5C6BC0)
val Blue500 = Color(0xFF3F51B5)
val Blue900 = Color(0xFF0D47A1)
val Teal200 = Color(0xFF03DAC5)
val Red400 = Color(0xFFCF6679)
val Red500 = Color(0xFFF44336)

data class FgBgColor(val fg: Color, val bg: Color = fg)

val ColorVeryLate = FgBgColor(Red500)
val ColorLate = FgBgColor(Orange300)
val ColorBitLate = FgBgColor(Yellow400)
val ColorEarly = FgBgColor(Blue200, Blue500)
val ColorOnTime = FgBgColor(Green200, Green500)

val metroColor = Color(0xFF05969f)
val trainColor = Color(245, 137, 31)
val busColor = Color(0, 182, 241)
val lightRailColor = Color(228, 3, 46)
val ferryColor = Color(90, 175, 49)
val coachColor = Color(116, 34, 131)
val schoolBusColor = Color(0, 215, 247)

val modeColors = mapOf(
    TransportMode.TRAIN to trainColor,
    TransportMode.METRO to metroColor,
    TransportMode.LIGHT_RAIL to lightRailColor,
    TransportMode.BUS to busColor,
    TransportMode.COACH to coachColor,
    TransportMode.FERRY to ferryColor,
    TransportMode.SCHOOL_BUS to schoolBusColor,
    TransportMode.WALK to Color.DarkGray,
    TransportMode.CHANGE to Color.DarkGray,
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
    "BMT" to Color(0xFFf99a1c),
    "CCN" to Color(0xFFD1192D),
    "HUN" to Color(0xFF833134),
    "SCO" to Color(0xFF005aa3),
    "SHL" to Color(0xFF00954C),
)

internal val wearColorPalette: Colors = Colors(
    primary = trainColor,
    primaryVariant = Purple700,
    secondary = Teal200,
    secondaryVariant = Teal200,
    error = Red400,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onError = Color.Black
)

fun getTransportMode(transport: TripPlannerTransportation): TransportMode? {
    if (transport.mode != null) {
        return transport.mode
    }
    if (transport.resolveName() == TransportMode.WALK.niceName) {
        return TransportMode.WALK
    }
    val name = transport.disassembledName
    if (name != null) {
        if (trainLineColors.containsKey(name)) {
            return if (name == "M") TransportMode.METRO else TransportMode.TRAIN
        }
    }
    val productName = transport.product?.name
    if (productName != null) {
        if (productName.contains("Light Rail", ignoreCase = true)) {
            return TransportMode.LIGHT_RAIL
        }
        if (productName.contains("Bus", ignoreCase = true)) {
            return TransportMode.BUS
        }
        if (productName.contains("Ferries", ignoreCase = true)) {
            return TransportMode.FERRY
        }
        if (productName.contains("Coach", ignoreCase = true)) {
            return TransportMode.COACH
        }
    }
    return null
}

@Composable
fun getModeColor(mode: TransportMode?): Color {
    return modeColors[mode] ?: MaterialTheme.colors.surface
}

@Composable
fun getLineColor(transport: TripPlannerTransportation): Color {
    val name = transport.disassembledName
    if (name != null) {
        val trainColor = trainLineColors[name]
        if (trainColor != null) {
            return trainColor
        }
    }
    return getModeColor(getTransportMode(transport))
}

@Composable
fun getStationColor(modes: List<Int>): Color {
    if (modes.contains(TransportMode.METRO.value)) {
        return metroColor
    }
    if (modes.contains(TransportMode.FERRY.value)) {
        return ferryColor
    }
    if (modes.contains(TransportMode.TRAIN.value)) {
        return trainColor
    }
    if (modes.contains(TransportMode.LIGHT_RAIL.value)) {
        return lightRailColor
    }
    if (modes.contains(TransportMode.BUS.value) || modes.contains(
            TransportMode.SCHOOL_BUS.value
        )
    ) {
        return busColor
    }
    if (modes.contains(TransportMode.COACH.value)) {
        return coachColor
    }
    return MaterialTheme.colors.surface
}