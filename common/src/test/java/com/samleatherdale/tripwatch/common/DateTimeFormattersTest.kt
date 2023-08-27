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
        assertEquals("1:30h", getHoursMinutesDiff(fromDate, toDate))
        assertEquals("1:30h", getHoursMinutesDiff(toDate, fromDate))
    }

    @Test
    fun testHoursMinutesDiff60m() {
        val fromDate = ZonedDateTime.of(2023, 1, 1, 2, 0, 0, 0, zoneId)
        val toDate = ZonedDateTime.of(2023, 1, 1, 0, 0, 59, 0, zoneId)
        assertEquals("1:59h", getHoursMinutesDiff(fromDate, toDate))
    }

    @Test
    fun testHoursMinutesDiffHourSingleDigitMinute() {
        val fromDate = ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, zoneId)
        val toDate = ZonedDateTime.of(2023, 1, 1, 1, 1, 59, 0, zoneId)
        assertEquals("1:01h", getHoursMinutesDiff(fromDate, toDate))
    }

    @Test
    fun testHoursMinutesDiffExactHour() {
        val fromDate = ZonedDateTime.of(2023, 1, 1, 2, 0, 0, 0, zoneId)
        val toDate = ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, zoneId)
        assertEquals("2h", getHoursMinutesDiff(fromDate, toDate))
    }

    @Test
    fun testHoursMinutesDiffAbsolute() {
        val fromDate = ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, zoneId)
        val toDate = ZonedDateTime.of(2023, 1, 1, 1, 30, 0, 0, zoneId)
        assertEquals("1:30h", getHoursMinutesDiff(fromDate, toDate, allowNegative = true))
        assertEquals("-1:30h", getHoursMinutesDiff(toDate, fromDate, allowNegative = true))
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