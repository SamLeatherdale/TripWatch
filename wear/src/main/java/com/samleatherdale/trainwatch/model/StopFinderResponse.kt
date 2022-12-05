package com.samleatherdale.trainwatch.model

import kotlinx.serialization.Serializable

@Serializable
data class StopFinderResponse(
    val systemMessages: List<TripPlannerSystemMessage> = listOf(),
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
) {
    fun isTrainStation() = productClasses.contains(TransportMode.TRAIN.value)
}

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
) {
}

@Serializable
enum class TransportMode(val value: Int) {
    TRAIN(1),
    LIGHT_RAIL(4),
    BUS(5),
    COACH(7),
    FERRY(9),
    SCHOOL_BUS(11)
}