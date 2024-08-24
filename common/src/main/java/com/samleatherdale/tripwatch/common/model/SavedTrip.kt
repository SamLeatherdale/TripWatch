package com.samleatherdale.tripwatch.common.model

import androidx.annotation.Keep
import androidx.compose.ui.graphics.vector.ImageVector
import com.samleatherdale.tripwatch.common.myiconpack.Change
import com.samleatherdale.tripwatch.common.myiconpack.LineEnd
import com.samleatherdale.tripwatch.common.myiconpack.LineStart
import com.samleatherdale.tripwatch.common.myiconpack.Warning
import com.samleatherdale.tripwatch.common.util.LocalDateTimeSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

@Serializable
data class SavedTrip(
    val stops: List<GenericStopFinderLocation>,
    /** When the trip was created */
    @Serializable(with = LocalDateTimeSerializer::class)
    val added: LocalDateTime = LocalDateTime.now(),
    /** The last time the trip was selected */
    @Serializable(with = LocalDateTimeSerializer::class)
    val modified: LocalDateTime = LocalDateTime.now(),
    // From imported trip
    val srcName: String? = null,
    val dstName: String? = null,
    val uuid: String? = null
) {
    val origin: GenericStopFinderLocation
        get() = stops.first()
    val destination: GenericStopFinderLocation?
        get() = stops.last().takeUnless { stops.size == 1 }

    fun isDepartureOnly(): Boolean {
        return stops.size == 1
    }

    fun hasChangeovers(): Boolean {
        return stops.size > 2
    }

    fun applyStopUpdate(
        stopSelectType: StopSelectType,
        stopIdx: Int,
        newStop: GenericStopFinderLocation
    ): SavedTrip {
        val stops = if (stopSelectType == StopSelectType.NEW_STOP) {
            stops.toMutableList().apply { add(stopIdx + 1, newStop) }
        } else {
            stops.mapIndexed { index, stop ->
                if (index == stopIdx) newStop else stop
            }
        }
        return this.copy(
            stops = stops,
            modified = LocalDateTime.now()
        )
    }

    fun toLabel() = destination?.let { dest ->
        "${origin.shortName()} to ${dest.shortName()}${
            if (hasChangeovers()) " (via ${
                stops.joinToString(separator = ", ") { it.shortName() }
            })" else ""
        }"
    } ?: "Departures from ${origin.shortName()}"

    fun removeStop(stopIdx: Int): SavedTrip {
        if (stops.size == 1) {
            throw IllegalArgumentException("Cannot remove the last stop")
        }
        return this.copy(
            stops = stops.filterIndexed { index, _ -> index != stopIdx },
            modified = LocalDateTime.now()
        )
    }

    fun reverseStops(): SavedTrip {
        return this.copy(
            stops = stops.reversed().map {
                val reversed = !it.isReversed
                val id = if (reversed) it.idReverse ?: it.idForward else it.idForward
                val name = if (reversed) it.nameReverse ?: it.nameForward else it.nameForward
                it.copy(
                    id = id,
                    name = name,
                    isReversed = reversed
                )
            },
            modified = LocalDateTime.now()
        )
    }

    fun getId(): String {
        return stops.joinToString(separator = ",") { it.id }
    }

    fun getStopType(stopIdx: Int, stops: List<*> = this.stops): TripStopType {
        return when {
            stopIdx == 0 -> TripStopType.ORIGIN
            stopIdx < stops.lastIndex -> TripStopType.STOP
            else -> TripStopType.DESTINATION
        }
    }

    fun getNewStopType(stopIdx: Int): TripStopType {
        return getStopType(stopIdx, stops.toMutableList()
            .apply { add(stopIdx, GenericStopFinderLocation("", "", listOf())) }
        )
    }

    fun getStopIcon(stopIdx: Int): ImageVector {
        val stop = stops[stopIdx]
        if (!stop.isSupported()) {
            return Warning
        }
        return getStopType(stopIdx).icon
    }

    fun getStopLabel(stopIdx: Int): String {
        return getStopType(stopIdx).getLabel(stopIdx)
    }

    fun getNewStopLabel(stopIdx: Int): String {
        return getNewStopType(stopIdx).getLabel(stopIdx)
    }
}

// https://issuetracker.google.com/issues/358137294
@Keep
enum class StopSelectType(val label: String) {
    NEW_STOP("New"),
    EDIT_STOP("Edit")
}

// https://issuetracker.google.com/issues/358137294
@Keep
enum class TripStopType(val icon: ImageVector) {
    ORIGIN(LineStart),
    DESTINATION(LineEnd),
    STOP(Change);

    fun getLabel(stopIdx: Int): String {
        return when (this) {
            ORIGIN -> "Origin"
            DESTINATION -> "Destination"
            STOP -> "Stop $stopIdx"
        }
    }
}

@Deprecated("Use SavedTrip instead")
@Serializable
data class LegacySavedTrip(
    val origin: GenericStopFinderLocation,
    val stops: List<GenericStopFinderLocation> = listOf(),
    val destination: GenericStopFinderLocation,
    @Serializable(with = LocalDateTimeSerializer::class)
    val added: LocalDateTime = LocalDateTime.now(),
    @Serializable(with = LocalDateTimeSerializer::class)
    val modified: LocalDateTime = LocalDateTime.now(),
) {
    fun toSavedTrip(): SavedTrip {
        return SavedTrip(
            stops = listOf(origin) + stops + destination,
            added = added,
            modified = modified
        )
    }
}
