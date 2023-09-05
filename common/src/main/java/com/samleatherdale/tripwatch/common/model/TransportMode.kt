package com.samleatherdale.tripwatch.common.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.samleatherdale.tripwatch.common.R
import com.samleatherdale.tripwatch.common.icons.Schedule
import com.samleatherdale.tripwatch.common.icons.Transfer
import com.samleatherdale.tripwatch.common.icons.Walk
import com.samleatherdale.tripwatch.common.theme.*

enum class TransportMode(
    val value: Int,
    val niceName: String,
    val color: Color,
    val drawable: Int,
    val drawableAmbient: Int,
    val icon: ImageVector? = null,
    val letter: String = niceName.substring(0, 1),
    val isSelectable: Boolean = true,
) {
    // Ordering here is used for select modes screen
    METRO(2, "Metro", metroColor, R.drawable.metro, R.drawable.ambient_metro),
    TRAIN(1, "Train", trainColor, R.drawable.train, R.drawable.ambient_train),
    BUS(5, "Bus", busColor, R.drawable.bus, R.drawable.ambient_bus),
    LIGHT_RAIL(4, "Light Rail", lightRailColor, R.drawable.lightrail, R.drawable.ambient_lightrail),
    FERRY(9, "Ferry", ferryColor, R.drawable.ferry, R.drawable.ambient_ferry),
    COACH(7, "Coach", coachColor, R.drawable.coach, R.drawable.ambient_coach),
    SCHOOL_BUS(11, "School Bus", schoolBusColor, R.drawable.schoolbus, R.drawable.ambient_bus),
    WALK(
        98,
        "Walk",
        Color.DarkGray,
        R.drawable.walk,
        R.drawable.ambient_walk,
        Walk,
        isSelectable = false
    ),
    CHANGE(
        99,
        "Change",
        Color.DarkGray,
        R.drawable.transfer,
        R.drawable.ambient_transfer,
        Transfer,
        isSelectable = false
    ),
    WAIT(
        100,
        "Wait",
        Color.DarkGray,
        R.drawable.wait,
        R.drawable.wait,
        Schedule,
        isSelectable = false
    );

    fun isChangeover(): Boolean {
        return this == CHANGE || this == WAIT
    }
}

fun getSelectableModes() = TransportMode.values().filter { it.isSelectable }

fun getIncludedModes(excludedModes: Set<String>) =
    getSelectableModes().filter { !excludedModes.contains(it.value.toString()) }

fun getTransportMode(transport: TripPlannerTransportation): TransportMode? {
    if (transport.mode != null) {
        return transport.mode
    }
    if (transport.getLineName() == TransportMode.WALK.niceName) {
        return TransportMode.WALK
    }
    transport.product?.propertyClass?.let {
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
    // Ordering here is used for deciding which mode a particular stop is shown as
    return listOf(
        TransportMode.TRAIN,
        TransportMode.METRO,
        TransportMode.LIGHT_RAIL,
        TransportMode.FERRY,
        TransportMode.BUS,
        TransportMode.SCHOOL_BUS,
        TransportMode.COACH,
    ).firstOrNull {
        modes.contains(it.value)
    }
}