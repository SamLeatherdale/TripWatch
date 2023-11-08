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
    val isSavedTrip: Boolean = false,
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
            formatTime(context),
            formatDate()
        ).joinToString(" ")
    }

    fun printDateTime(context: Context): String {
        return listOfNotNull(formatDate(), formatTime(context))
            .joinToString(" ")
    }

    private fun formatDate() =
        date?.let { DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT).format(date) }

    private fun formatTime(context: Context) = time?.let { formatUserTime(context, time, true) }

    fun getDateTime(): LocalDateTime = LocalDateTime.of(
        date ?: LocalDate.now(),
        time ?: LocalTime.now()
    ).let { if (isSavedTrip) it.minusMinutes(2) else it }

    fun getDepartLabel() = if (isDeparture) "Depart" else "Arrive"
    fun getDepartLabelLong() = if (isDeparture) "Departure" else "Arrival"
}

fun ScheduledTripSettings?.isScheduleActive(): Boolean {
    return this?.isActive ?: false
}
