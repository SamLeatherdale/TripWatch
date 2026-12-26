package com.samleatherdale.tripwatch.common.network

import android.util.Log
import com.samleatherdale.tripwatch.common.exception.TransportApiException
import com.samleatherdale.tripwatch.common.model.*
import org.openapitools.client.tfnsw.DefaultApi
import org.openapitools.client.tfnsw.DefaultApi.*
import org.openapitools.client.tfnsw.models.DepartureMonitorResponseStopEventProperties
import retrofit2.HttpException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID


class TFNSWTripPlannerRepository(
    private val apiService: TFNSWTripPlannerService,
    private val openApiClient: DefaultApi
) : TripPlannerRepository {
    companion object {
        private const val TAG = "NetworkTFNSWApi"
        private const val TFNSW_API_VERSION = "10.6.21.17"
        private const val SYSTEM_MESSAGE_TYPE_ERROR = "error"
        private const val STOP_ID_BUS_PREFIX = "G"
        private const val STOP_NAME_STATION = "Station"
        private const val STOP_AREA_FERRY_PREFIX = "F"
        private const val STOP_AREA_LIGHT_RAIL_PREFIX = "LR"
        private const val API_FLAG_ONE = "1"
        private const val API_FLAG_ZERO = "0"
    }

    override suspend fun getTrips(
        tripCount: Int,
        fromStop: String,
        toStop: String,
        excludedModes: Set<String>,
        scheduleSettings: ScheduledTripSettings?,
    ): List<TripPlannerJourney> {
        Log.v("$TAG getTrips", "$fromStop -> $toStop")
        val options = mutableMapOf(
            "version" to TFNSW_API_VERSION,
            "outputFormat" to "rapidJSON",
            // For some reason this parameter is causing the API
            // to return less than the requested number of trips
            // "TfNSWTR" to "true",
            "type_origin" to "stop",
            "name_origin" to fromStop,
            "type_destination" to "stop",
            "name_destination" to toStop,
            "calcNumberOfTrips" to tripCount.toString(),
        )

        options += getExcludedModesOptions(excludedModes)

        val dateTimeOptions = scheduleSettings?.let {
            getDateTimeOptions(it)
        }
        dateTimeOptions?.let { options += it }

        val response = apiService.getTrips(options)
        val errors = response.systemMessages.filter { it.type == SYSTEM_MESSAGE_TYPE_ERROR }
        if (response.journeys.isEmpty() && errors.isNotEmpty()) {
            throw TransportApiException(
                errors.joinToString(
                    transform = TripPlannerSystemMessage::text,
                    separator = "\n"
                )
            )
        }
        return filterWalkJourneys(
            journeys = response.journeys,
            walkExcluded = excludedModes.contains(TransportMode.WALK.value.toString()),
        ).initJourneys(scheduleSettings)
    }

    override suspend fun getStopDepartures(
        stopId: String,
        excludedModes: Set<String>,
        scheduleSettings: ScheduledTripSettings?,
    ): List<TripPlannerJourney> {
        val dateTimeOptions = scheduleSettings?.let {
            if (it.isDeparture) {
                getDateTimeOptions(it)
            } else {
                null
            }
        }

        val response = openApiClient.tfnswDmRequest(
            outputFormat = OutputFormatTfnswDmRequest.rapidJSON,
            coordOutputFormat = CoordOutputFormatTfnswDmRequest.EPSGColon4326,
            typeDm = TypeDmTfnswDmRequest.stop,
            nameDm = stopId,
            mode = ModeTfnswDmRequest.direct,
            itdDate = dateTimeOptions?.get("itdDate"),
            itdTime = dateTimeOptions?.get("itdTime"),
            excludedMeans = ExcludedMeansTfnswDmRequest.checkbox.takeIf { excludedModes.isNotEmpty() },
            exclMOT1 = ExclMOT1TfnswDmRequest._1.takeIf {
                excludedModes.contains(TransportMode.TRAIN.value.toString())
            },
            exclMOT2 = ExclMOT2TfnswDmRequest._1.takeIf {
                excludedModes.contains(TransportMode.METRO.value.toString())
            },
            exclMOT4 = ExclMOT4TfnswDmRequest._1.takeIf {
                excludedModes.contains(TransportMode.LIGHT_RAIL.value.toString())
            },
            exclMOT5 = ExclMOT5TfnswDmRequest._1.takeIf {
                excludedModes.contains(TransportMode.BUS.value.toString())
            },
            exclMOT7 = ExclMOT7TfnswDmRequest._1.takeIf {
                excludedModes.contains(TransportMode.COACH.value.toString())
            },
            exclMOT9 = ExclMOT9TfnswDmRequest._1.takeIf {
                excludedModes.contains(TransportMode.FERRY.value.toString())
            },
            exclMOT11 = ExclMOT11TfnswDmRequest._1.takeIf {
                excludedModes.contains(TransportMode.SCHOOL_BUS.value.toString())
            },
            tfNSWDM = null,
            version = TFNSW_API_VERSION
        )
        if (!response.isSuccessful) {
            throw HttpException(response)
        }
        val journeys: List<TripPlannerJourney> = response.body()?.stopEvents?.let { events ->
            events.mapNotNull { event ->
                val location = event.location ?: return@mapNotNull null
                val transportation = event.transportation ?: return@mapNotNull null
                val destination = transportation.destination ?: return@mapNotNull null
                if (location.id.isNullOrEmpty()
                    || location.name.isNullOrEmpty()
                    || destination.id.isNullOrEmpty()
                    || destination.name.isNullOrEmpty()
                ) {
                    return@mapNotNull null
                }
                val origin = TripPlannerOrigin(
                    id = location.id,
                    name = location.name,
                    disassembledName = location.disassembledName
                        ?: location.parent?.disassembledName,
                    productClasses = location.modes ?: listOf(),
                    departureTimePlanned = event.departureTimePlanned!!,
                    departureTimeEstimated = event.departureTimePlanned,
                )
                val dest = TripPlannerDestination(
                    id = destination.id,
                    name = destination.name,
                    disassembledName = destination.name,
                    productClasses = location.modes ?: listOf(),
                    arrivalTimePlanned = event.departureTimePlanned,
                    arrivalTimeEstimated = event.departureTimePlanned
                )
                TripPlannerJourney(
                    isDepartureOnly = true,
                    interchanges = 0,
                    fetchedWithSchedule = scheduleSettings,
                    legs = listOf(
                        TripPlannerLeg(
                            isDepartureOnly = true,
                            legIndex = 0,
                            isFirst = true,
                            isLast = true,
                            origin = origin,
                            destination = dest,
                            transportation = TripPlannerTransportation(
                                transportation,
                                event.properties?.realtimeTripId
                            ),
                            stopSequence = listOf(
                                origin.asTripPlannerStop(),
                                dest.asTripPlannerStop()
                            ),
                            infos = event.infos?.map { info ->
                                TripPlannerAlert(
                                    id = info.id ?: UUID.randomUUID().toString(),
                                    priority = info.priority.toString(),
                                    infoLinks = info.infoLinks ?: listOf(),
                                )
                            } ?: listOf(),
                            properties = event.properties?.let { props ->
                                TripPlannerLegProperties(
                                    PlanWheelChairAccess = props.wheelchairAccess?.let {
                                        if (it == DepartureMonitorResponseStopEventProperties.WheelchairAccess.`true`) API_FLAG_ONE else API_FLAG_ZERO
                                    },
                                )
                            }
                        )
                    )
                )
            }
        } ?: throw TransportApiException("No departures found")
        return journeys.initJourneys(scheduleSettings)
    }

    private fun getExcludedModesOptions(excludedModes: Set<String>): Map<String, String> {
        val options = mutableMapOf<String, String>()
        if (excludedModes.isNotEmpty()) {
            options["excludedMeans"] = "checkbox"
        }
        excludedModes.forEach {
            options["exclMOT_$it"] = "1"
        }
        return options
    }

    private fun getDateTimeOptions(
        dateTime: LocalDateTime,
        isDeparture: Boolean = true
    ): Map<String, String> {
        val dateStr = DateTimeFormatter.ofPattern("yyyyMMdd").format(dateTime)
        val timeStr = DateTimeFormatter.ofPattern("HHmm").format(dateTime)
        return mapOf(
            "depArrMacro" to if (isDeparture) "dep" else "arr",
            "itdDate" to dateStr,
            "itdTime" to timeStr,
        )
    }

    private fun getDateTimeOptions(
        settings: ScheduledTripSettings,
    ): Map<String, String> {
        if (settings.date != null || settings.time != null) {
            return getDateTimeOptions(
                settings.getDateTime(),
                settings.isDeparture
            )
        }
        return mapOf(
            "depArrMacro" to if (settings.isDeparture) "dep" else "arr"
        )
    }

    override suspend fun getStops(
        search: String,
        excludedModes: Set<String>
    ): GenericStopFinderResponse {
        val response = apiService.getStops(
            mapOf(
                "version" to TFNSW_API_VERSION,
                "outputFormat" to "rapidJSON",
                "TfNSWSF" to "true",
                "TfNSWSFStopsOnly" to "true",
                "type_sf" to "any",
                "name_sf" to search
            )
        )
        var locations = if (excludedModes.isNotEmpty()) {
            val includedModes = getIncludedModes(excludedModes).map { it.value }
            response.locations.filter { location ->
                location.modes.any { includedModes.contains(it) }
            }
        } else {
            response.locations
        }
        locations = locations.sortedWith { o1, o2 ->
            if (o1.modes.size != o2.modes.size) {
                o2.modes.size - o1.modes.size
            } else {
                o2.matchQuality - o1.matchQuality
            }
        }
        Log.v("NetworkAPIRequest getStops", search)
        return GenericStopFinderResponse(
            locations = locations.map {
                GenericStopFinderLocation(
                    id = it.id,
                    name = it.name,
                    transportModes = it.modes,
                    modesFetched = true,
                )
            },
            initialLength = response.locations.size,
        )
    }

    override suspend fun getStopsByLocation(
        latitude: String,
        longitude: String,
        excludedModes: Set<String>
    ): GenericStopFinderResponse {
        val response = apiService.getStopsByLocation(
            mapOf(
                "version" to TFNSW_API_VERSION,
                "outputFormat" to "rapidJSON",
                "coordOutputFormat" to "EPSG:4326",
                "coord" to "${longitude}:${latitude}:EPSG:4326",
                "inclFilter" to "1",
                "type_1" to "BUS_POINT",
                "radius_1" to LOCATION_RADIUS.toString(),
            )
        )
        val locations = mutableMapOf<String, MutableStopFinderLocation>()
        for (stop in response.locations) {
            val stopId = stop.properties?.STOP_GLOBAL_ID ?: continue
            val name = stop.properties.STOP_NAME_WITH_PLACE ?: continue
            val loc =
                locations[stopId] ?: MutableStopFinderLocation(
                    stopId,
                    name,
                    mutableListOf()
                )
            if (!locations.containsKey(stopId)) {
                locations[stopId] = loc
            }
            if (stopId.startsWith(STOP_ID_BUS_PREFIX)) {
                loc.transportModes.add(TransportMode.BUS.value)
            } else if (name.contains(STOP_NAME_STATION, true)) {
                loc.transportModes.add(TransportMode.TRAIN.value)
            }
            if (stop.properties.STOP_AREA_NAME?.startsWith(STOP_AREA_FERRY_PREFIX) == true) {
                loc.transportModes.add(TransportMode.FERRY.value)
            }
            if (stop.properties.STOP_AREA_NAME?.startsWith(STOP_AREA_LIGHT_RAIL_PREFIX) == true) {
                loc.transportModes.add(TransportMode.LIGHT_RAIL.value)
            }
        }
        var locationsList = locations.map { it.value.toGeneric() }
        if (excludedModes.isNotEmpty()) {
            val includedModes = getIncludedModes(excludedModes).map { it.value }
            locationsList = locationsList.filter { location ->
                location.transportModes.any {
                    includedModes.contains(it)
                }
            }
        }
        return GenericStopFinderResponse(
            locations = locationsList,
            initialLength = response.locations.size,
        )
    }
}

/**
 * TfNSW /v1/tp/trip does not honor exclMOT_100, so walk filtering runs client-side per stop-pair:
 * - When walk is excluded: drop all-walk journeys unconditionally, and prefer walk-free transit
 *   journeys when any exist (falling back to transit journeys with connecting walks so
 *   interchanges like Circular Quay -> Wynyard Platform 4 -> T1 still return results).
 * - When walk is allowed: drop all-walk journeys whenever at least one transit alternative exists,
 *   while keeping them if walking is the only option (e.g. stand-to-stand).
 */
internal fun filterWalkJourneys(
    journeys: List<TripPlannerJourney>,
    walkExcluded: Boolean,
): List<TripPlannerJourney> {
    val withTransit = journeys.filterNot { journey ->
        journey.legs.all { it.transportation.isWalk() }
    }
    if (walkExcluded) {
        return withTransit.filterNot { journey ->
            journey.legs.any { it.transportation.isWalk() }
        }.ifEmpty { withTransit }
    }
    return withTransit.ifEmpty { journeys }
}
