package com.samleatherdale.tripwatch.common.model

import com.samleatherdale.tripwatch.common.util.serializeApiDateTime
import org.openapitools.client.maps.models.DirectionsRoute
import org.openapitools.client.maps.models.DirectionsTransitStop
import org.openapitools.client.maps.models.DirectionsTransitVehicle
import org.openapitools.client.maps.models.TimeZoneTextValueObject
import org.openapitools.client.tfnsw.models.TripTransportationOperator
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

fun routeToJourney(route: DirectionsRoute): TripPlannerJourney {
    val legs = route.legs.flatMap { leg ->
        leg.steps.mapNotNull { step ->
            val transitDetails = step.transitDetails ?: return@mapNotNull null
            val departureStop = transitDetails.departureStop ?: return@mapNotNull null
            val departureTime = transitDetails.departureTime ?: return@mapNotNull null
            val arrivalStop = transitDetails.arrivalStop ?: return@mapNotNull null
            val arrivalTime = transitDetails.arrivalTime ?: return@mapNotNull null
            val line = transitDetails.line ?: return@mapNotNull null

            val departs = serializeApiDateTime(
                departureTime.toZonedDateTime()
            )
            val arrives = serializeApiDateTime(
                arrivalTime.toZonedDateTime()
            )
            TripPlannerLeg(
                origin = TripPlannerOrigin(
                    id = departureStop.getId(),
                    name = departureStop.name,
                    departureTimeEstimated = departs,
                    departureTimePlanned = departs,
                ),
                destination = TripPlannerDestination(
                    id = arrivalStop.getId(),
                    name = arrivalStop.name,
                    arrivalTimeEstimated = arrives,
                    arrivalTimePlanned = arrives,
                ),
                transportation = TripPlannerTransportation(
                    name = line.name,
                    number = line.shortName,
                    operator = line.agencies.firstOrNull()?.let {
                        TripTransportationOperator(
                            id = it.name,
                            name = it.name
                        )
                    },
                    mode = vehicleTypeToTransportationMode(line.vehicle?.type)
                )
            )
        }

    }
    return TripPlannerJourney(
        legs = legs,
        interchanges = legs.size - 1,
        hasRealtime = false
    )
}

fun vehicleTypeToTransportationMode(vehicleType: DirectionsTransitVehicle.Type?): TransportMode? {
    return when (vehicleType) {
        DirectionsTransitVehicle.Type.BUS -> TransportMode.BUS
        DirectionsTransitVehicle.Type.INTERCITY_BUS -> TransportMode.BUS
        DirectionsTransitVehicle.Type.TROLLEYBUS -> TransportMode.BUS
        DirectionsTransitVehicle.Type.HEAVY_RAIL -> TransportMode.TRAIN
        DirectionsTransitVehicle.Type.COMMUTER_TRAIN -> TransportMode.TRAIN
        DirectionsTransitVehicle.Type.HIGH_SPEED_TRAIN -> TransportMode.TRAIN
        DirectionsTransitVehicle.Type.LONG_DISTANCE_TRAIN -> TransportMode.TRAIN
        DirectionsTransitVehicle.Type.RAIL -> TransportMode.TRAIN
        DirectionsTransitVehicle.Type.SUBWAY -> TransportMode.METRO
        DirectionsTransitVehicle.Type.METRO_RAIL -> TransportMode.METRO
        DirectionsTransitVehicle.Type.TRAM -> TransportMode.LIGHT_RAIL
        DirectionsTransitVehicle.Type.FERRY -> TransportMode.FERRY
        else -> null
    }
}

fun TimeZoneTextValueObject.toZonedDateTime(): ZonedDateTime {
    return ZonedDateTime.ofInstant(
        Instant.ofEpochSecond(value.longValueExact()),
        ZoneId.of(timeZone)
    )
}

fun DirectionsTransitStop.getId(): String {
    return "${location.lat},${location.lng}"
}