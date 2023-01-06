package com.samleatherdale.trainwatch.model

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

enum class TransportMode(val value: Int, val niceName: String) {
    TRAIN(1, "Train"),
    METRO(2, "Metro"),
    LIGHT_RAIL(4, "Light Rail"),
    BUS(5, "Bus"),
    COACH(7, "Coach"),
    FERRY(9, "Ferry"),
    SCHOOL_BUS(11, "School Bus")
}

fun getIncludedModes(excludedModes: Set<String>): List<TransportMode> {
    return TransportMode.values().filter { !excludedModes.contains(it.value.toString()) }
}