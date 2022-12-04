package com.samleatherdale.trainwatch.model

import kotlinx.serialization.Serializable

@Serializable
data class StopFinderResponse(
    val version: String,
    val systemMessages: List<TripPlannerSystemMessage> = listOf(),
    val locations: List<StopFinderLocation>
)

@Serializable
data class StopFinderLocation(
    val id: String,
    val isGlobalId: Boolean = false,
    val name: String,
    val disassembledName: String,
    val type: String,
    val matchQuality: Int,
    val isBest: Boolean,
    val parent: StopFinderLocationParent? = null,
    val assignedStops: List<StopFinderStop>,
) {
    fun isTrainStation() = assignedStops.any {
        it.isTrainStation()
    }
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
    fun isTrainStation() = productClasses.contains(TransportClass.TRAIN.value)
}

@Serializable
enum class TransportClass(val value: Int) {
    TRAIN(1)
}