package com.samleatherdale.tripwatch.common.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.samleatherdale.tripwatch.common.icons.TransferWithinAStation
import com.samleatherdale.tripwatch.common.icons.Walk
import com.samleatherdale.tripwatch.common.theme.*

enum class TransportMode(
    val value: Int,
    val niceName: String,
    val color: Color,
    val icon: ImageVector? = null,
    val letter: String = niceName.substring(0, 1),
) {
    TRAIN(1, "Train", trainColor),
    METRO(2, "Metro", metroColor),
    LIGHT_RAIL(4, "Light Rail", lightRailColor),
    BUS(5, "Bus", busColor),
    COACH(7, "Coach", coachColor),
    FERRY(9, "Ferry", ferryColor),
    SCHOOL_BUS(11, "School Bus", schoolBusColor),
    WALK(98, "Walk", Color.DarkGray, Walk),
    CHANGE(99, "Change", Color.DarkGray, TransferWithinAStation)
}

val nonStandardTransportModes = listOf(TransportMode.WALK, TransportMode.CHANGE)

fun getStandardTransportModes() = TransportMode.values().filter {
    !nonStandardTransportModes.contains(it)
}

fun getIncludedModes(excludedModes: Set<String>) =
    getStandardTransportModes().filter { !excludedModes.contains(it.value.toString()) }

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

fun getTransportMode(modes: List<Int>): TransportMode? {
    val sortedModes = listOf(
        TransportMode.METRO,
        TransportMode.FERRY,
        TransportMode.TRAIN,
        TransportMode.LIGHT_RAIL,
        TransportMode.BUS,
        TransportMode.SCHOOL_BUS,
        TransportMode.COACH,
    )
    return sortedModes.firstOrNull {
        modes.contains(it.value)
    }
}