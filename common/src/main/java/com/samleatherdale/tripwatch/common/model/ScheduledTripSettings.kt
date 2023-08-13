package com.samleatherdale.tripwatch.common.model

import android.content.Context
import com.samleatherdale.tripwatch.common.util.LocalDateSerializer
import com.samleatherdale.tripwatch.common.util.LocalDateTimeSerializer
import com.samleatherdale.tripwatch.common.util.LocalTimeSerializer
import com.samleatherdale.tripwatch.common.util.formatUserTime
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
    fun print(context: Context): String {
        return listOfNotNull(
            getDepartLabel(),
            if (time == null && date == null) "now" else null,
            time?.let { formatUserTime(context, time, true) },
            date?.let { DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT).format(date) },
        ).joinToString(" ")
    }

    fun getDateTime(): LocalDateTime = LocalDateTime.of(
        date ?: LocalDate.now(),
        time ?: LocalTime.now()
    )

    fun getDepartLabel() = if (isDeparture) "Depart" else "Arrive"
    fun getDepartLabelLong() = if (isDeparture) "Departure" else "Arrival"
}

fun ScheduledTripSettings?.isScheduleActive(): Boolean {
    return this?.isActive ?: false
}