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

data class RelativeTimeInfo(
    val absTime: String,
    val relTime: String,
    val color: FgBgColor,
    val isUpcoming: Boolean
)

fun getRelativeTimeInfo(
    departureEst: ZonedDateTime,
    departurePlanned: ZonedDateTime
): RelativeTimeInfo {
    val now = ZonedDateTime.now()
    val formatter = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
    val absTime = formatter.format(departureEst)
    val minutesLate = getMinsLate(planned = departurePlanned, estimated = departureEst)
    val minsLateColor = when {
        minutesLate > 5 -> ColorVeryLate
        minutesLate > 2 -> ColorLate
        minutesLate > 0 -> ColorBitLate
        minutesLate < 0 -> ColorEarly
        else -> ColorOnTime
    }
    return RelativeTimeInfo(
        absTime = absTime,
        relTime = getRelativeTimeString(departureEst, now = now),
        color = minsLateColor,
        isUpcoming = now.isBefore(departureEst)
    )
}

const val TimeFormat24Hours = "HH:mm"
const val TimeFormat12Hours = "hh:mma"
const val TimeFormat12HoursOnly = "hh:mm"

val dateTimeFormatter12HoursOnly = DateTimeFormatter.ofPattern(TimeFormat12HoursOnly)

fun formatTimeShort(context: Context) =
    if (is24HourFormat(context)) TimeFormat24Hours else TimeFormat12Hours

fun parseApiDateTime(time: String): ZonedDateTime =
    ZonedDateTime.parse(time)
        .withZoneSameInstant(ZoneId.of("Australia/Sydney"))

fun getMinsLate(planned: Temporal, estimated: Temporal) =
    Duration.between(planned, estimated).toMinutes()
