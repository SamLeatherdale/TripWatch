package com.samleatherdale.tripwatch.common.model

import kotlinx.serialization.Serializable

@Serializable
open class SavedTripPlannerJourney {
    var journey: TripPlannerJourney
    val originId: String
    val destinationId: String
    val excludedModes: Set<String>
    val scheduleSettings: ScheduledTripSettings

    constructor(
        journey: TripPlannerJourney,
        originId: String,
        destinationId: String,
        excludedModes: Set<String>,
        scheduleSettings: ScheduledTripSettings
    ) {
        this.journey = setSavedJourneyFields(journey)
        this.originId = originId
        this.destinationId = destinationId
        this.excludedModes = excludedModes
        this.scheduleSettings = scheduleSettings
    }
}

fun setSavedJourneyFields(journey: TripPlannerJourney): TripPlannerJourney {
    return journey.copy(
        fromApi = false,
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