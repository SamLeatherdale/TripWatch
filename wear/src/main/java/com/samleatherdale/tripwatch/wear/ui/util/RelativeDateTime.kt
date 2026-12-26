package com.samleatherdale.tripwatch.wear.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.samleatherdale.tripwatch.common.theme.FgBgColor
import com.samleatherdale.tripwatch.common.util.formatUserTime
import com.samleatherdale.tripwatch.common.util.getMinsLate
import com.samleatherdale.tripwatch.common.util.getRelativeTimeString
import java.time.ZonedDateTime


data class RelativeTimeInfo(
    val absTime: String,
    val relTime: String,
    val minutesLate: Long,
    val color: FgBgColor,
    val isUpcoming: Boolean,
)

@Composable
fun getDepartureTimeInfo(
    departureEst: ZonedDateTime,
    departurePlanned: ZonedDateTime
): RelativeTimeInfo {
    val now = ZonedDateTime.now()
    val absTime = formatUserTime(LocalContext.current, departureEst, true)
    val minutesLate = getMinsLate(planned = departurePlanned, estimated = departureEst)
    val minsLateColor = when {
        minutesLate > 5 -> FgBgColor.VeryLate
        minutesLate > 2 -> FgBgColor.Late
        minutesLate > 0 -> FgBgColor.BitLate
        minutesLate < 0 -> FgBgColor.Early
        else -> FgBgColor.OnTime
    }
    return RelativeTimeInfo(
        absTime = absTime,
        relTime = getRelativeTimeString(LocalContext.current, departureEst, now = now),
        minutesLate = minutesLate,
        color = minsLateColor,
        isUpcoming = now.isBefore(departureEst)
    )
}