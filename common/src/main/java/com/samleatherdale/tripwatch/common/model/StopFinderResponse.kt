package com.samleatherdale.tripwatch.common.model

import kotlinx.serialization.Serializable

@Serializable
data class StopFinderResponse(
    val locations: List<StopFinderLocation>
)

@Serializable
data class StopFinderLocation(
    val id: String,
    val name: String,
    val disassembledName: String,
    val type: String,
    val matchQuality: Int,
    val productClasses: List<Int> = listOf(),
)
