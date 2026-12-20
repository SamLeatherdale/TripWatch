package com.samleatherdale.tripwatch.common

import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.getSelectableModes
import com.samleatherdale.tripwatch.common.model.getSingleSelectedMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
}
