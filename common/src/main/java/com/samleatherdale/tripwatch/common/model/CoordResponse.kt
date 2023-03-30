package com.samleatherdale.tripwatch.common.model

import kotlinx.serialization.Serializable

@Serializable
data class CoordResponse(
    val locations: List<CoordLocation>
)

@Serializable
data class CoordLocation(
    val id: String,
    val name: String,
    val type: String,
    val productClasses: List<Int> = listOf(),
    val parent: CoordLocationParent? = null,
    val properties: CoordLocationProperties? = null,
)

@Serializable
data class CoordLocationParent(
    val id: String,
    val name: String,
)

@Serializable
data class CoordLocationProperties(
    val STOP_GLOBAL_ID: String? = null,
    val STOP_AREA_NAME: String? = null,
    val STOP_NAME_WITH_PLACE: String? = null
)