package com.samleatherdale.trainwatch.model

import com.samleatherdale.trainwatch.presentation.parseApiDateTime
import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime

@Serializable
data class TripPlannerResponse(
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

    fun getId(): String? {
        return legs[0].transportation.properties?.RealtimeTripId
    }

    fun getIdOrThrow(): String {
        val id = legs[0].transportation.properties?.RealtimeTripId
        if (id.isNullOrEmpty()) {
            throw Exception("Missing Trip ID")
        }
        return id
    }

    fun getFromName() = legs.first().origin.resolveName()
    fun getToName() = legs.last().destination.resolveName()

    fun getDepartureEst() = parseApiDateTime(legs.first().origin.departureTimeEstimated)

    fun getDeparturePlanned() = parseApiDateTime(legs.first().origin.departureTimePlanned)

    fun getArrivalEst() = parseApiDateTime(legs.last().destination.arrivalTimeEstimated)

    /**
     * Gets the next leg of the journey that has not yet departed
     */
    fun getLiveLegInfo(time: ZonedDateTime = ZonedDateTime.now()): LiveLegInfo {
        val nextIdx = legs.indexOfFirst {
            val departureEst = parseApiDateTime(it.origin.departureTimeEstimated)
            time.isBefore(departureEst)
        }
        if (nextIdx == -1) {
            // We are on the last leg of the trip
            return LiveLegInfo(
                next = legs[legs.lastIndex],
                future = null,
                index = legs.lastIndex,
                isLast = true,
                onFinalLeg = true
            )
        }
        if (nextIdx >= legs.lastIndex) {
            // The next leg is the final leg of the trip
            return LiveLegInfo(
                next = legs[legs.lastIndex],
                future = null,
                index = nextIdx,
                isLast = true
            )
        }
        return LiveLegInfo(
            next = legs[nextIdx],
            future = legs[nextIdx + 1],
            index = nextIdx,
            isLast = false
        )
    }
}

data class LiveLegInfo(
    val next: TripPlannerLeg,
    val future: TripPlannerLeg?,
    val index: Int,
    val isFirst: Boolean = index == 0,
    val isLast: Boolean,
    val onFinalLeg: Boolean = false,
)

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