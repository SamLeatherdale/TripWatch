package com.samleatherdale.trainwatch.model

import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

@Serializable
data class TripPlannerResponse(
    val version: String,
    val systemMessages: List<TripPlannerSystemMessage> = listOf(),
    val journeys: List<TripPlannerJourney> = listOf()
)

@Serializable
data class TripPlannerSystemMessage(
    val type: String,
    val text: String,
)

@Serializable
data class TripPlannerJourney(
    val interchanges: Int,
    val legs: List<TripPlannerLeg>
) {
    fun isDepartureInFuture(): Boolean {
        return legs[0].origin.isDepartureInFuture()
    }
}

@Serializable
data class TripPlannerLeg(
    val origin: TripPlannerOrigin,
    val destination: TripPlannerDestination,
    val transportation: TripPlannerTransportation
)

interface TripPlannerLocation {
    val id: String
    val name: String
    val disassembledName: String?
    val type: String
}

@Serializable
data class TripPlannerOrigin(
    override val id: String,
    override val name: String,
    override val disassembledName: String? = null,
    override val type: String,
    val departureTimePlanned: String,
    val departureTimeEstimated: String,
) : TripPlannerLocation {
    fun resolveName(): String {
        return disassembledName ?: name
    }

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
data class TripPlannerDestination(
    override val id: String,
    override val name: String,
    override val disassembledName: String? = null,
    override val type: String,
    val arrivalTimePlanned: String,
    val arrivalTimeEstimated: String
) : TripPlannerLocation {
    fun resolveName(): String {
        return disassembledName ?: name
    }
}

@Serializable
data class TripPlannerTransportation(
    val name: String = "",
    /** Name of the line, eg T8. Empty for walking, taxi */
    val disassembledName: String? = null,
    val product: TripPlannerTransportationProduct? = null,
    /** Only sometimes applied, eg ferries */
    val category: String = ""
) {
    fun resolveName(): String {
        return disassembledName ?: product?.name ?: name
    }
}

@Serializable
data class TripPlannerTransportationProduct(
    val name: String
)