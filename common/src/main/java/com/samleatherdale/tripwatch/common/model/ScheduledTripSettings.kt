package com.samleatherdale.tripwatch.common.model

import com.samleatherdale.tripwatch.common.util.LocalDateSerializer
import com.samleatherdale.tripwatch.common.util.LocalTimeSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.LocalTime

@Serializable
data class ScheduledTripSettings(
    val isActive: Boolean = true,
    val isDeparture: Boolean = true,
    @Serializable(with = LocalDateSerializer::class)
    val date: LocalDate? = null,
    @Serializable(with = LocalTimeSerializer::class)
    val time: LocalTime? = null,
)