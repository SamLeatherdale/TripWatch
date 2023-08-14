package com.samleatherdale.tripwatch.common.model

import android.content.Context
import com.samleatherdale.tripwatch.common.util.LocalDateTimeSerializer
import com.samleatherdale.tripwatch.common.util.ZonedDateTimeSerializer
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
    val tripId: String = "",
    val fromName: String = "",
    val toName: String = "",
    /** Time of the event, either departure or arrival */
    @Serializable(with = ZonedDateTimeSerializer::class)
    val eventTime: ZonedDateTime = ZonedDateTime.now().plusMinutes(offsetMinutes.toLong()),

    /** Internal fields */
    @Serializable(with = LocalDateTimeSerializer::class)
    val modified: LocalDateTime = LocalDateTime.now(),
    /** Whether the alarm has been triggered, set by AlarmBroadcastReceiver */
    val hasAlerted: Boolean = false,
) {
    fun create(minutes: Int, isDeparture: Boolean, trip: TripPlannerJourney): AlarmSettings {
        return this.toggleActive(true).setIsDeparture(isDeparture).setMinutes(minutes).setTrip(trip)
    }

    fun forTrip(trip: TripPlannerJourney): AlarmSettings {
        return copy(
            tripId = trip.getId(),
        ).setMinutes(offsetMinutes)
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

    fun setTrip(trip: TripPlannerJourney): AlarmSettings {
        val compareToTime = if (isDeparture) trip.getDepartureEst() else trip.getArrivalEst()
        return copy(
            tripId = trip.getId(),
            fromName = trip.getFromName(true),
            toName = trip.getToName(true),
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

    fun print(): String {
        return "${offsetMinutes}m before ${getDepartLabel()}"
    }

    fun getDepartLabel() = if (isDeparture) "depart" else "arrival"
    fun getDepartLabelPlural() = if (isDeparture) "departs" else "arrives"
    fun getNotificationMessage(context: Context) =
        "Your trip from $fromName to $toName ${getDepartLabelPlural()} in $offsetMinutes minutes, at ${
            formatUserTime(
                context,
                getAlarmTime(),
                true
            )
        }."

    fun removeFromList(list: List<AlarmSettings>): List<AlarmSettings> =
        list.filter { it.tripId != tripId }
}