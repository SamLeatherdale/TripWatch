package com.samleatherdale.tripwatch.common.network

import org.openapitools.client.tfnsw.models.RouteProduct
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.TripPlannerDestination
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.common.model.TripPlannerLeg
import com.samleatherdale.tripwatch.common.model.TripPlannerOrigin
import com.samleatherdale.tripwatch.common.model.TripPlannerTransportation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FilterWalkTest {
    private fun leg(
        fromId: String,
        fromName: String,
        toId: String,
        toName: String,
        mode: TransportMode,
        lineName: String? = null,
    ): TripPlannerLeg = TripPlannerLeg(
        origin = TripPlannerOrigin(
            id = fromId,
            name = fromName,
            departureTimePlanned = "2026-12-21T05:30:00Z",
            departureTimeEstimated = "2026-12-21T05:30:00Z",
        ),
        destination = TripPlannerDestination(
            id = toId,
            name = toName,
            arrivalTimePlanned = "2026-12-21T05:40:00Z",
            arrivalTimeEstimated = "2026-12-21T05:40:00Z",
        ),
        transportation = TripPlannerTransportation(
            disassembledName = lineName,
            product = RouteProduct(
                propertyClass = mode.value,
                name = if (mode == TransportMode.WALK) "footpath" else mode.niceName,
            ),
            mode = mode,
        ),
    )

    // Real-world inner-city: Town Hall (200070) -> Central (200060)
    private val cityAllWalk = TripPlannerJourney(
        interchanges = 0,
        legs = listOf(
            leg(
                "200070",
                "Town Hall Station, Sydney",
                "200060",
                "Central Station, Haymarket",
                TransportMode.WALK,
            )
        ),
    )
    private val cityTrainT1 = TripPlannerJourney(
        interchanges = 0,
        legs = listOf(
            leg(
                "200070",
                "Town Hall Station, Sydney",
                "200060",
                "Central Station, Haymarket",
                TransportMode.TRAIN,
                lineName = "T1",
            )
        ),
    )

    // Real-world inner-city: Circular Quay (200020) -> footpath -> Wynyard -> T1 -> Central -> footpath -> Capitol Square
    private val cityWalkTrainWalk = TripPlannerJourney(
        interchanges = 0,
        legs = listOf(
            leg(
                "200020",
                "Circular Quay, Sydney",
                "200080",
                "Wynyard Station, Platform 4",
                TransportMode.WALK,
            ),
            leg(
                "200080",
                "Wynyard Station, Platform 4",
                "200060",
                "Central Station, Platform 18",
                TransportMode.TRAIN,
                lineName = "T1",
            ),
            leg(
                "200060",
                "Central Station, Platform 18",
                "2000200",
                "Capitol Square Light Rail, Haymarket",
                TransportMode.WALK,
            ),
        ),
    )

    // Real-world inner-city: short stand-to-stand walk where walking is the only option
    private val wynyardStandToStandWalk = TripPlannerJourney(
        interchanges = 0,
        legs = listOf(
            leg(
                "2000221",
                "Wynyard Station, Clarence St, Stand Q",
                "2000435",
                "Wynyard Station, York St, Stand G",
                TransportMode.WALK,
            )
        ),
    )

    @Test
    fun walkAllowed_hidesAllWalkWhenTransitExists() {
        val result = filterWalkJourneys(
            journeys = listOf(cityAllWalk, cityTrainT1),
            walkExcluded = false,
        )
        assertEquals(listOf(cityTrainT1), result)
    }

    @Test
    fun walkAllowed_keepsAllWalkWhenItIsTheOnlyOption() {
        val result = filterWalkJourneys(
            journeys = listOf(wynyardStandToStandWalk),
            walkExcluded = false,
        )
        assertEquals(listOf(wynyardStandToStandWalk), result)
    }

    @Test
    fun walkExcluded_dropsAllWalkEvenWhenItIsTheOnlyOption() {
        val result = filterWalkJourneys(
            journeys = listOf(wynyardStandToStandWalk),
            walkExcluded = true,
        )
        assertTrue(result.isEmpty())
    }

    @Test
    fun walkExcluded_prefersWalkFreeTransitWhenAvailable() {
        val result = filterWalkJourneys(
            journeys = listOf(cityAllWalk, cityWalkTrainWalk, cityTrainT1),
            walkExcluded = true,
        )
        assertEquals(listOf(cityTrainT1), result)
    }

    @Test
    fun walkExcluded_keepsConnectingWalkWhenNoWalkFreeTransitExists() {
        val result = filterWalkJourneys(
            journeys = listOf(cityAllWalk, cityWalkTrainWalk),
            walkExcluded = true,
        )
        assertEquals(listOf(cityWalkTrainWalk), result)
    }

    @Test
    fun emptyList_returnsEmpty() {
        assertTrue(filterWalkJourneys(emptyList(), walkExcluded = false).isEmpty())
        assertTrue(filterWalkJourneys(emptyList(), walkExcluded = true).isEmpty())
    }
}
