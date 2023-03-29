package com.samleatherdale.tripwatch.common.util

import android.content.Context
import android.text.format.DateFormat.is24HourFormat
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.Temporal
import kotlin.math.abs

fun getRelativeTimeString(
    compare: ZonedDateTime,
    now: ZonedDateTime = ZonedDateTime.now(),
    affix: Boolean = true,
    prefix: Boolean = affix,
    suffix: Boolean = affix,
    showNow: Boolean = affix
): String {
    val upcoming = now.isBefore(compare)
    val result = StringBuilder()

    if (showNow && Duration.between(now, compare).toMinutes() == 0L) {
        return "now"
    }
    if (upcoming && prefix) {
        result.append("in ")
    }
    getHoursMinutesLate(compare, now, builder = result)
    if (!upcoming && suffix) {
        result.append(" ago")
    }
    return result.toString()
}

fun getHoursMinutesLate(
    compare: ZonedDateTime,
    now: ZonedDateTime = ZonedDateTime.now(),
    builder: StringBuilder = StringBuilder()
): String {
    val diff = Duration.between(now, compare)
    val hours = abs(diff.toHours())
    val minutes = abs(diff.toMinutes() % 60)
    if (hours > 0) {
        builder.append("$hours:${minutes.toString().padStart(2, '0')} hrs")
    } else {
        builder.append("$minutes min${if (minutes == 1L) "" else "s"}")
    }
    return builder.toString()
}

fun getHoursMinutesLateSuffix(
    est: ZonedDateTime,
    planned: ZonedDateTime = ZonedDateTime.now(),
): String {
    val late = planned.isBefore(est)
    val result = StringBuilder()
    getHoursMinutesLate(est, planned, builder = result)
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

fun getRelativeHours(
    compare: Temporal,
    now: Temporal = ZonedDateTime.now(),
): String {
    val diff = Duration.between(now, compare)
    val hours = abs(diff.toHours())
    val minutes = abs(diff.toMinutes() % 60)
    return "$hours:${minutes.toString().padStart(2, '0')}"
}

const val TimeFormat24Hours = "HH:mm"
const val TimeFormat12Hours = "hh:mma"
const val TimeFormat12HoursOnly = "hh:mm"

val dateTimeFormatter12HoursOnly: DateTimeFormatter = DateTimeFormatter.ofPattern(
    TimeFormat12HoursOnly
)

fun getUserTimeFormat(context: Context) =
    if (is24HourFormat(context)) TimeFormat24Hours else TimeFormat12Hours

fun formatUserTime(context: Context, time: Temporal) =
    DateTimeFormatter.ofPattern(getUserTimeFormat(context)).format(time)

fun parseApiDateTime(time: String): ZonedDateTime =
    ZonedDateTime.parse(time)
        .withZoneSameInstant(ZoneId.of("Australia/Sydney"))

fun serializeApiDateTime(dateTime: ZonedDateTime) = dateTime.toOffsetDateTime().toString()

fun getMinsLate(planned: Temporal, estimated: Temporal) =
    Duration.between(planned, estimated).toMinutes()
