package com.samleatherdale.tripwatch.common.network

import android.util.Log
import com.samleatherdale.tripwatch.common.model.*
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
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
}

const val TFNSWApiVersion = "10.5.17.3"
const val SavedTripBufferMins = 10L
const val SavedTripBufferCount = 4

class NetworkTFNSWApiRepository(
    private val apiService: TFNSWApiService,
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

        if (savedTrip != null) {
            val dateTime =
                LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(savedTrip.timestampEpochMilli),
                    ZoneId.systemDefault()
                ).minusMinutes(SavedTripBufferMins)
            options += getDateTimeOptions(dateTime = dateTime)
        } else if (scheduledTrip?.isActive == true) {
            options += getDateTimeOptions(settings = scheduledTrip)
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
        if (settings.date != null) {
            options["itdDate"] = DateTimeFormatter.ofPattern("yyyyMMdd").format(settings.date)
        }
        if (settings.time != null) {
            options["itdTime"] = DateTimeFormatter.ofPattern("HHmm").format(settings.time)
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
}
