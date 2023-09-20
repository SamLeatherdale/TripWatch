package com.samleatherdale.tripwatch.common.model

import android.content.Context
import com.samleatherdale.tripwatch.common.util.LocalDateTimeSerializer
import com.samleatherdale.tripwatch.common.util.ZonedDateTimeSerializer
import com.samleatherdale.tripwatch.common.util.formatStationName
import com.samleatherdale.tripwatch.common.util.formatUserTime
import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.time.ZonedDateTime

@Serializable
data class AlarmSettings(
    /** Alarm fields */
    val isActive: Boolean = false,
    var isDeparture: Boolean = true,
    val offsetMinutes: Int = 10,

    /** Trip fields */
    val alarmId: String = "",
    val tripId: String = "",
    val legIdx: Int? = null,
    val fromName: String = "",
    val toName: String = "",
    /** Time of the event, either departure or arrival */
    @Serializable(with = ZonedDateTimeSerializer::class)
    val eventTime: ZonedDateTime = ZonedDateTime.now(),

    /** Internal fields */
    @Serializable(with = LocalDateTimeSerializer::class)
    val modified: LocalDateTime = LocalDateTime.now(),
    /** Whether the alarm has been triggered, set by AlarmBroadcastReceiver */
    val hasAlerted: Boolean = false,
) {
    fun create(
        minutes: Int,
        isDeparture: Boolean,
        trip: TripPlannerJourney,
        leg: TripPlannerLeg?
    ): AlarmSettings {
        return this.toggleActive(true)
            .setIsDeparture(isDeparture)
            .setMinutes(minutes)
            .setTrip(trip, leg)
    }

    fun toggleActive(active: Boolean) = copy(isActive = active, modified = LocalDateTime.now())

    private fun setIsDeparture(isDeparture: Boolean): AlarmSettings {
        return copy(isDeparture = isDeparture)
    }

    private fun setMinutes(minutes: Int): AlarmSettings {
        return copy(
            offsetMinutes = minutes,
            modified = LocalDateTime.now()
        )
    }

    fun setTrip(trip: TripPlannerJourney, leg: TripPlannerLeg?): AlarmSettings {
        val segment = leg ?: trip
        val compareToTime = if (isDeparture) segment.getDepartureEst() else segment.getArrivalEst()
        return copy(
            alarmId = listOf(trip.getId(), leg?.legIndex).filterNot { it == null }
                .joinToString("|"),
            tripId = trip.getId(),
            legIdx = leg?.legIndex,
            fromName = formatStationName(segment.getFromName(), true),
            toName = formatStationName(segment.getToName(), true),
            eventTime = compareToTime,
            modified = LocalDateTime.now()
        )
    }

    fun getAlarmTime(): ZonedDateTime {
        return eventTime.minusMinutes(offsetMinutes.toLong())
    }

    fun setHasAlerted(hasAlerted: Boolean): AlarmSettings {
        return copy(hasAlerted = hasAlerted, modified = LocalDateTime.now())
    }

    fun fromLastAlarm(alarm: AlarmSettings?): AlarmSettings {
        if (alarm == null) return this
        return copy(
            offsetMinutes = alarm.offsetMinutes,
            isDeparture = alarm.isDeparture,
        )
    }

    fun primaryLabel(): String {
        return "${if (isDeparture) "Depart" else "Arrival"} alarm"
    }

    fun secondaryLabel(context: Context): String {
        return "${offsetMinutes}m / ${formatUserTime(context, getAlarmTime(), true)}"
    }

    private fun getEventTime(context: Context): String {
        return formatUserTime(
            context,
            eventTime,
            true
        )
    }

    private fun getDepartLabelPlural() = if (isDeparture) "departs" else "arrives"
    fun getNotificationMessage(context: Context) =
        "Your ${if (legIdx != null) "trip leg" else "trip"} " +
                "from $fromName to $toName ${getDepartLabelPlural()} " +
                "in $offsetMinutes minute${if (offsetMinutes != 1) "s" else ""} " +
                "(${getEventTime(context)})"

    fun removeFromList(list: List<AlarmSettings>): List<AlarmSettings> =
        list.filter { it.alarmId != alarmId }
}