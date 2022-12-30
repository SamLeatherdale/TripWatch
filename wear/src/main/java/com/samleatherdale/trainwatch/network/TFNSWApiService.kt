package com.samleatherdale.trainwatch.network

import com.samleatherdale.trainwatch.model.CoordResponse
import com.samleatherdale.trainwatch.model.StopFinderResponse
import com.samleatherdale.trainwatch.model.TripPlannerResponse
import retrofit2.http.GET
import retrofit2.http.QueryMap

interface TFNSWApiService {
    @GET("tp/trip")
    suspend fun getTrips(@QueryMap options: Map<String, String>): TripPlannerResponse

    @GET("tp/stop_finder")
    suspend fun getStops(@QueryMap options: Map<String, String>): StopFinderResponse

    @GET("tp/coord")
    suspend fun getStopsByLocation(@QueryMap options: Map<String, String>): CoordResponse
}