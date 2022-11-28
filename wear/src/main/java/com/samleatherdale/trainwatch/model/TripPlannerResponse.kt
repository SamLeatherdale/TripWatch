package com.samleatherdale.trainwatch.model

import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

@Serializable
data class TripPlannerResponse (
    val version: String,
    val systemMessages: List<TripPlannerSystemMessage>,
    val journeys: List<TripPlannerJourney>
)

@Serializable
data class TripPlannerSystemMessage (
    val type: String,
    val module: String,
    val code: Int,
    val text: String,
    val subType: String
)

@Serializable
data class TripPlannerJourney (
    val interchanges: Int,
    val legs: List<TripPlannerLeg>
) {
    fun isDepartureInFuture(): Boolean {
        return legs[0].origin.isDepartureInFuture()
    }
}

@Serializable
data class TripPlannerLeg (
    val origin: TripPlannerOrigin,
    val destination: TripPlannerDestination,
    val transportation: TripPlannerTransportation
)

interface TripPlannerLocation {
    val id: String
    val name: String
    val disassembledName: String
    val type: String
}

@Serializable
data class TripPlannerOrigin (
    override val id: String,
    override val name: String,
    override val disassembledName: String,
    override val type: String,
    val departureTimePlanned: String,
    val departureTimeEstimated: String,
): TripPlannerLocation {
    fun getDepartureTime(): LocalDateTime {
        return LocalDateTime.parse(this.departureTimeEstimated.substringBefore('Z'))
            .atZone(ZoneOffset.UTC)
            .withZoneSameInstant(ZoneId.of("Australia/Sydney"))
            .toLocalDateTime()
    }
    fun isDepartureInFuture(): Boolean {
        return LocalDateTime.now() < this.getDepartureTime()
    }
}

@Serializable
data class TripPlannerDestination (
    override val id: String,
    override val name: String,
    override val disassembledName: String,
    override val type: String,
    val arrivalTimePlanned: String,
    val arrivalTimeEstimated: String
): TripPlannerLocation

@Serializable
data class TripPlannerTransportation (
    val id: String,
    val name: String,
    /** Name of the line, eg T8 */
    val disassembledName: String,
    val operator: TripPlannerOperator
)

@Serializable
data class TripPlannerOperator (
    val name: String
)