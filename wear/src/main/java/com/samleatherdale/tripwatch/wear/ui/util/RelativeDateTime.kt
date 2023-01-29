package com.samleatherdale.tripwatch.wear.ui.util

import com.samleatherdale.tripwatch.common.util.getMinsLate
import com.samleatherdale.tripwatch.common.util.getRelativeTimeString
import com.samleatherdale.tripwatch.wear.ui.theme.*
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle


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