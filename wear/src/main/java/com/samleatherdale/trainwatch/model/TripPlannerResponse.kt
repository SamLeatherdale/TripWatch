package com.samleatherdale.trainwatch.model

import com.samleatherdale.trainwatch.presentation.parseApiDateTime
import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

@Serializable
data class TripPlannerResponse(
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

    fun getId(): String? {
        return legs[0].transportation.properties?.RealtimeTripId
    }

    fun getFromName() = legs.first().origin.resolveName()
    fun getToName() = legs.last().destination.resolveName()

    fun getDepartureEst() = parseApiDateTime(legs.first().origin.departureTimeEstimated)

    fun getDeparturePlanned() = parseApiDateTime(legs.first().origin.departureTimePlanned)

    fun getArrivalEst() = parseApiDateTime(legs.last().destination.arrivalTimeEstimated)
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
    /** Name of the line, eg T8, F2 */
    val disassembledName: String? = null,
    val product: TripPlannerTransportationProduct? = null,
    val properties: TripPlannerTransportationProperties? = null
) {
    fun resolveName(): String {
        return (disassembledName ?: product?.name ?: name).replace(
            "footpath",
            "Walk",
            ignoreCase = true
        )
    }
}

@Serializable
data class TripPlannerTransportationProduct(
    val name: String
)

@Serializable
data class TripPlannerTransportationProperties(
    val RealtimeTripId: String? = null
)