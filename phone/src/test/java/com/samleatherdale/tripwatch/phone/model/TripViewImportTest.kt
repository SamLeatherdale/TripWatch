package com.samleatherdale.tripwatch.phone.model

import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.model.TransportMode
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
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
        assertEquals(
            setOf("2", "5", "4", "9", "7", "11"),
            trips[0].toSavedTrip().stops.first().excludedModes
        )
        assertEquals(null, trips[0].toSavedTrip().stops.last().excludedModes)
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

    @Test
    fun supportsRealShortIds_andFlagsAggregateAndNonSydneyStops() {
        assertTrue(GenericStopFinderLocation.isSupportedId("2382"))
        assertTrue(GenericStopFinderLocation.isSupportedId("26403"))
        assertTrue(GenericStopFinderLocation.isSupportedId("20601"))
        assertFalse(GenericStopFinderLocation.isSupportedId(""))
        assertFalse(GenericStopFinderLocation.isSupportedId("10031"))
        assertFalse(GenericStopFinderLocation.isSupportedId("10008"))

        val regionalSegment = TripViewSegment.mock(
            src = "Albury",
            srcId = "26403",
            dst = "Wagga Wagga",
            dstId = "26502",
            timetable = "syd-buses",
        )
        assertTrue(regionalSegment.isSupported())

        val aggregateSegment = TripViewSegment.mock(
            src = "Wynyard Station, Clarence St",
            srcId = "10069",
            dst = "Town Hall",
            dstId = "200070",
            timetable = "syd-buses",
        )
        assertFalse(aggregateSegment.isSrcSupported())
        assertTrue(aggregateSegment.isDstSupported())
        assertFalse(aggregateSegment.isSupported())

        val melbourneSegment = TripViewSegment.mock(
            src = "Flinders St",
            srcId = "19854",
            dst = "Southern Cross",
            dstId = "20043",
            timetable = "mel-trains",
        )
        assertFalse(melbourneSegment.isSupported())
    }

    @Test
    fun collectCandidateStops_deduplicatesByTimetableAndId_andKeepsCollisionsSeparate() {
        val trips = listOf(
            TripViewItem.Trip(
                segments = listOf(
                    TripViewSegment(
                        src = "Wynyard Station, Clarence St",
                        srcId = "10069",
                        dst = "Central",
                        dstId = "200060",
                        reverseSrc = "Central",
                        reverseSrcId = "200060",
                        reverseDst = "Wynyard Station, Clarence St",
                        reverseDstId = "10069",
                        timetable = "syd-buses",
                    ),
                    TripViewSegment.mock(
                        src = "Lewisham West",
                        srcId = "10008",
                        dst = "Central",
                        dstId = "200060",
                        timetable = "syd-lightrail",
                    ),
                    TripViewSegment.mock(
                        src = "Helensburgh - Parkes St",
                        srcId = "10008",
                        dst = "Central",
                        dstId = "200060",
                        timetable = "syd-trains",
                    ),
                    TripViewSegment.mock(
                        src = "Melbourne",
                        srcId = "10001",
                        dst = "Box Hill",
                        dstId = "20001",
                        timetable = "mel-trains",
                    ),
                )
            )
        )

        val candidates = trips.collectCandidateStops()
        assertEquals(
            listOf(
                TripViewStopRef("syd-buses", "10069"),
                TripViewStopRef("syd-lightrail", "10008"),
                TripViewStopRef("syd-trains", "10008"),
            ),
            candidates,
        )
    }

    @Test
    fun applyStopResolutions_replacesResolvedIds_andMarksUnresolved() {
        val trips = listOf(
            TripViewItem.Trip(
                segments = listOf(
                    TripViewSegment(
                        src = "Seven Hills Interchange",
                        srcId = "10031",
                        dst = "Ranelagh House",
                        dstId = "2577209",
                        reverseSrc = "Ranelagh House",
                        reverseSrcId = "2577209",
                        reverseDst = "Seven Hills Interchange",
                        reverseDstId = "10031",
                        timetable = "syd-buses",
                    ),
                    TripViewSegment.mock(
                        src = "Lewisham West",
                        srcId = "10008",
                        dst = "Central",
                        dstId = "200060",
                        timetable = "syd-lightrail",
                    ),
                    TripViewSegment.mock(
                        src = "Helensburgh - Parkes St",
                        srcId = "10008",
                        dst = "Central",
                        dstId = "200060",
                        timetable = "syd-trains",
                    ),
                )
            )
        )

        val resolved = trips.applyStopResolutions(
            mapOf(
                "syd-buses:10031" to ResolvedTripViewStop(
                    timetable = "syd-buses",
                    id = "10031",
                    status = ResolvedTripViewStop.STATUS_RESOLVED,
                    resolvedId = "214710",
                ),
                "syd-buses:2577209" to ResolvedTripViewStop(
                    timetable = "syd-buses",
                    id = "2577209",
                    status = ResolvedTripViewStop.STATUS_UNRESOLVED,
                ),
                "syd-lightrail:10008" to ResolvedTripViewStop(
                    timetable = "syd-lightrail",
                    id = "10008",
                    status = ResolvedTripViewStop.STATUS_RESOLVED,
                    resolvedId = "204950",
                ),
                "syd-trains:10008" to ResolvedTripViewStop(
                    timetable = "syd-trains",
                    id = "10008",
                    status = ResolvedTripViewStop.STATUS_RESOLVED,
                    resolvedId = "G250846",
                ),
            )
        )

        val segs = resolved.single().segments
        assertEquals("214710", segs[0].srcId)
        assertEquals("214710", segs[0].reverseDstId)
        assertTrue(segs[0].isSrcSupported())
        assertFalse(segs[0].isDstSupported())
        assertEquals("204950", segs[1].srcId)
        assertEquals("G250846", segs[2].srcId)
        assertTrue(segs[1].isSupported())
        assertTrue(segs[2].isSupported())
    }
}
