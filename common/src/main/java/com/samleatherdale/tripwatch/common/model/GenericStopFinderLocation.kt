package com.samleatherdale.tripwatch.common.model

import com.samleatherdale.tripwatch.common.util.formatStationName
import kotlinx.serialization.Serializable
import java.util.regex.Pattern

@Serializable
data class GenericStopFinderLocation(
    val id: String,
    val name: String,
    val transportModes: List<Int>,
    // Added for recent locations
    val isStarred: Boolean = false,
    // Support different settings in reverse mode
    val isReversed: Boolean = false,
    val idForward: String = id,
    val nameForward: String = name,
    val idReverse: String? = null,
    val nameReverse: String? = null,
    // Optional per-stop departing mode exclusions (null = inherit global preference; empty = allow all)
    val excludedModes: Set<String>? = null,
    // True once transportModes has been populated/verified from TfNSW stop_finder
    val modesFetched: Boolean = false,
) {
    fun shortName() = formatStationName(name, true)
    fun simpleNameParts(): Pair<String, String?> {
        val parts = simplifiedName(name).split(", ")
        return if (parts.size == 1) {
            Pair(parts[0], null)
        } else {
            Pair(parts.first(), parts.takeLast(parts.size - 1).joinToString(", "))
        }
    }

    fun toggleStarred() = this.copy(isStarred = !this.isStarred)

    fun getTransportMode() = getTransportMode(this.transportModes)

    fun getColor() = getTransportMode()?.color

    fun isSupported() = isSupportedId(idForward)

    companion object {
        private val TRIPVIEW_AGGREGATE_ID_REGEX = Regex("^10\\d{3}$")

        fun isTripViewAggregateId(id: String): Boolean = TRIPVIEW_AGGREGATE_ID_REGEX.matches(id)

        fun isSupportedId(id: String): Boolean = id.isNotBlank() && !isTripViewAggregateId(id)

        fun shortName(name: String): String {
            val parts = name.split(Pattern.compile(", ?")).toSet().toList()
            return parts.toList().filter {
                !parts.any { other -> it != other && other.contains(it) }
            }.joinToString(", ")
        }

        fun simplifiedName(name: String): String {
            val parts = name.split(Pattern.compile(", ?")).toSet().toList()
            return parts.toList().filterIndexed { index, it ->
                index == 0 || !parts.subList(1, parts.size)
                    .any { other -> it != other && other.contains(it) }
            }.joinToString(", ")
        }

        fun fromStopSequence(stop: TripPlannerStop) =
            GenericStopFinderLocation(stop.id, stop.name, stop.productClasses)

        fun sortStops(stops: List<GenericStopFinderLocation>): List<GenericStopFinderLocation> {
            return stops.sortedWith(Comparator { o1, o2 ->
                if (o1.isStarred != o2.isStarred) {
                    return@Comparator if (o1.isStarred) -1 else 1
                }
                return@Comparator 0
            })
        }
    }
}

data class MutableStopFinderLocation(
    val id: String, val name: String, val transportModes: MutableList<Int>,
) {
    fun toGeneric(): GenericStopFinderLocation {
        return GenericStopFinderLocation(id, name, transportModes)
    }
}