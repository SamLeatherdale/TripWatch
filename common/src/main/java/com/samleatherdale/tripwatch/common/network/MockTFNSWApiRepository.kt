package com.samleatherdale.tripwatch.common.network

import com.samleatherdale.tripwatch.common.model.*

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
        savedTrip: SavedTripPlannerJourney?,
        scheduledTrip: ScheduledTripSettings?,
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