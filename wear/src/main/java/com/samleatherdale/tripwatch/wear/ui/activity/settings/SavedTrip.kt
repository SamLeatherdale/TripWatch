package com.samleatherdale.tripwatch.wear.ui.activity.settings

import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.util.LocalDateTimeSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

@Serializable
data class SavedTrip(
    val origin: GenericStopFinderLocation,
    val destination: GenericStopFinderLocation,
    /** When the trip was created */
    @Serializable(with = LocalDateTimeSerializer::class)
    val added: LocalDateTime = LocalDateTime.now(),
    /** The last time the trip was selected */
    @Serializable(with = LocalDateTimeSerializer::class)
    val modified: LocalDateTime = LocalDateTime.now(),
) {
    fun getId(): String {
        return "${origin.id},${destination.id}"
    }
}