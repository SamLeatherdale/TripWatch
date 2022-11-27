package com.samleatherdale.trainwatch.network

import com.samleatherdale.trainwatch.model.TripPlannerResponse
import retrofit2.http.GET
import retrofit2.http.QueryMap

interface TFNSWApiService {
    @GET("tp/trip")
    suspend fun getTrips(@QueryMap options: Map<String, String>): TripPlannerResponse
}