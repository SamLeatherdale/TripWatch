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
    companion object {
        fun fromNow() = ScheduledTripSettings(
            date = LocalDate.now(),
            time = LocalTime.now()
        )
    }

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

    fun formatTime(context: Context) = time?.let { formatUserTime(context, time, true) }

    fun getDateTime(): LocalDateTime = LocalDateTime.of(
        date ?: LocalDate.now(),
        time ?: LocalTime.now()
    )


    fun getDepartLabel() = if (isDeparture) "Depart" else "Arrive"
    fun getDepartLabelLong() = if (isDeparture) "Departure" else "Arrival"
    fun applyGetMore(getMore: Int?): ScheduledTripSettings {
        return if (getMore != null) {
            val dateTime = getDateTime().plusMinutes(getMore.toLong())
            copy(
                time = dateTime.toLocalTime(),
                date = dateTime.toLocalDate(),
                modified = LocalDateTime.now()
            )
        } else {
            this
        }
    }

    private fun isStale() = date?.isBefore(LocalDate.now().minusDays(1)) ?: false
    fun fixStale() = if (isStale()) copy(date = null) else this

    fun setModified() = copy(modified = LocalDateTime.now())
}

fun ScheduledTripSettings?.isScheduleActive(): Boolean {
    return this?.isActive ?: false
}

fun ScheduledTripSettings?.hasScheduleCustomization(): Boolean {
    if (this == null) return false
    return time != null || date != null || !isDeparture
}

fun ScheduledTripSettings?.isArrivalSchedule(): Boolean {
    return this.isScheduleActive() && this?.isDeparture == false
}

fun getEffectiveSchedule(
    selectedTrip: SavedTripPlannerJourney?,
    scheduledTrip: ScheduledTripSettings?,
): ScheduledTripSettings? {
    return selectedTrip?.scheduleSettings ?: scheduledTrip?.takeIf { it.isActive }
}
