package com.samleatherdale.trainwatch.network

import android.location.Location
import android.util.Log
import com.samleatherdale.trainwatch.model.*
import com.samleatherdale.trainwatch.presentation.viewmodel.GenericStopFinderResponse
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

interface TFNSWApiRepository {
    suspend fun getTrips(
        tripCount: Int,
        fromStop: String,
        toStop: String,
        trainsOnly: Boolean,
        savedTrip: SavedTripPlannerJourney? = null
    ): List<TripPlannerJourney>

    suspend fun getTripsBySaved(savedTrip: SavedTripPlannerJourney): List<TripPlannerJourney>
    suspend fun getStops(search: String, trainsOnly: Boolean): GenericStopFinderResponse
    suspend fun getStopsByLocation(
        latitude: String,
        longitude: String,
        trainsOnly: Boolean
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
        trainsOnly: Boolean,
        savedTrip: SavedTripPlannerJourney?
    ): List<TripPlannerJourney> {
        Log.v("NetworkAPIRequest getTrips", "$fromStop -> $toStop")
        var options = mapOf(
            "version" to TFNSWApiVersion,
            "outputFormat" to "rapidJSON",
            "TfNSWTR" to "true",
            "type_origin" to "stop",
            "name_origin" to fromStop,
            "type_destination" to "stop",
            "name_destination" to toStop,
            "calcNumberOfTrips" to tripCount.toString(),
        )
        if (trainsOnly) {
            val onlyTrainOptions = mapOf(
                "excludedMeans" to "checkbox",
                "exclMOT_4" to "1",
                "exclMOT_5" to "1",
                "exclMOT_7" to "1",
                "exclMOT_9" to "1",
                "exclMOT_11" to "1",
            )
            options = options + onlyTrainOptions
        }
        if (savedTrip != null) {
            val date =
                LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(savedTrip.timestampEpochMilli),
                    ZoneId.systemDefault()
                ).minusMinutes(SavedTripBufferMins)
            val dateStr = DateTimeFormatter.ofPattern("yyyyMMdd").format(date)
            val timeStr = DateTimeFormatter.ofPattern("HHmm").format(date)
            val dateTimeOptions = mapOf(
                "depArrMacro" to "dep",
                "itdDate" to dateStr,
                "itdTime" to timeStr,
            )
            options = options + dateTimeOptions
        }
        val response = apiService.getTrips(options)
        val journeys = if (trainsOnly && !options.containsKey("itdDate")) {
            response.journeys.filter {
                it.isDepartureInFuture()
            }
        } else {
            response.journeys
        }
        return journeys
    }

    override suspend fun getTripsBySaved(savedTrip: SavedTripPlannerJourney): List<TripPlannerJourney> {
        return getTrips(
            tripCount = SavedTripBufferCount,
            fromStop = savedTrip.originId,
            toStop = savedTrip.destinationId,
            trainsOnly = savedTrip.trainsOnly,
            savedTrip = savedTrip
        )
    }

    override suspend fun getStops(search: String, trainsOnly: Boolean): GenericStopFinderResponse {
        val response = apiService.getStops(
            mapOf(
                "version" to TFNSWApiVersion,
                "outputFormat" to "rapidJSON",
                "TfNSWSF" to "true",
                "type_sf" to "stop",
                "name_sf" to search
            )
        )
        var locations = if (trainsOnly) {
            response.locations.filter {
                it.isTrainStation()
            }
        } else {
            response.locations
        }
        locations = locations.sortedByDescending { it.productClasses.size }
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
        trainsOnly: Boolean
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
                locations[stopId] ?: MutableStopFinderLocation(stopId, name, mutableListOf())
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
        var locList = locations.map { it.value }
        if (trainsOnly) {
            locList = locList.filter { it.transportModes.contains(TransportMode.TRAIN.value) }
        }
        return GenericStopFinderResponse(
            locations = locList,
            initialLength = response.locations.size,
        )
    }
}
