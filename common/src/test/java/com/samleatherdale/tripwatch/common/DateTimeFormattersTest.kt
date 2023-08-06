package com.samleatherdale.tripwatch.common

import com.samleatherdale.tripwatch.common.util.getHoursMinutesDiff
import junit.framework.TestCase.assertEquals
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class DateTimeFormattersTest {
    private val zoneId = ZoneId.systemDefault()

    @Test
    fun testHoursMinutesDiff() {
        val fromDate = ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, zoneId)
        val toDate = ZonedDateTime.of(2023, 1, 1, 1, 30, 0, 0, zoneId)
        assertEquals("1h 30m", getHoursMinutesDiff(fromDate, toDate))
        assertEquals("1h 30m", getHoursMinutesDiff(toDate, fromDate))
    }

    @Test
    fun testHoursMinutesDiffAbsolute() {
        val fromDate = ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, zoneId)
        val toDate = ZonedDateTime.of(2023, 1, 1, 1, 30, 0, 0, zoneId)
        assertEquals("1h 30m", getHoursMinutesDiff(fromDate, toDate, allowNegative = true))
        assertEquals("-1h 30m", getHoursMinutesDiff(toDate, fromDate, allowNegative = true))
    }

    @Test
    fun testHoursMinutesDiffSmall() {
        val fromDate = ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, zoneId)
        val toDate = ZonedDateTime.of(2023, 1, 1, 0, 0, 1, 0, zoneId)
        assertEquals("0m", getHoursMinutesDiff(fromDate, toDate, allowNegative = true))
        assertEquals("-1m", getHoursMinutesDiff(toDate, fromDate, allowNegative = true))
        assertEquals(
            "-2m",
            getHoursMinutesDiff(toDate.plusMinutes(1), fromDate, allowNegative = true)
        )
    }
}