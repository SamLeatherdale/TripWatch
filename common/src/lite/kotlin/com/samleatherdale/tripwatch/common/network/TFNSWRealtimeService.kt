package com.samleatherdale.tripwatch.common.network

import com.google.transit.realtime.GtfsRealtimeTrains
import com.samleatherdale.tripwatch.common.model.RealtimeProxyBody
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.QueryMap

interface TFNSWRealtimeService {
    @POST("/api")
    suspend fun getRealtime(
        @QueryMap options: Map<String, String>,
        @Body body: RealtimeProxyBody
    ): GtfsRealtimeTrains.ApiResponse
}