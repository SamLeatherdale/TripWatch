package com.samleatherdale.tripwatch.common.network

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.openapitools.client.tfnsw.models.DepartureMonitorResponse

class TfnswDepartureMonFixtureTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun deserializesRealDepartureMonitorSample() {
        val raw = requireNotNull(
            javaClass.classLoader?.getResourceAsStream("tfnsw_departure_mon_sample.json")
        ) { "Missing tfnsw_departure_mon_sample.json fixture" }
            .bufferedReader()
            .use { it.readText() }

        val response = json.decodeFromString<DepartureMonitorResponse>(raw)
        val events = response.stopEvents
        assertNotNull(events)
        assertEquals(2, events!!.size)

        events.forEach { event ->
            assertFalse(event.location?.id.isNullOrBlank())
            assertFalse(event.location?.name.isNullOrBlank())
            assertFalse(event.transportation?.destination?.name.isNullOrBlank())
            assertFalse(event.departureTimePlanned.isNullOrBlank())
        }
    }
}
