package com.samleatherdale.tripwatch.common.model

import kotlinx.serialization.Serializable

@Serializable
open class GenericStopFinderLocation(
    val id: String,
    val name: String,
    open val transportModes: List<Int>
)

class MutableStopFinderLocation(
    id: String, name: String, override val transportModes: MutableList<Int>,
) : GenericStopFinderLocation(id, name, transportModes)