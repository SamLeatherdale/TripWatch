package com.samleatherdale.tripwatch.wear.ui.activity.settings

import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.util.LocalDateTimeSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

@Serializable
data class SavedTrip(
    val origin: GenericStopFinderLocation,
    val destination: GenericStopFinderLocation,
    val stops: List<GenericStopFinderLocation> = listOf(),
    /** When the trip was created */
    @Serializable(with = LocalDateTimeSerializer::class)
    val added: LocalDateTime = LocalDateTime.now(),
    /** The last time the trip was selected */
    @Serializable(with = LocalDateTimeSerializer::class)
    val modified: LocalDateTime = LocalDateTime.now(),
) {
    private fun getStopList(): List<GenericStopFinderLocation> {
        return listOf(origin) + stops + listOf(destination)
    }

    fun getId(): String {
        return getStopList().joinToString(separator = ",") { it.id }
    }
}