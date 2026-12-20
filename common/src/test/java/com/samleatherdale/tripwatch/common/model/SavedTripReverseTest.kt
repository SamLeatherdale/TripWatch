package com.samleatherdale.tripwatch.common.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SavedTripReverseTest {
    @Test
    fun reverseStops_reversesLegExcludedModesAndIsInvolution() {
        val busOnly = setOf("1", "2", "4", "7", "9", "11")
        val trainOnly = setOf("2", "4", "5", "7", "9", "11")

        val trip = SavedTrip(
            stops = listOf(
                GenericStopFinderLocation(
                    id = "2000221",
                    name = "Wynyard, Clarence St",
                    transportModes = listOf(TransportMode.BUS.value),
                    idReverse = "2000435",
                    nameReverse = "Wynyard, York St",
                    excludedModes = busOnly,
                    modesFetched = true,
                ),
                GenericStopFinderLocation(
                    id = "200060",
                    name = "Central",
                    transportModes = listOf(TransportMode.TRAIN.value),
                    excludedModes = trainOnly,
                    modesFetched = true,
                ),
                GenericStopFinderLocation(
                    id = "215020",
                    name = "Parramatta",
                    transportModes = listOf(TransportMode.TRAIN.value),
                    excludedModes = null,
                    modesFetched = true,
                ),
            )
        )

        val reversed = trip.reverseStops()
        assertEquals("215020", reversed.stops[0].id)
        assertEquals(trainOnly, reversed.stops[0].excludedModes)
        assertTrue(reversed.stops[0].modesFetched)

        assertEquals("200060", reversed.stops[1].id)
        assertEquals(busOnly, reversed.stops[1].excludedModes)
        assertTrue(reversed.stops[1].modesFetched)

        assertEquals("2000435", reversed.stops[2].id)
        assertNull(reversed.stops[2].excludedModes)
        assertFalse(reversed.stops[2].modesFetched)

        val restored = reversed.reverseStops()
        assertEquals(busOnly, restored.stops[0].excludedModes)
        assertEquals(trainOnly, restored.stops[1].excludedModes)
        assertNull(restored.stops[2].excludedModes)
        assertEquals("2000221", restored.stops[0].id)
    }

    @Test
    fun reverseStops_singleStopDepartureOnly_keepsExcludedModes() {
        val busOnly = setOf("1", "2", "4", "7", "9", "11")
        val trip = SavedTrip(
            stops = listOf(
                GenericStopFinderLocation(
                    id = "200080",
                    name = "Wynyard",
                    transportModes = listOf(TransportMode.BUS.value),
                    excludedModes = busOnly,
                )
            )
        )
        assertEquals(busOnly, trip.reverseStops().stops.single().excludedModes)
    }
}
