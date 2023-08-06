package com.samleatherdale.tripwatch.common.util

import android.content.Context
import android.text.format.DateFormat.is24HourFormat
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.Temporal
import kotlin.math.abs
import kotlin.math.floor

fun getRelativeTimeString(
    compare: ZonedDateTime,
    now: ZonedDateTime = ZonedDateTime.now()
): String {
    val upcoming = now.isBefore(compare)
    val result = StringBuilder()

    if (Duration.between(now, compare).toMinutes() == 0L) {
        return "now"
    }
    if (upcoming) {
        result.append("in ")
    }
    getHoursMinutesDiff(compare, now, builder = result)
    if (!upcoming) {
        result.append(" ago")
    }
    return result.toString()
}

fun getHoursMinutesDiff(
    from: ZonedDateTime,
    to: ZonedDateTime,
    builder: StringBuilder = StringBuilder(),
    allowNegative: Boolean = false
): String {
    val diff = Duration.between(from, to)
    val hours = abs(diff.toHours())
    val minutes = abs(floor(diff.toMinutes() % 60 + (diff.seconds % 60 / 60.0)).toInt())
    val sign = if (allowNegative && diff.isNegative) "-" else ""
    builder.append(sign)
    if (hours > 0) {
        builder.append("${hours}h ${minutes}m")
    } else {
        builder.append("${minutes}m")
    }
    return builder.toString()
}

fun getHoursMinutesLateSuffix(
    est: ZonedDateTime,
    planned: ZonedDateTime = ZonedDateTime.now(),
): String {
    val late = planned.isBefore(est)
    val result = StringBuilder()
    getHoursMinutesDiff(est, planned, builder = result)
    if (late) {
        result.append(" late")
    } else {
        result.append(" early")
    }
    return result.toString()
}

fun getRunningRelativeText(
    timeEst: ZonedDateTime,
    timePlan: ZonedDateTime
) = "Running ${
    if (Duration.between(timePlan, timeEst).toMinutes() != 0L) getHoursMinutesLateSuffix(
        timeEst,
        timePlan
    ) else "on time"
}"

const val TimeFormat24Hours = "HH:mm"
const val TimeFormat12Hours = "hh:mma"
const val TimeFormat12HoursOnly = "hh:mm"

val dateTimeFormatter12HoursOnly: DateTimeFormatter = DateTimeFormatter.ofPattern(
    TimeFormat12HoursOnly
)

private fun getUserTimeFormat(context: Context, suffix: Boolean) =
    if (is24HourFormat(context)) TimeFormat24Hours else if (suffix) TimeFormat12Hours else TimeFormat12HoursOnly

fun formatUserTime(context: Context, time: Temporal, suffix: Boolean): String =
    DateTimeFormatter
        .ofPattern(getUserTimeFormat(context, suffix))
        .format(time)
        .replace("AM", "am")
        .replace("PM", "pm")

fun parseApiDateTime(time: String): ZonedDateTime =
    ZonedDateTime.parse(time)
        .withZoneSameInstant(ZoneId.of("Australia/Sydney"))

fun serializeApiDateTime(dateTime: ZonedDateTime) = dateTime.toOffsetDateTime().toString()

fun getMinsLate(planned: Temporal, estimated: Temporal) =
    Duration.between(planned, estimated).toMinutes()
