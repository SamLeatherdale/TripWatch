package com.samleatherdale.tripwatch.phone.model

import com.samleatherdale.tripwatch.common.model.TransportMode
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class TripViewImportTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun decodesTripAndGroupItems_andIgnoresUnknownKeys() {
        val payload = """
            {
              "extraTopLevel": true,
              "items": [
                {
                  "type": "trip",
                  "unknownField": "ignored",
                  "segments": [
                    {
                      "src": "Parramatta",
                      "srcId": "215020",
                      "dst": "Central",
                      "dstId": "200060",
                      "timetable": "syd-trains"
                    }
                  ]
                },
                {
                  "type": "group",
                  "items": [
                    {
                      "type": "trip",
                      "segments": [
                        {
                          "src": "Town Hall",
                          "srcId": "200070",
                          "dst": "Circular Quay",
                          "dstId": "200020",
                          "timetable": "syd-ferries"
                        }
                      ]
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val decoded = json.decodeFromString<TripViewImport>(payload)
        val trips = decoded.getTripList()

        assertEquals(2, trips.size)
        assertEquals(TransportMode.TRAIN, trips[0].segments.first().getTransportMode())
        assertEquals(TransportMode.FERRY, trips[1].segments.first().getTransportMode())
        assertEquals("Parramatta", trips[0].toSavedTrip().stops.first().name)
        assertEquals("Circular Quay", trips[1].toSavedTrip().stops.last().name)
    }

    @Test
    fun rejectsUnknownItemType() {
        val payload = """
            {
              "items": [
                { "type": "unsupported" }
              ]
            }
        """.trimIndent()

        assertThrows(SerializationException::class.java) {
            val _ = json.decodeFromString<TripViewImport>(payload)
        }
    }
}
