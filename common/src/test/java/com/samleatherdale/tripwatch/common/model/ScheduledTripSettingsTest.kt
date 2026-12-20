package com.samleatherdale.tripwatch.common.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

class ScheduledTripSettingsTest {
    private val baseJourney = getTripPlannerResponseExample().first()

    @Test
    fun selectedTripScheduleOverridesGlobalSchedule() {
        val selectedDeparture = ScheduledTripSettings(
            isActive = true,
            isDeparture = true,
            time = LocalTime.of(14, 0),
        )
        val globalArrival = ScheduledTripSettings(
            isActive = true,
            isDeparture = false,
            time = LocalTime.of(18, 0),
        )
        val savedTrip = SavedTripPlannerJourney(
            journey = baseJourney,
            excludedModes = emptySet(),
            scheduleSettings = selectedDeparture,
        )

        val effective = getEffectiveSchedule(savedTrip, globalArrival)
        assertEquals(selectedDeparture, effective)
        assertFalse(effective.isArrivalSchedule())
    }

    @Test
    fun fallsBackToActiveGlobalScheduleWhenNoSelectedTrip() {
        val globalArrival = ScheduledTripSettings(
            isActive = true,
            isDeparture = false,
            time = LocalTime.of(18, 0),
        )

        val effective = getEffectiveSchedule(null, globalArrival)
        assertEquals(globalArrival, effective)
        assertTrue(effective.isArrivalSchedule())
    }

    @Test
    fun returnsNullWhenGlobalScheduleInactiveAndNoSelectedTrip() {
        val inactiveArrival = ScheduledTripSettings(
            isActive = false,
            isDeparture = false,
            time = LocalTime.of(18, 0),
        )

        val effective = getEffectiveSchedule(null, inactiveArrival)
        assertNull(effective)
        assertFalse(effective.isArrivalSchedule())
    }

    @Test
    fun selectedArrivalScheduleCountsAsArrivalEvenWhenGlobalIsDeparture() {
        val selectedArrival = ScheduledTripSettings(
            isActive = true,
            isDeparture = false,
            time = LocalTime.of(18, 0),
        )
        val globalDeparture = ScheduledTripSettings(
            isActive = true,
            isDeparture = true,
            time = LocalTime.of(14, 0),
        )
        val savedTrip = SavedTripPlannerJourney(
            journey = baseJourney,
            excludedModes = emptySet(),
            scheduleSettings = selectedArrival,
        )

        val effective = getEffectiveSchedule(savedTrip, globalDeparture)
        assertEquals(selectedArrival, effective)
        assertTrue(effective.isArrivalSchedule())
    }
}
