package com.samleatherdale.tripwatch.common.model

import com.samleatherdale.tripwatch.common.util.formatStationName
import org.junit.Assert.assertEquals
import org.junit.Test

class ResolveNameTest {
    @Test
    fun fallsBackToFullNameWhenDisassembledNameIsPlatformOnly() {
        val origin = TripPlannerOrigin(
            id = "200060",
            name = "Central Station, Platform 18, Haymarket",
            disassembledName = "Platform 18",
            departureTimePlanned = "2026-12-21T05:30:00Z",
            departureTimeEstimated = "2026-12-21T05:30:00Z",
        )
        val resolved = origin.resolveName()
        assertEquals("Central Station, Platform 18, Haymarket", resolved)
        assertEquals("Central, Haymarket", formatStationName(resolved, clean = true))
    }

    @Test
    fun keepsDisassembledNameWhenItHasStationText() {
        val origin = TripPlannerOrigin(
            id = "200080",
            name = "Wynyard Station, Clarence St, Stand Q, Sydney",
            disassembledName = "Wynyard Station, Clarence St, Stand Q",
            departureTimePlanned = "2026-12-21T05:30:00Z",
            departureTimeEstimated = "2026-12-21T05:30:00Z",
        )
        assertEquals("Wynyard Station, Clarence St, Stand Q", origin.resolveName())
    }
}
