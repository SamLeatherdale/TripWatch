package com.samleatherdale.tripwatch.common.model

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

    fun applyStopUpdate(
        stopSelectType: StopSelectType,
        stopIdx: Int,
        newStop: GenericStopFinderLocation
    ): SavedTrip {
        if (stopSelectType == StopSelectType.NEW_STOP) {
            return this.copy(
                // Insert new stop at the given index
                // TODO Support destination insertion
                stops = stops.toMutableList().apply { add(stopIdx, newStop) },
                modified = LocalDateTime.now()
            )
        }
        return this.copy(
            origin = if (stopSelectType == StopSelectType.ORIGIN) newStop else origin,
            destination = if (stopSelectType == StopSelectType.DESTINATION) newStop else destination,
            stops = stops.mapIndexed { index, stop ->
                if (stopSelectType == StopSelectType.EDIT_STOP && index == stopIdx) newStop else stop
            },
            modified = LocalDateTime.now()
        )
    }

    fun print() = "${origin.shortName()} to ${destination.shortName()}${
        if (stops.isNotEmpty()) " (via ${
            stops.joinToString(separator = ", ") { it.shortName() }
        })" else ""
    }"

    fun removeStop(stopSelectType: StopSelectType, stopIdx: Int): SavedTrip {
        return this.copy(
            // Can never remove origin
            // TODO: Handle removing destination
            destination = if (stopSelectType == StopSelectType.DESTINATION) destination else destination,
            stops = stops.filterIndexed { index, _ -> index != stopIdx },
            modified = LocalDateTime.now()
        )
    }

    fun reverseStops(): SavedTrip {
        return this.copy(
            origin = destination,
            destination = origin,
            stops = stops.reversed(),
            modified = LocalDateTime.now()
        )
    }

    fun getId(): String {
        return getStopList().joinToString(separator = ",") { it.id }
    }

    fun getStopLabel(stopSelectType: StopSelectType, stopIdx: Int): String {
        return when (stopSelectType) {
            StopSelectType.ORIGIN -> "Origin"
            StopSelectType.DESTINATION -> "Destination"
            StopSelectType.EDIT_STOP -> "Stop ${stopIdx + 1}"
            StopSelectType.NEW_STOP -> {
                "Stop ${stopIdx + 1}"
            }
        }
    }
}