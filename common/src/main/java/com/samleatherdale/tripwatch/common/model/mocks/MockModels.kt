package com.samleatherdale.tripwatch.common.model.mocks

import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.model.SavedTrip
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.WearHelloPayload

const val DEFAULT_ORIGIN_ID = "215020"
const val DEFAULT_ORIGIN_NAME = "Parramatta"
const val DEFAULT_DESTINATION_ID = "200060"
const val DEFAULT_DESTINATION_NAME = "Central"
val stopParramatta = GenericStopFinderLocation(
    id = DEFAULT_ORIGIN_ID,
    name = DEFAULT_ORIGIN_NAME,
    transportModes = listOf(TransportMode.TRAIN.value, TransportMode.BUS.value)
)
val stopStrathfield = GenericStopFinderLocation(
    id = "200010",
    name = "Strathfield",
    transportModes = listOf(TransportMode.BUS.value)
)
val stopCentral = GenericStopFinderLocation(
    id = DEFAULT_DESTINATION_ID,
    name = DEFAULT_DESTINATION_NAME,
    transportModes = listOf(
        TransportMode.LIGHT_RAIL.value
    )
)
val stopHaymarket = GenericStopFinderLocation(
    id = "200011",
    name = "Haymarket",
    transportModes = listOf(
        TransportMode.LIGHT_RAIL.value
    )
)
val mockSavedTrip = SavedTrip(
    origin = stopParramatta,
    destination = stopCentral,
    stops = listOf(
        stopStrathfield,
    )
)
val mockPayload = WearHelloPayload(
    currentTrip = mockSavedTrip,
    savedTrips = listOf(
        SavedTrip(
            origin = stopParramatta,
            destination = stopCentral.copy(
                transportModes = listOf()
            ),
            stops = listOf()
        ),
    ),
    recentStops = listOf(stopParramatta, stopStrathfield, stopCentral)
)