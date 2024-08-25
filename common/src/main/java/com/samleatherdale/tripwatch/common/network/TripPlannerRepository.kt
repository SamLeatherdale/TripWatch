package com.samleatherdale.tripwatch.common.network

import com.samleatherdale.tripwatch.common.model.GenericStopFinderResponse
import com.samleatherdale.tripwatch.common.model.ScheduledTripSettings
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney


interface TripPlannerRepository {
    suspend fun getTrips(
        tripCount: Int,
        fromStop: String,
        toStop: String,
        excludedModes: Set<String>,
        scheduleSettings: ScheduledTripSettings?
    ): List<TripPlannerJourney>

    suspend fun getStopDepartures(
        stopId: String,
        excludedModes: Set<String>,
        scheduleSettings: ScheduledTripSettings?,
    ): List<TripPlannerJourney>

    suspend fun getStops(search: String, excludedModes: Set<String>): GenericStopFinderResponse
    suspend fun getStopsByLocation(
        latitude: String,
        longitude: String,
        excludedModes: Set<String>
    ): GenericStopFinderResponse
}