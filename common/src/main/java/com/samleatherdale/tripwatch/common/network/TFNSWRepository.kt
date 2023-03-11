package com.samleatherdale.tripwatch.common.network

import android.util.Log
import com.google.transit.realtime.GtfsRealtimeTrains.FeedEntity
import com.google.transit.realtime.GtfsRealtimeTrains.FeedMessage
import com.samleatherdale.tripwatch.common.model.*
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
        scheduledTrip: ScheduledTripSettings? = null
    ): List<TripPlannerJourney>

    suspend fun getTripsBySaved(savedTrip: SavedTripPlannerJourney): List<TripPlannerJourney>
    suspend fun getStops(search: String, excludedModes: Set<String>): GenericStopFinderResponse
    suspend fun getStopsByLocation(
        latitude: String,
        longitude: String,
        excludedModes: Set<String>
    ): GenericStopFinderResponse

    suspend fun getRealtimeTrip(
        journey: TripPlannerJourney,
        isAllLegs: Boolean
    ): TripPlannerJourney
}

const val TFNSWApiVersion = "10.5.17.3"
const val SavedTripBufferMins = 10L
const val SavedTripBufferCount = 4

class NetworkTFNSWApiRepository(
    private val apiService: TFNSWApiService,
    private val realtimeService: TFNSWRealtimeService,
) : TFNSWApiRepository {

    override suspend fun getTrips(
        tripCount: Int,
        fromStop: String,
        toStop: String,
        excludedModes: Set<String>,
        savedTrip: SavedTripPlannerJourney?,
        scheduledTrip: ScheduledTripSettings?
    ): List<TripPlannerJourney> {
        Log.v("NetworkAPIRequest getTrips", "$fromStop -> $toStop")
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
            options += getDateTimeOptions(settings = scheduledTrip)
        } else if (savedTrip?.scheduleSettings?.isActive == true) {
            options += getDateTimeOptions(settings = savedTrip.scheduleSettings)
        }

        val response = apiService.getTrips(options)
        response.init()
        val journeys = if (!options.containsKey("itdDate")) {
            response.journeys.filter {
                it.isDepartureInFuture()
            }
        } else {
            response.journeys
        }
        return journeys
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

    private fun getDateTimeOptions(dateTime: LocalDateTime): Map<String, String> {
        val dateStr = DateTimeFormatter.ofPattern("yyyyMMdd").format(dateTime)
        val timeStr = DateTimeFormatter.ofPattern("HHmm").format(dateTime)
        return mapOf(
            "depArrMacro" to "dep",
            "itdDate" to dateStr,
            "itdTime" to timeStr,
        )
    }

    private fun getDateTimeOptions(settings: ScheduledTripSettings): Map<String, String> {
        val options = mutableMapOf(
            "depArrMacro" to if (settings.isDeparture) "dep" else "arr"
        )
        if (settings.date != null || settings.time != null) {
            options["itdDate"] =
                DateTimeFormatter.ofPattern("yyyyMMdd").format(settings.date ?: LocalDate.now())
            options["itdTime"] =
                DateTimeFormatter.ofPattern("HHmm").format(settings.time ?: LocalTime.now())
        }
        return options
    }

    override suspend fun getTripsBySaved(savedTrip: SavedTripPlannerJourney): List<TripPlannerJourney> {
        return getTrips(
            tripCount = SavedTripBufferCount,
            fromStop = savedTrip.originId,
            toStop = savedTrip.destinationId,
            excludedModes = savedTrip.excludedModes,
            savedTrip = savedTrip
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
            if (stop.properties == null) {
                continue
            }
            val stopId = stop.properties.STOP_GLOBAL_ID
            val name = stop.properties.STOP_NAME_WITH_PLACE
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
            if (stop.properties.STOP_AREA_NAME.startsWith("F")) {
                loc.transportModes.add(TransportMode.FERRY.value)
            }
            if (stop.properties.STOP_AREA_NAME.startsWith("LR")) {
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

    override suspend fun getRealtimeTrip(
        journey: TripPlannerJourney,
        isAllLegs: Boolean
    ): TripPlannerJourney {
        val fetchLegs = if (isAllLegs) {
            journey.getLegsWithIds()
        } else {
            listOf(journey.getLiveLegInfo(includeChangeover = false).next)
        }
        val transportIds = fetchLegs.map { it.transportation.product?.id }.filterIsInstance<Int>()
        val realtimes = transportIds.map { getRealtimeByTransport(it) }
            .filterIsInstance<FeedMessage>()
        return addRealtimeToJourney(journey = journey, fetchLegs = fetchLegs, realtimes = realtimes)
    }

    private suspend fun getRealtimeByTransport(transportId: Int): FeedMessage? {
        when (transportId) {
            TransportMode.TRAIN.value -> {
                return realtimeService.getRealtimeTrains()
            }
            TransportMode.METRO.value -> {
                return realtimeService.getRealtimeMetro()
            }
            TransportMode.BUS.value -> {
                return realtimeService.getRealtimeBuses()
            }
            TransportMode.FERRY.value -> {
                return realtimeService.getRealtimeFerries()
            }
        }
        return null
    }

    private fun addRealtimeToJourney(
        journey: TripPlannerJourney,
        fetchLegs: List<TripPlannerLeg>,
        realtimes: List<FeedMessage>
    ): TripPlannerJourney {
        return journey.copy(
            hasRealtime = fetchLegs.all { findRealtimeLeg(realtimes, it.getId()) != null },
            legs = journey.legs.map { leg ->
                val realtimeLeg = findRealtimeLeg(realtimes, leg.getId())
                val hasRealtime = realtimeLeg != null
                val stopList = realtimeLeg?.tripUpdate?.stopTimeUpdateList ?: listOf()
                val originStop = stopList.firstOrNull { it.stopId == leg.origin.id }
                val destinationStop = stopList.firstOrNull { it.stopId == leg.destination.id }
                leg.copy(
                    hasRealtime = realtimeLeg != null,
                    origin = if (hasRealtime && originStop == null) leg.origin else leg.origin.applyStopTimeUpdate(
                        departureDelay = originStop?.departure?.delay
                    ),
                    destination = if (hasRealtime && destinationStop == null) leg.destination else leg.destination.applyStopTimeUpdate(
                        arrivalDelay = destinationStop?.arrival?.delay
                    ),
                    stopSequence = leg.stopSequence.map { stop ->
                        val stopUpdate = stopList.firstOrNull { it.stopId == stop.id }
                        if (hasRealtime && stopUpdate == null) stop else stop.applyStopTimeUpdate(
                            departureDelay = stopUpdate?.departure?.delay,
                            arrivalDelay = stopUpdate?.arrival?.delay
                        )
                    }
                )
            }
        )
    }

    private fun findRealtimeLeg(realtimes: List<FeedMessage>, id: String?): FeedEntity? {
        if (!id.isNullOrEmpty()) {
            for (realtime in realtimes) {
                for (leg in realtime.entityList) {
                    if (leg.tripUpdate.trip.tripId == id) {
                        return leg
                    }
                }
            }
        }
        return null
    }
}
