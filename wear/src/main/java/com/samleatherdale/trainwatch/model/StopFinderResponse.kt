package com.samleatherdale.trainwatch.model

import androidx.compose.ui.graphics.Color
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
    val letter: String = niceName.substring(0, 1)
) {
    TRAIN(1, "Train", trainColor),
    METRO(2, "Metro", metroColor),
    LIGHT_RAIL(4, "Light Rail", lightRailColor),
    BUS(5, "Bus", busColor),
    COACH(7, "Coach", coachColor),
    FERRY(9, "Ferry", ferryColor),
    SCHOOL_BUS(11, "School Bus", schoolBusColor),
    WALK(99, "Walk", Color.DarkGray)
}

fun getStandardTransportModes() = TransportMode.values().filter {
    it.value != TransportMode.WALK.value
}

fun getIncludedModes(excludedModes: Set<String>) =
    getStandardTransportModes().filter { !excludedModes.contains(it.value.toString()) }