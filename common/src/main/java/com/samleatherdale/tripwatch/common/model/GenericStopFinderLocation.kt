package com.samleatherdale.tripwatch.common.model

import kotlinx.serialization.Serializable
import java.util.regex.Pattern

@Serializable
open class GenericStopFinderLocation(
    val id: String,
    val name: String,
    open val transportModes: List<Int>
) {
    fun shortName(): String {
        val parts = name.split(Pattern.compile(", ?"))
        return parts.toSet().toList().joinToString(", ")
    }

    companion object {
        fun fromStopSequence(stop: TripPlannerStop) =
            GenericStopFinderLocation(stop.id, stop.name, stop.productClasses)
    }
}

class MutableStopFinderLocation(
    id: String, name: String, override val transportModes: MutableList<Int>,
) : GenericStopFinderLocation(id, name, transportModes)