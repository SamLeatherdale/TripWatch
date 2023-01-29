package com.samleatherdale.tripwatch.common.model

import kotlinx.serialization.Serializable
import java.time.ZonedDateTime

@Serializable
open class SavedTripPlannerJourney(
    open val realtimeId: String,
    val originId: String,
    val destinationId: String,
    val excludedModes: Set<String>,
    val timestampEpochMilli: Long = ZonedDateTime.now().toInstant().toEpochMilli()
)

data class MockSavedTripPlannerJourney(
    override val realtimeId: String = ""
) : SavedTripPlannerJourney(realtimeId, "", "", setOf())