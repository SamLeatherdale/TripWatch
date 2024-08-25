package com.samleatherdale.tripwatch.common.network

import com.google.transit.realtime.GtfsRealtimeTrains
import com.samleatherdale.tripwatch.common.model.*
import kotlinx.coroutines.coroutineScope

class TFNSWRealtimeRepository(
    private val realtimeService: TFNSWRealtimeService
) : RealtimeRepository {
    override suspend fun getRealtimeForTrips(journeys: List<TripPlannerJourney>): List<TripPlannerJourney> =
        coroutineScope {
            val requests = journeys.flatMap { journey ->
                journey.getLegsWithIds().mapNotNull {
                    val mode = it.transportation.product?.propertyClass?.toString()
                    val id = it.getId()
                    val operator = it.transportation.operator?.id
                    if (mode == null || id == null || operator == null) {
                        null
                    } else {
                        RealtimeRequest(
                            mode = mode,
                            id = id,
                            operator = operator
                        )
                    }
                }
            }

            val itemsList: List<GtfsRealtimeTrains.ResponseItem> = realtimeService.getRealtime(
                mapOf("mode" to requests.map { it.mode }.toSet().sorted().joinToString("-")),
                RealtimeProxyBody(requests = requests)
            ).itemsList

            journeys.map { journey ->
                val legs = journey.legs.map { leg ->
                    val response = itemsList.firstOrNull { it.id == leg.getId() }
                    if (response?.hasMessage() == true) {
                        addRealtimeToLeg(leg = leg, message = response.message)
                    } else {
                        leg
                    }
                }
                journey.copy(
                    legs = legs
                )
                    .applyHasRealtime()
                    .applyIsCancelled()
            }
        }

    private fun addRealtimeToLeg(
        leg: TripPlannerLeg,
        message: GtfsRealtimeTrains.FeedMessage
    ): TripPlannerLeg {
        val legs = message.entityList
        val originStop = findRealtimeStopInLegs(stopId = leg.origin.id, legs = legs)
        val destStop = findRealtimeStopInLegs(stopId = leg.destination.id, legs = legs)
        val exactLeg = message.entityList.firstOrNull { isExactMatch(it, leg.getId()) }
        val isCancelled =
            exactLeg?.tripUpdate?.trip?.scheduleRelationship == GtfsRealtimeTrains.TripDescriptor.ScheduleRelationship.CANCELED
        var occupancy: GtfsRealtimeTrains.TripUpdate.StopTimeUpdate.OccupancyStatus? = null
        var carriages: List<GtfsRealtimeTrains.CarriageDescriptor> = listOf()

        val stopSequence = leg.stopSequence.map { stop ->
            val stopUpdate =
                findRealtimeStopInLegs(stopId = stop.id, legs = legs) ?: return@map stop
            if (occupancy == null) {
                occupancy = stopUpdate.departureOccupancyStatus
            }
            if (carriages.isEmpty()) {
                carriages =
                    stopUpdate.getExtension(GtfsRealtimeTrains.carriageSeqPredictiveOccupancy)
            }
            stop.applyStopTimeUpdate(
                departureDelay = stopUpdate.departure?.delay,
                arrivalDelay = stopUpdate.arrival?.delay
            ).applyScheduleRelationship(stopUpdate.scheduleRelationship)
        }

        val origin = if (originStop == null) {
            leg.origin
        } else leg.origin
            .applyStopTimeUpdate(departureDelay = originStop.departure?.delay)
            .applyScheduleRelationship(originStop.scheduleRelationship)

        val destination = if (leg.isDepartureOnly) {
            leg.destination.copy(
                arrivalTimePlanned = origin.departureTimePlanned,
                arrivalTimeEstimated = origin.departureTimeEstimated,
                hasRealtime = origin.hasRealtime,
                isSkipped = origin.isSkipped,
            )
        } else if (destStop == null) {
            leg.destination
        } else leg.destination
            .applyStopTimeUpdate(arrivalDelay = destStop.arrival?.delay)
            .applyScheduleRelationship(destStop.scheduleRelationship)

        return leg.copy(
            occupancy = occupancy,
            carriages = carriages.sortedBy { it.positionInConsist }
                .map { it.departureOccupancyStatus },
            origin = origin,
            destination = destination,
            stopSequence = stopSequence
        )
            .applyHasRealtime()
            .applyIsCancelled(isCancelled)
    }

    private fun isExactMatch(entity: GtfsRealtimeTrains.FeedEntity, realtimeId: String?): Boolean {
        if (realtimeId == null) {
            return false
        }
        val entityTripId = entity.tripUpdate.trip.tripId
        if (entityTripId == realtimeId) {
            // For non-rail exact matches
            return true
        }
        val parsedTripId = parseTripId(realtimeId)
        val parsedEntityId = parseTripId(entityTripId)
        return if (parsedEntityId == null || parsedTripId == null) {
            false
        } else parsedEntityId.tripName == parsedTripId.tripName
    }

    private fun findRealtimeStopInLegs(
        stopId: String,
        legs: List<GtfsRealtimeTrains.FeedEntity>
    ): GtfsRealtimeTrains.TripUpdate.StopTimeUpdate? {
        for (leg in legs) {
            for (stop in leg.tripUpdate.stopTimeUpdateList) {
                if (stop.stopId == stopId) {
                    return stop
                }
            }
        }
        return null
    }
}