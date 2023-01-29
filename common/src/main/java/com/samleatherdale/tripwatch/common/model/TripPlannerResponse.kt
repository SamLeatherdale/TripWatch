package com.samleatherdale.tripwatch.common.model

import com.samleatherdale.tripwatch.common.util.parseApiDateTime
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
    val legs: List<TripPlannerLeg>,
    val fare: TripPlannerFare? = null
) {
    fun getLegsWithChangeovers(): List<TripPlannerLeg> {
        if (legs.size == 1) {
            return legs
        }
        val newLegs = mutableListOf<TripPlannerLeg>()
        legs.forEachIndexed { index, leg ->
            newLegs.add(leg)
            if (index < legs.lastIndex) {
                val next = legs[index + 1]
                if (!leg.transportation.isWalk() && !next.transportation.isWalk()) {
                    newLegs.add(
                        TripPlannerLeg(
                            isChangeover = true,
                            origin = TripPlannerOrigin(
                                id = leg.destination.id,
                                name = leg.destination.resolveName(),
                                departureTimePlanned = leg.destination.arrivalTimePlanned,
                                departureTimeEstimated = leg.destination.arrivalTimeEstimated
                            ),
                            destination = TripPlannerDestination(
                                id = next.origin.id,
                                name = next.origin.resolveName(),
                                arrivalTimePlanned = next.origin.departureTimePlanned,
                                arrivalTimeEstimated = next.origin.departureTimeEstimated
                            ),
                            transportation = TripPlannerTransportation(
                                name = TransportMode.CHANGE.niceName,
                                mode = TransportMode.CHANGE
                            )
                        )
                    )
                }
            }
        }
        return newLegs
    }

    fun isDepartureInFuture(): Boolean {
        return legs[0].origin.isDepartureInFuture()
    }

    fun getId(): String {
        return legs.joinToString(";") { it.getId() ?: "null" }
    }

    fun getFromName() = legs.first().getFromName()
    fun getToName() = legs.last().getToName()
    fun getDepartureEst() = legs.first().getDepartureEst()
    fun getDeparturePlanned() = legs.first().getDeparturePlanned()
    fun getArrivalEst() = legs.last().getArrivalEst()

    /**
     * Gets the next leg of the journey that has not yet departed
     */
    fun getLiveLegInfo(time: ZonedDateTime = ZonedDateTime.now()): LiveLegInfo {
        val legs = getLegsWithChangeovers()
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
    val transportation: TripPlannerTransportation,
    // Not a TFNSW field, denotes this trip as a custom changeover
    val isChangeover: Boolean = false
) {
    fun getId() = transportation.properties?.RealtimeTripId
    fun getFromName() = origin.resolveName()
    fun getToName() = destination.resolveName()
    fun getDepartureEst() = parseApiDateTime(origin.departureTimeEstimated)
    fun getDeparturePlanned() = parseApiDateTime(origin.departureTimePlanned)
    fun getArrivalEst() = parseApiDateTime(destination.arrivalTimeEstimated)
}

@Serializable
data class TripPlannerFare(
    val tickets: List<TripPlannerTicket> = listOf()
)

@Serializable
data class TripPlannerTicket(
    val priceBrutto: Float? = null
)

interface TripPlannerLocation {
    val id: String
    val name: String
    val disassembledName: String?
}

@Serializable
data class TripPlannerOrigin(
    override val id: String,
    override val name: String,
    override val disassembledName: String? = null,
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
    val arrivalTimePlanned: String,
    val arrivalTimeEstimated: String
) : TripPlannerLocation {
    fun resolveName(): String {
        return disassembledName ?: name
    }
}

@Serializable
data class TripPlannerTransportation(
    /** Verbose name of the line, eg Sydney Trains Network T1 North Shore & Western Line */
    val name: String = "",
    /** Name of the line, eg T8, F2 */
    val disassembledName: String? = null,
    /** Shorter than the verbose name, eg T1 North Shore & Western Line */
    val number: String? = null,
    val product: TripPlannerTransportationProduct? = null,
    val properties: TripPlannerTransportationProperties? = null,
    val operator: TripPlannerOperator? = null,
    // Not a TFNSW field, allows us to set custom modes
    val mode: TransportMode? = null
) {
    fun resolveName(): String {
        return (disassembledName ?: product?.name ?: name).replace(
            "footpath",
            TransportMode.WALK.niceName,
            ignoreCase = true
        )
    }

    fun isWalk(): Boolean {
        return resolveName() == TransportMode.WALK.niceName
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

@Serializable
data class TripPlannerOperator(
    val name: String
)