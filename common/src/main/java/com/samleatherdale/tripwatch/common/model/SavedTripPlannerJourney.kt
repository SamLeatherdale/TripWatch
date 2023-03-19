package com.samleatherdale.tripwatch.common.model

import kotlinx.serialization.Serializable

@Serializable
open class SavedTripPlannerJourney(
    var journey: TripPlannerJourney,
    val originId: String,
    val destinationId: String,
    val excludedModes: Set<String>,
    val scheduleSettings: ScheduledTripSettings
) {
    fun init() {
        journey = setHasRealtimeFalse(journey)
    }
}

fun setHasRealtimeFalse(journey: TripPlannerJourney): TripPlannerJourney {
    return journey.copy(
        hasRealtime = false,
        legs = journey.legs.map { leg ->
            leg.copy(
                hasRealtime = false,
                stopSequence = leg.stopSequence.map {
                    it.copy(hasRealtime = false)
                }
            )
        }
    )
}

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