package com.samleatherdale.tripwatch.common.model

import com.samleatherdale.tripwatch.common.util.LocalDateSerializer
import com.samleatherdale.tripwatch.common.util.LocalDateTimeSerializer
import com.samleatherdale.tripwatch.common.util.LocalTimeSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Serializable
data class ScheduledTripSettings(
    val isActive: Boolean = true,
    val isDeparture: Boolean = true,
    @Serializable(with = LocalDateTimeSerializer::class)
    val modified: LocalDateTime = LocalDateTime.now(),
    @Serializable(with = LocalDateSerializer::class)
    val date: LocalDate? = null,
    @Serializable(with = LocalTimeSerializer::class)
    val time: LocalTime? = null,
) {
    fun print(): String {
        return listOfNotNull(
            if (isDeparture) "Depart" else "Arrive",
            if (time == null && date == null) "now" else null,
            time?.let { DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).format(time) },
            date?.let { DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT).format(date) },
        ).joinToString(" ")
    }

}