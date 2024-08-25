package com.samleatherdale.tripwatch.common.network

import com.samleatherdale.tripwatch.common.model.TripPlannerJourney

interface RealtimeRepository {
    suspend fun getRealtimeForTrips(journeys: List<TripPlannerJourney>): List<TripPlannerJourney>
}