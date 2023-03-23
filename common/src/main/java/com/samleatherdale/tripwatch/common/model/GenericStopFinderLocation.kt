package com.samleatherdale.tripwatch.common.model

import kotlinx.serialization.Serializable
import java.util.regex.Pattern

@Serializable
open class GenericStopFinderLocation(
    val id: String,
    val name: String,
    open val transportModes: List<Int>
) {
    fun shortName() = shortName(name)

    companion object {
        fun shortName(name: String): String {
            var parts = name.split(Pattern.compile(", ?"))
            parts = parts.toSet().toList()
            parts = parts.filterIndexed { index, s ->
                for (i in 0 until index) {
                    if (parts[i].contains(s)) {
                        return@filterIndexed false
                    }
                }
                return@filterIndexed true
            }
            return parts.joinToString(", ")
        }

        fun fromStopSequence(stop: TripPlannerStop) =
            GenericStopFinderLocation(stop.id, stop.name, stop.productClasses)
    }
}

class MutableStopFinderLocation(
    id: String, name: String, override val transportModes: MutableList<Int>,
) : GenericStopFinderLocation(id, name, transportModes)