package com.samleatherdale.tripwatch.common.model

import com.google.android.libraries.places.api.model.Place

fun fromPlaces(places: List<Place>): GenericStopFinderResponse {
    return GenericStopFinderResponse(
        places.mapNotNull {
            fromPlace(it)
        }.sortedByDescending { it.transportModes.size },
        places.size
    )
}

fun fromPlace(place: Place): GenericStopFinderLocation? {
    val id = place.id ?: return null
    val name = place.displayName ?: return null
    return GenericStopFinderLocation(
        id,
        name,
        transportModes.filter { place.placeTypes?.contains(it.key) == true }.values.map { it.value }
    )
}

// Swap key and value
val transportModes = mapOf(
    "bus_station" to TransportMode.BUS,
    "bus_stop" to TransportMode.BUS,
    "train_station" to TransportMode.TRAIN,
    "light_rail_station" to TransportMode.LIGHT_RAIL,
    "subway_station" to TransportMode.METRO
)