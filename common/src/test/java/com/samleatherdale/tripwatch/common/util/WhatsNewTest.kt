package com.samleatherdale.tripwatch.common.util

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WhatsNewTest {
    companion object {
        private val messages = mapOf(
            10 to listOf("Message 1", "Message 2"),
        )
    }

    @Test
    fun testSeenCurrentVersionIsEmpty() {
        val result = getNewVersionMessages(10, messages)
        assertTrue(result.isEmpty())
    }

    @Test
    fun testSeenPreviousVersion() {
        val result = getNewVersionMessages(9, messages)
        assertTrue(result.isNotEmpty())
    }

    @Test
    fun isFirstStoredVersion() {
        assertEquals(0, getLastViewedVersion(null, 10, 10))
    }

    @Test
    fun isNotFirstStoredVersion() {
        assertEquals(11, getLastViewedVersion(11, 12, 10))
    }
}