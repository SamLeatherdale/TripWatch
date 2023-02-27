package com.samleatherdale.tripwatch.common.model

import kotlinx.serialization.Serializable

@Serializable
open class SavedTripPlannerJourney(
    val journey: TripPlannerJourney,
    val originId: String,
    val destinationId: String,
    val excludedModes: Set<String>,
    val scheduleSettings: ScheduledTripSettings
)

class MockSavedTripPlannerJourney(
    journey: TripPlannerJourney = getTripPlannerResponseExample().first()
) :
    SavedTripPlannerJourney(
        journey,
        "",
        "",
        setOf(),
        ScheduledTripSettings()
    )