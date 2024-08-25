package com.samleatherdale.tripwatch.common.network

import com.samleatherdale.tripwatch.common.model.TripPlannerJourney

class NoopRealtimeRepository : RealtimeRepository {
    override suspend fun getRealtimeForTrips(journeys: List<TripPlannerJourney>): List<TripPlannerJourney> {
        return journeys
    }
}