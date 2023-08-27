package com.samleatherdale.tripwatch.common.network

import com.samleatherdale.tripwatch.common.model.GenericStopFinderResponse
import com.samleatherdale.tripwatch.common.model.ScheduledTripSettings
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.common.model.getTripWithLateChangeover

class MockTFNSWApiRepository : TFNSWApiRepository {
    private fun getTrips(): List<TripPlannerJourney> {
        return listOf(
            getTripWithLateChangeover()
        )
    }

    override suspend fun getTrips(
        tripCount: Int,
        fromStop: String,
        toStop: String,
        excludedModes: Set<String>,
        scheduleSettings: ScheduledTripSettings?,
        getMore: Int?
    ): List<TripPlannerJourney> {
        return getTrips()
    }

    override suspend fun getStopDepartures(
        stopId: String,
        excludedModes: Set<String>,
        scheduleSettings: ScheduledTripSettings?,
        getMore: Int?
    ): List<TripPlannerJourney> {
        return getTrips()
    }

    override suspend fun getStops(
        search: String,
        excludedModes: Set<String>
    ): GenericStopFinderResponse {
        return GenericStopFinderResponse(listOf(), 0)
    }

    override suspend fun getStopsByLocation(
        latitude: String,
        longitude: String,
        excludedModes: Set<String>
    ): GenericStopFinderResponse {
        return GenericStopFinderResponse(listOf(), 0)
    }

    override suspend fun getRealtimeForTrips(journeys: List<TripPlannerJourney>): List<TripPlannerJourney> {
        return getTrips()
    }
}