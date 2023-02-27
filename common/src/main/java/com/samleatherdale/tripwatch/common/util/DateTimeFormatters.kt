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
    compare: Temporal,
    now: Temporal = ZonedDateTime.now(),
    affix: Boolean = true,
    prefix: Boolean = affix,
    suffix: Boolean = affix,
    showNow: Boolean = affix
): String {
    val diff = Duration.between(now, compare)
    val hours = abs(diff.toHours())
    val minutes = abs(diff.toMinutes() % 60)
    val upcoming = !diff.isNegative
    val result = StringBuilder()

    if (hours == 0L && minutes == 0L && showNow) {
        return "now"
    }
    if (upcoming && prefix) {
        result.append("in ")
    }
    if (hours > 0) {
        result.append("$hours:${minutes.toString().padStart(2, '0')} hrs")
    } else {
        result.append("$minutes min${if (minutes == 1L) "" else "s"}")
    }
    if (!upcoming && suffix) {
        result.append(" ago")
    }
    return result.toString()
}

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

fun formatTimeShort(context: Context) =
    if (is24HourFormat(context)) TimeFormat24Hours else TimeFormat12Hours

fun parseApiDateTime(time: String): ZonedDateTime =
    ZonedDateTime.parse(time)
        .withZoneSameInstant(ZoneId.of("Australia/Sydney"))

fun serializeApiDateTime(dateTime: ZonedDateTime) = dateTime.toOffsetDateTime().toString()

fun getMinsLate(planned: Temporal, estimated: Temporal) =
    Duration.between(planned, estimated).toMinutes()
