package com.samleatherdale.trainwatch.presentation

import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.Temporal
import kotlin.math.abs

fun getRelativeTimeString(
    compare: Temporal,
    now: Temporal = ZonedDateTime.now(),
    affix: Boolean = true
): String {
    val diff = Duration.between(now, compare)
    val hours = abs(diff.toHours())
    val minutes = abs(diff.toMinutes() % 60)
    val upcoming = minutes > 0
    val result = StringBuilder()

    if (hours == 0L && minutes == 0L && affix) {
        return "now"
    }
    if (upcoming && affix) {
        result.append("in ")
    }
    if (hours > 0) {
        result.append("$hours:${minutes.toString().padStart(2, '0')} hrs")
    } else {
        result.append("$minutes min${if (minutes == 1L) "" else "s"}")
    }
    if (!upcoming && affix) {
        result.append(" ago")
    }
    return result.toString()
}

fun parseApiDateTime(time: String): ZonedDateTime =
    ZonedDateTime.parse(time)
        .withZoneSameInstant(ZoneId.of("Australia/Sydney"))

fun getMinsLate(planned: Temporal, estimated: Temporal) =
    Duration.between(planned, estimated).toMinutes()
