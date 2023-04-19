package com.samleatherdale.tripwatch.common.network

import android.util.Log
import com.google.transit.realtime.GtfsRealtimeTrains.CarriageDescriptor
import com.google.transit.realtime.GtfsRealtimeTrains.FeedEntity
import com.google.transit.realtime.GtfsRealtimeTrains.FeedMessage
import com.google.transit.realtime.GtfsRealtimeTrains.ResponseItem
import com.google.transit.realtime.GtfsRealtimeTrains.TripDescriptor
import com.google.transit.realtime.GtfsRealtimeTrains.TripUpdate.StopTimeUpdate
import com.google.transit.realtime.GtfsRealtimeTrains.carriageSeqPredictiveOccupancy
import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.model.GenericStopFinderResponse
import com.samleatherdale.tripwatch.common.model.MutableStopFinderLocation
import com.samleatherdale.tripwatch.common.model.RealtimeProxyBody
import com.samleatherdale.tripwatch.common.model.RealtimeRequest
import com.samleatherdale.tripwatch.common.model.SavedTripPlannerJourney
import com.samleatherdale.tripwatch.common.model.ScheduledTripSettings
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.common.model.TripPlannerLeg
import com.samleatherdale.tripwatch.common.model.getIncludedModes
import com.samleatherdale.tripwatch.common.model.parseTripId
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

interface TFNSWApiRepository {
    suspend fun getTrips(
        tripCount: Int,
        fromStop: String,
        toStop: String,
        excludedModes: Set<String>,
        savedTrip: SavedTripPlannerJourney? = null,
        scheduledTrip: ScheduledTripSettings? = null,
        getMore: Int?
    ): List<TripPlannerJourney>

    suspend fun getStops(search: String, excludedModes: Set<String>): GenericStopFinderResponse
    suspend fun getStopsByLocation(
        latitude: String,
        longitude: String,
        excludedModes: Set<String>
    ): GenericStopFinderResponse

    suspend fun getRealtimeForTrips(
        journeys: List<TripPlannerJourney>,
    ): List<TripPlannerJourney>
}

const val TFNSWApiVersion = "10.5.17.3"
const val SavedTripBufferMins = 10L
const val SavedTripBufferCount = 4

