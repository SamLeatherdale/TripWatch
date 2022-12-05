package com.samleatherdale.trainwatch.network

import android.util.Log
import com.samleatherdale.trainwatch.model.TripPlannerJourney
import com.samleatherdale.trainwatch.presentation.viewmodel.StopFinderFilteredResponse

interface TFNSWApiRepository {
    suspend fun getTrips(
        tripCount: Int,
        fromStop: String,
        toStop: String,
        trainsOnly: Boolean
    ): List<TripPlannerJourney>

    suspend fun getStops(search: String, trainsOnly: Boolean): StopFinderFilteredResponse
}

const val TFNSWApiVersion = "10.4.18.18"

class NetworkTFNSWApiRepository(
    private val apiService: TFNSWApiService,
) : TFNSWApiRepository {

    override suspend fun getTrips(
        tripCount: Int,
        fromStop: String,
        toStop: String,
        trainsOnly: Boolean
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
        val response = apiService.getTrips(options)
        val journeys = if (trainsOnly) {
            response.journeys.filter {
                it.isDepartureInFuture()
            }
        } else {
            response.journeys
        }
        return journeys
    }

    override suspend fun getStops(search: String, trainsOnly: Boolean): StopFinderFilteredResponse {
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
        return StopFinderFilteredResponse(
            locations = locations,
            initialLength = response.locations.size,
        )
    }
}
