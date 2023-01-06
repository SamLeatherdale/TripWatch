package com.samleatherdale.trainwatch.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.samleatherdale.trainwatch.materialicons.TransferWithinAStation
import com.samleatherdale.trainwatch.materialicons.Walk
import com.samleatherdale.trainwatch.presentation.theme.*
import kotlinx.serialization.Serializable

@Serializable
data class StopFinderResponse(
    val locations: List<StopFinderLocation>
)

@Serializable
data class StopFinderLocation(
    val id: String,
    val name: String,
    val disassembledName: String,
    val type: String,
    val matchQuality: Int,
    val productClasses: List<Int> = listOf(),
    val parent: StopFinderLocationParent? = null,
    val assignedStops: List<StopFinderStop>,
)

@Serializable
data class StopFinderLocationParent(
    val id: String,
    val name: String,
)

@Serializable
data class StopFinderStop(
    val id: String,
    val type: String,
    val productClasses: List<Int> = listOf()
)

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