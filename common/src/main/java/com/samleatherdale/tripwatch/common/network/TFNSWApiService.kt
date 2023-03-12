package com.samleatherdale.tripwatch.common.network

import com.google.transit.realtime.GtfsRealtimeTrains.FeedMessage
import com.samleatherdale.tripwatch.common.model.CoordResponse
import com.samleatherdale.tripwatch.common.model.StopFinderResponse
import com.samleatherdale.tripwatch.common.model.TripPlannerResponse
import retrofit2.http.GET
import retrofit2.http.QueryMap

interface TFNSWApiService {
    @GET("v1/tp/trip")
    suspend fun getTrips(@QueryMap options: Map<String, String>): TripPlannerResponse

    @GET("v1/tp/stop_finder")
    suspend fun getStops(@QueryMap options: Map<String, String>): StopFinderResponse

    @GET("v1/tp/coord")
    suspend fun getStopsByLocation(@QueryMap options: Map<String, String>): CoordResponse
}

interface TFNSWRealtimeService {
    @GET("v2/gtfs/realtime/sydneytrains")
    suspend fun getRealtimeTrains(): FeedMessage

    @GET("v1/gtfs/realtime/metro")
    suspend fun getRealtimeMetro(): FeedMessage

    @GET("v1/gtfs/realtime/buses")
    suspend fun getRealtimeBuses(): FeedMessage

    @GET("v1/gtfs/realtime/ferries/sydneyferries")
    suspend fun getRealtimeFerries(): FeedMessage

    @GET("v1/gtfs/realtime/lightrail/cbdandsoutheast")

    suspend fun getRealtimeLightRail(): FeedMessage
}