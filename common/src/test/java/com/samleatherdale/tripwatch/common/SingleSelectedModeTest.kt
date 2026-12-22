package com.samleatherdale.tripwatch.common

import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.getSelectableModes
import com.samleatherdale.tripwatch.common.model.getSingleSelectedMode
import com.samleatherdale.tripwatch.common.model.isAnyModeSelected
import com.samleatherdale.tripwatch.common.model.toggleModeSelection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SingleSelectedModeTest {
    private fun excludeAllExcept(vararg included: TransportMode): Set<String> {
        val keep = included.toSet()
        return getSelectableModes().filter { it !in keep }.map { it.value.toString() }.toSet()
    }

    @Test
    fun returnsNullForAnyOrMultipleTransitModes() {
        assertNull(getSingleSelectedMode(null))
        assertNull(getSingleSelectedMode(emptySet()))
        assertNull(getSingleSelectedMode(excludeAllExcept(TransportMode.BUS, TransportMode.TRAIN)))
        assertNull(
            getSingleSelectedMode(
                excludeAllExcept(TransportMode.BUS, TransportMode.TRAIN, TransportMode.WALK)
            )
        )
    }

    @Test
    fun ignoresWalkWhenPairedWithSingleTransitMode() {
        assertEquals(
            TransportMode.BUS,
            getSingleSelectedMode(excludeAllExcept(TransportMode.BUS, TransportMode.WALK))
        )
        assertEquals(
            TransportMode.BUS,
            getSingleSelectedMode(excludeAllExcept(TransportMode.BUS))
        )
    }

    @Test
    fun returnsWalkWhenOnlyWalkSelected() {
        assertEquals(
            TransportMode.WALK,
            getSingleSelectedMode(excludeAllExcept(TransportMode.WALK))
        )
    }

    @Test
    fun isAnyModeSelected_handlesNullEmptyAndStaleExclusions() {
        val available = listOf(TransportMode.TRAIN, TransportMode.BUS)
        assertTrue(isAnyModeSelected(null, available))
        assertTrue(isAnyModeSelected(emptySet(), available))
        assertTrue(isAnyModeSelected(setOf("999"), available))
        assertTrue(
            isAnyModeSelected(
                setOf(TransportMode.TRAIN.value.toString(), TransportMode.BUS.value.toString()),
                available,
            )
        )
        assertFalse(isAnyModeSelected(setOf(TransportMode.BUS.value.toString()), available))
    }

    @Test
    fun toggleModeSelection_fromAnySelectsSingleModeAndSnapsBackToAny() {
        val available = listOf(TransportMode.METRO, TransportMode.TRAIN, TransportMode.BUS)
        val allValues = available.map { it.value.toString() }.toSet()

        // First click from Any selects only BUS
        val onlyBus = toggleModeSelection(null, available, TransportMode.BUS, included = true)
        assertEquals(allValues - TransportMode.BUS.value.toString(), onlyBus)

        // Adding TRAIN keeps both BUS and TRAIN selected
        val busAndTrain = toggleModeSelection(onlyBus, available, TransportMode.TRAIN, included = true)
        assertEquals(setOf(TransportMode.METRO.value.toString()), busAndTrain)

        // Selecting the last remaining mode snaps back to Any
        val backToAny = toggleModeSelection(busAndTrain, available, TransportMode.METRO, included = true)
        assertEquals(emptySet<String>(), backToAny)

        // Deselecting the only selected mode also snaps back to Any
        val deselectLast = toggleModeSelection(onlyBus, available, TransportMode.BUS, included = false)
        assertEquals(emptySet<String>(), deselectLast)

        // Removing one of multiple selected modes leaves the other selected
        val onlyTrain = toggleModeSelection(busAndTrain, available, TransportMode.BUS, included = false)
        assertEquals(allValues - TransportMode.TRAIN.value.toString(), onlyTrain)
    }

    @Test
    fun toggleModeSelection_singleAvailableModeStaysAny() {
        val single = listOf(TransportMode.BUS)
        assertEquals(
            emptySet<String>(),
            toggleModeSelection(emptySet(), single, TransportMode.BUS, included = true),
        )
    }

    @Test
    fun toggleModeSelection_fromStaleExclusionsSelectsSingleMode() {
        val available = listOf(TransportMode.TRAIN, TransportMode.BUS)
        val result = toggleModeSelection(setOf("999"), available, TransportMode.TRAIN, included = true)
        assertEquals(setOf(TransportMode.BUS.value.toString()), result)
    }
}
