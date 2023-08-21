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
) {
    fun shortName() = formatStationName(name, true)
    fun shortNameParts(): Pair<String, String?> {
        val parts = shortName().split(", ")
        return if (parts.size == 1) {
            Pair(parts[0], null)
        } else {
            Pair(parts.first(), parts.takeLast(parts.size - 1).joinToString(", "))
        }
    }

    fun toggleStarred() = this.copy(isStarred = !this.isStarred)

    fun getTransportMode() = getTransportMode(this.transportModes)

    companion object {
        fun shortName(name: String): String {
            val parts = name.split(Pattern.compile(", ?")).toSet()
            val removed = mutableSetOf<String>()
            var newParts = parts.toList()
            parts.forEach {
                it.takeUnless { removed.contains(it) }?.let { part ->
                    newParts = newParts.filter { s ->
                        val remove = part != s && part.contains(s)
                        if (remove) {
                            removed.add(s)
                        }
                        !remove
                    }
                }
            }
            return newParts.joinToString(", ")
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