package com.samleatherdale.trainwatch.network

import android.util.Log
import com.samleatherdale.trainwatch.model.TripPlannerResponse

interface TFNSWApiRepository {
    suspend fun getTrips(fromStop: String, toStop: String): TripPlannerResponse
}

class NetworkTFNSWApiRepository(
    private val apiService: TFNSWApiService,
) : TFNSWApiRepository {

    override suspend fun getTrips(
        fromStop: String,
        toStop: String
    ): TripPlannerResponse {
        val response = apiService.getTrips(
            mapOf(
                "outputFormat" to "rapidJSON",
                "type_origin" to "stop",
                "name_origin" to fromStop,
                "type_destination" to "stop",
                "name_destination" to toStop,
                "calcNumberOfTrips" to "3",
                "excludedMeans" to "checkbox",
                "exclMOT_4" to "1",
                "exclMOT_5" to "1",
                "exclMOT_7" to "1",
                "exclMOT_9" to "1",
                "exclMOT_11" to "1",
            )
        )
        val filteredResponse = response.copy(journeys = response.journeys.filter {
            it.isDepartureInFuture()
        })
        Log.v("NetworkAPIRequest", filteredResponse.version)
        return filteredResponse
    }
}
