package com.samleatherdale.trainwatch.presentation

import java.time.Duration
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.temporal.ChronoField
import java.time.temporal.Temporal
import kotlin.math.abs

val Formatter12Hour: DateTimeFormatter = DateTimeFormatterBuilder()
    .appendValue(ChronoField.HOUR_OF_AMPM, 2)
    .appendLiteral(':')
    .appendValue(ChronoField.MINUTE_OF_HOUR, 2)
    .appendLiteral(':')
    .appendValue(ChronoField.SECOND_OF_MINUTE, 2)
    .appendLiteral(' ')
    .appendText(ChronoField.AMPM_OF_DAY)
    .toFormatter()

val Formatter24Hour: DateTimeFormatter = DateTimeFormatterBuilder()
    .appendValue(ChronoField.HOUR_OF_DAY, 2)
    .appendLiteral(':')
    .appendValue(ChronoField.MINUTE_OF_HOUR, 2)
    .appendLiteral(':')
    .appendValue(ChronoField.SECOND_OF_MINUTE, 2)
    .toFormatter()

fun getRelativeTimeString(compare: Temporal, now: Temporal = ZonedDateTime.now()): String {
    val diff = Duration.between(now, compare)
    val hours = abs(diff.toHours())
    val minutes = abs(diff.toMinutes() % 60)
    val upcoming = minutes > 0
    val result = StringBuilder()
    if (upcoming) {
        result.append("in ")
    }
    if (hours > 0) {
        result.append("$hours hr${if (hours == 1L) "" else "s"}, ")
    }
    result.append("$minutes min${if (minutes == 1L) "" else "s"}")
    if (!upcoming) {
        result.append(" ago")
    }
    return result.toString()
}