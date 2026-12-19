package com.samleatherdale.tripwatch.wear.ui.complication

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId
import java.time.ZoneOffset

class AbsoluteDepartureTimeComplicationServiceTest {
    @Test
    fun toIcuTimeZoneId_preservesRegionIds() {
        assertEquals(
            "Australia/Sydney",
            AbsoluteDepartureTimeComplicationService.toIcuTimeZoneId(ZoneId.of("Australia/Sydney"))
        )
        assertEquals(
            "America/New_York",
            AbsoluteDepartureTimeComplicationService.toIcuTimeZoneId(ZoneId.of("America/New_York"))
        )
    }

    @Test
    fun toIcuTimeZoneId_normalizesBareZoneOffsetsForIcu() {
        assertEquals(
            "GMT+10:00",
            AbsoluteDepartureTimeComplicationService.toIcuTimeZoneId(ZoneOffset.ofHours(10))
        )
        assertEquals(
            "GMT+11:00",
            AbsoluteDepartureTimeComplicationService.toIcuTimeZoneId(ZoneOffset.ofHours(11))
        )
        assertEquals(
            "GMT-05:30",
            AbsoluteDepartureTimeComplicationService.toIcuTimeZoneId(
                ZoneOffset.ofHoursMinutes(-5, -30)
            )
        )
        assertEquals(
            "UTC",
            AbsoluteDepartureTimeComplicationService.toIcuTimeZoneId(ZoneOffset.UTC)
        )
    }
}
