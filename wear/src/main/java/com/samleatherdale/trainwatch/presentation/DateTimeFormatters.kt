package com.samleatherdale.trainwatch.presentation

import android.content.Context
import android.text.format.DateFormat.is24HourFormat
import com.samleatherdale.trainwatch.presentation.theme.*
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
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

fun getRelativeHours(
    compare: Temporal,
    now: Temporal = ZonedDateTime.now(),
): String {
    val diff = Duration.between(now, compare)
    val hours = abs(diff.toHours())
    val minutes = abs(diff.toMinutes() % 60)
    return "$hours:${minutes.toString().padStart(2, '0')}"
}

data class DepartTimeInfo(val absTime: String, val relTime: String, val color: FgBgColor)

fun getDepartTimeInfo(
    departureEst: ZonedDateTime,
    departurePlanned: ZonedDateTime
): DepartTimeInfo {
    val formatter = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
    val absTime = formatter.format(departureEst)
    val minutesLate = getMinsLate(planned = departurePlanned, estimated = departureEst)
    val minsLateColor = when {
        minutesLate > 5 -> ColorVeryLate
        minutesLate > 0 -> ColorLate
        minutesLate < 0 -> ColorEarly
        else -> ColorOnTime
    }
    return DepartTimeInfo(
        absTime = absTime,
        relTime = getRelativeTimeString(departureEst),
        color = minsLateColor
    )
}

const val TimeFormat24Hours = "HH:mm"
const val TimeFormat12Hours = "h:mma"

fun formatTimeShort(context: Context) =
    if (is24HourFormat(context)) TimeFormat24Hours else TimeFormat12Hours

fun parseApiDateTime(time: String): ZonedDateTime =
    ZonedDateTime.parse(time)
        .withZoneSameInstant(ZoneId.of("Australia/Sydney"))

fun getMinsLate(planned: Temporal, estimated: Temporal) =
    Duration.between(planned, estimated).toMinutes()
