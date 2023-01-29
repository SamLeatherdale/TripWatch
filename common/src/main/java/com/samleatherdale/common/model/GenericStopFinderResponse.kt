package com.samleatherdale.common.model

data class GenericStopFinderResponse(
    val locations: List<GenericStopFinderLocation>,
    val initialLength: Int,
)