class NetworkTFNSWApiRepository(
    private val apiService: TFNSWApiService,
    private val realtimeService: TFNSWRealtimeService,
) : TFNSWApiRepository {
    companion object {
        const val TAG = "NetworkTFNSWApi"
    }

    override suspend fun getTrips(
        tripCount: Int,
        fromStop: String,
        toStop: String,
        excludedModes: Set<String>,
        savedTrip: SavedTripPlannerJourney?,
        scheduledTrip: ScheduledTripSettings?,
        getMore: Int?
    ): List<TripPlannerJourney> {
        Log.v("$TAG getTrips", "$fromStop -> $toStop")
        val options = mutableMapOf(
            "version" to TFNSWApiVersion,
            "outputFormat" to "rapidJSON",
            "TfNSWTR" to "true",
            "type_origin" to "stop",
            "name_origin" to fromStop,
            "type_destination" to "stop",
            "name_destination" to toStop,
            "calcNumberOfTrips" to tripCount.toString(),
        )

        options += getExcludedModesOptions(excludedModes)

        if (scheduledTrip?.isActive == true) {
            options += getDateTimeOptions(settings = scheduledTrip, getMore = getMore)
        } else if (savedTrip?.scheduleSettings?.isActive == true) {
            options += getDateTimeOptions(settings = savedTrip.scheduleSettings, getMore = getMore)
        } else if (getMore != null) {
            options += getDateTimeOptions(
                ScheduledTripSettings(time = LocalTime.now()),
                getMore = getMore
            )
        }

        val response = apiService.getTrips(options)
        response.init()
        return response.journeys
    }

    private fun getExcludedModesOptions(excludedModes: Set<String>): Map<String, String> {
        val options = mutableMapOf<String, String>()
        if (excludedModes.isNotEmpty()) {
            options["excludedMeans"] = "checkbox"
        }
        excludedModes.forEach {
            options["exclMOT_$it"] = "1"
        }
        return options
    }

    private fun getDateTimeOptions(
        dateTime: LocalDateTime,
        isDeparture: Boolean = true
    ): Map<String, String> {
        val dateStr = DateTimeFormatter.ofPattern("yyyyMMdd").format(dateTime)
        val timeStr = DateTimeFormatter.ofPattern("HHmm").format(dateTime)
        return mapOf(
            "depArrMacro" to if (isDeparture) "dep" else "arr",
            "itdDate" to dateStr,
            "itdTime" to timeStr,
        )
    }

    private fun getDateTimeOptions(
        settings: ScheduledTripSettings,
        getMore: Int?
    ): Map<String, String> {
        if (settings.date != null || settings.time != null) {
            return getDateTimeOptions(
                LocalDateTime.of(
                    settings.date ?: LocalDate.now(),
                    settings.time ?: LocalTime.now()
                ).plusMinutes((getMore ?: 0).toLong()),
                settings.isDeparture
            )
        }
        return mapOf(
            "depArrMacro" to if (settings.isDeparture) "dep" else "arr"
        )
    }

    override suspend fun getStops(
        search: String,
        excludedModes: Set<String>
    ): GenericStopFinderResponse {
        val response = apiService.getStops(
            mapOf(
                "version" to TFNSWApiVersion,
                "outputFormat" to "rapidJSON",
                "TfNSWSF" to "true",
                "type_sf" to "stop",
                "name_sf" to search
            )
        )
        var locations = if (excludedModes.isNotEmpty()) {
            val includedModes = getIncludedModes(excludedModes).map { it.value }
            response.locations.filter { location ->
                location.productClasses.any { includedModes.contains(it) }
            }
        } else {
            response.locations
        }
        locations = locations.sortedWith { o1, o2 ->
            if (o1.productClasses.size != o2.productClasses.size) {
                o2.productClasses.size - o1.productClasses.size
            } else {
                o2.matchQuality - o1.matchQuality
            }
        }
        Log.v("NetworkAPIRequest getStops", search)
        return GenericStopFinderResponse(
            locations = locations.map {
                GenericStopFinderLocation(
                    it.id,
                    it.name,
                    it.productClasses
                )
            },
            initialLength = response.locations.size,
        )
    }

    override suspend fun getStopsByLocation(
        latitude: String,
        longitude: String,
        excludedModes: Set<String>
    ): GenericStopFinderResponse {
        val response = apiService.getStopsByLocation(
            mapOf(
                "version" to TFNSWApiVersion,
                "outputFormat" to "rapidJSON",
                "coordOutputFormat" to "EPSG:4326",
                "coord" to "${longitude}:${latitude}:EPSG:4326",
                "inclFilter" to "1",
                "type_1" to "BUS_POINT",
                "radius_1" to "500",
            )
        )
        val locations = mutableMapOf<String, MutableStopFinderLocation>()
        for (stop in response.locations) {
            val stopId = stop.properties?.STOP_GLOBAL_ID ?: continue
            val name = stop.properties.STOP_NAME_WITH_PLACE ?: continue
            val loc =
                locations[stopId] ?: MutableStopFinderLocation(
                    stopId,
                    name,
                    mutableListOf()
                )
            if (!locations.containsKey(stopId)) {
                locations[stopId] = loc
            }
            if (stopId.startsWith("G")) {
                loc.transportModes.add(TransportMode.BUS.value)
            } else if (name.contains("Station", true)) {
                loc.transportModes.add(TransportMode.TRAIN.value)
            }
            if (stop.properties.STOP_AREA_NAME?.startsWith("F") == true) {
                loc.transportModes.add(TransportMode.FERRY.value)
            }
            if (stop.properties.STOP_AREA_NAME?.startsWith("LR") == true) {
                loc.transportModes.add(TransportMode.LIGHT_RAIL.value)
            }
        }
        var locationsList = locations.map { it.value }
        if (excludedModes.isNotEmpty()) {
            val includedModes = getIncludedModes(excludedModes).map { it.value }
            locationsList = locationsList.filter { location ->
                location.transportModes.any {
                    includedModes.contains(it)
                }
            }
        }
        return GenericStopFinderResponse(
            locations = locationsList,
            initialLength = response.locations.size,
        )
    }

    override suspend fun getRealtimeForTrips(journeys: List<TripPlannerJourney>): List<TripPlannerJourney> =
        coroutineScope {
            val requests = journeys.flatMap { journey ->
                journey.getLegsWithIds().mapNotNull {
                    val mode = it.transportation.product?.`class`?.toString()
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

            val bucketByType = false
            val itemsList: List<ResponseItem> = if (bucketByType) {
                // Bucket requests by transport type
                val requestsByMode = requests.groupBy { it.mode }
                requestsByMode.map {
                    async {
                        realtimeService.getRealtime(
                            mapOf("mode" to it.key),
                            RealtimeProxyBody(requests = it.value)
                        )
                    }
                }.awaitAll().flatMap { it.itemsList }
            } else {
                realtimeService.getRealtime(
                    mapOf("mode" to requests.map { it.mode }.toSet().sorted().joinToString("-")),
                    RealtimeProxyBody(requests = requests)
                ).itemsList
            }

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
        message: FeedMessage
    ): TripPlannerLeg {
        val legs = message.entityList
        val originStop = findRealtimeStopInLegs(stopId = leg.origin.id, legs = legs)
        val destStop = findRealtimeStopInLegs(stopId = leg.destination.id, legs = legs)
        val exactLeg = message.entityList.firstOrNull { isExactMatch(it, leg.getId()) }
        val isCancelled =
            exactLeg?.tripUpdate?.trip?.scheduleRelationship == TripDescriptor.ScheduleRelationship.CANCELED
        var occupancy: StopTimeUpdate.OccupancyStatus? = null
        var carriages: List<CarriageDescriptor> = listOf()

        val stopSequence = leg.stopSequence.map { stop ->
            val stopUpdate =
                findRealtimeStopInLegs(stopId = stop.id, legs = legs) ?: return@map stop
            if (occupancy == null) {
                occupancy = stopUpdate.departureOccupancyStatus
            }
            if (carriages.isEmpty()) {
                carriages = stopUpdate.getExtension(carriageSeqPredictiveOccupancy)
            }
            stop.applyStopTimeUpdate(
                departureDelay = stopUpdate.departure?.delay,
                arrivalDelay = stopUpdate.arrival?.delay
            ).applyScheduleRelationship(stopUpdate.scheduleRelationship)
        }

        return leg.copy(
            occupancy = occupancy,
            carriages = carriages.sortedBy { it.positionInConsist }
                .map { it.departureOccupancyStatus },
            origin = if (originStop == null) {
                leg.origin
            } else leg.origin
                .applyStopTimeUpdate(departureDelay = originStop.departure?.delay)
                .applyScheduleRelationship(originStop.scheduleRelationship),
            destination = if (destStop == null) {
                leg.destination
            } else leg.destination
                .applyStopTimeUpdate(arrivalDelay = destStop.arrival?.delay)
                .applyScheduleRelationship(destStop.scheduleRelationship),
            stopSequence = stopSequence
        )
            .applyHasRealtime()
            .applyIsCancelled(isCancelled)
    }

    private fun isExactMatch(entity: FeedEntity, realtimeId: String?): Boolean {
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

    private fun findRealtimeLegs(messages: List<FeedMessage>, id: String?): List<FeedEntity> {
        if (id.isNullOrEmpty()) return listOf()
        val parsedTripId = parseTripId(id)
        var exactMatch: FeedEntity? = null
        val partialMatches = mutableListOf<FeedEntity>()
        for (message in messages) {
            for (entity in message.entityList) {
                val entityTripId = entity.tripUpdate.trip.tripId
                if (id == entityTripId) {
                    exactMatch = entity
                    continue
                }
                val parsedEntityId = parseTripId(entityTripId)
                if (parsedEntityId == null || parsedTripId == null) {
                    continue
                }
                if (parsedEntityId.tripName == parsedTripId.tripName) {
                    exactMatch = entity
                } else if (parsedEntityId.tripNameShared == parsedTripId.tripNameShared) {
                    partialMatches.add(entity)
                }
            }
        }
        if (exactMatch != null) {
            partialMatches.add(0, exactMatch)
        }

        return partialMatches
    }

    private fun findRealtimeStopInLegs(stopId: String, legs: List<FeedEntity>): StopTimeUpdate? {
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
