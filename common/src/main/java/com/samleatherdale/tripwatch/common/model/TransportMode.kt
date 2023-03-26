package com.samleatherdale.tripwatch.common.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.samleatherdale.tripwatch.common.R
import com.samleatherdale.tripwatch.common.icons.Schedule
import com.samleatherdale.tripwatch.common.icons.TransferWithinAStation
import com.samleatherdale.tripwatch.common.icons.Walk
import com.samleatherdale.tripwatch.common.theme.*

enum class TransportMode(
    val value: Int,
    val niceName: String,
    val color: Color,
    val drawable: Int,
    val icon: ImageVector? = null,
    val letter: String = niceName.substring(0, 1),
) {
    METRO(2, "Metro", metroColor, R.drawable.metro),
    TRAIN(1, "Train", trainColor, R.drawable.train),
    BUS(5, "Bus", busColor, R.drawable.bus),
    LIGHT_RAIL(4, "Light Rail", lightRailColor, R.drawable.lightrail),
    FERRY(9, "Ferry", ferryColor, R.drawable.ferry),
    COACH(7, "Coach", coachColor, R.drawable.coach),
    SCHOOL_BUS(11, "School Bus", schoolBusColor, R.drawable.schoolbus),
    WALK(98, "Walk", Color.DarkGray, R.drawable.walk, Walk),
    CHANGE(99, "Change", Color.DarkGray, R.drawable.transfer, TransferWithinAStation),
    WAIT(100, "Wait", Color.DarkGray, R.drawable.wait, Schedule);

    fun isChangeover(): Boolean {
        return this == CHANGE || this == WAIT
    }
}

val nonStandardTransportModes = listOf(TransportMode.WALK, TransportMode.CHANGE, TransportMode.WAIT)

fun getStandardTransportModes() = TransportMode.values().filter {
    !nonStandardTransportModes.contains(it)
}

fun getIncludedModes(excludedModes: Set<String>) =
    getStandardTransportModes().filter { !excludedModes.contains(it.value.toString()) }

fun getTransportMode(transport: TripPlannerTransportation): TransportMode? {
    if (transport.mode != null) {
        return transport.mode
    }
    if (transport.getLineName() == TransportMode.WALK.niceName) {
        return TransportMode.WALK
    }
    transport.product?.`class`?.let {
        val mode = TransportMode.values().firstOrNull { mode -> mode.value == it }
        if (mode != null) {
            return mode
        }
    }

    // The below should no longer be needed but is kept for compatibility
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


fun getTransportModes(modes: List<Int>): List<TransportMode> {
    return TransportMode.values().filter { modes.contains(it.value) }
}

fun getTransportMode(modes: List<Int>): TransportMode? {
    return listOf(
        TransportMode.METRO,
        TransportMode.TRAIN,
        TransportMode.LIGHT_RAIL,
        TransportMode.FERRY,
        TransportMode.BUS,
        TransportMode.SCHOOL_BUS,
        TransportMode.COACH,
    ).firstOrNull {
        modes.contains(it.value)
    }
}