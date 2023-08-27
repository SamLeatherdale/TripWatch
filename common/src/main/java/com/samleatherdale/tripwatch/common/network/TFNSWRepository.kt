package com.samleatherdale.tripwatch.common.network

import android.util.Log
import com.google.transit.realtime.GtfsRealtimeTrains.*
import com.google.transit.realtime.GtfsRealtimeTrains.TripUpdate.StopTimeUpdate
import com.samleatherdale.tripwatch.common.model.*
import kotlinx.coroutines.coroutineScope
import org.openapitools.client.apis.DefaultTripPlannerApi
import org.openapitools.client.models.DepartureMonitorResponseStopEventProperties
import retrofit2.HttpException
import java.io.IOException
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.UUID

interface TFNSWApiRepository {
    suspend fun getTrips(
        tripCount: Int,
        fromStop: String,
        toStop: String,
        excludedModes: Set<String>,
        scheduleSettings: ScheduledTripSettings?,
        getMore: Int?
    ): List<TripPlannerJourney>

    suspend fun getStopDepartures(
        stopId: String,
        excludedModes: Set<String>,
        scheduleSettings: ScheduledTripSettings?,
        getMore: Int?
    ): List<TripPlannerJourney>

    suspend fun getStops(search: String, excludedModes: Set<String>): GenericStopFinderResponse
    suspend fun getStopsByLocation(
        latitude: String,
        longitude: String,
        excludedModes: Set<String>
    ): GenericStopFinderResponse

    suspend fun getRealtimeForTrips(
        journeys: List<TripPlannerJourney>,
    ): List<TripPlannerJourney>
}

const val TFNSWApiVersion = "10.5.17.3"

class NetworkTFNSWApiRepository(
    private val apiService: TFNSWApiService,
    private val realtimeService: TFNSWRealtimeService,
    private val openApiClient: DefaultTripPlannerApi
) : TFNSWApiRepository {
    companion object {
        const val TAG = "NetworkTFNSWApi"
    }

    override suspend fun getTrips(
        tripCount: Int,
        fromStop: String,
        toStop: String,
        excludedModes: Set<String>,
        scheduleSettings: ScheduledTripSettings?,
        getMore: Int?
    ): List<TripPlannerJourney> {
        Log.v("$TAG getTrips", "$fromStop -> $toStop")
        val options = mutableMapOf(
            "version" to TFNSWApiVersion,
            "outputFormat" to "rapidJSON",
            "TfNSWTR" to "true",
            "type_origin" to "stop",
            "name_origin" to fromStop,
            "type_destination" to "stop",
            "name_destination" to toStop,
            "calcNumberOfTrips" to tripCount.toString(),
        )

        options += getExcludedModesOptions(excludedModes)

        val dateTimeOptions = if (scheduleSettings?.isActive == true) {
            getDateTimeOptions(settings = scheduleSettings, getMore = getMore)
        } else if (getMore != null) {
            getDateTimeOptions(
                ScheduledTripSettings(time = LocalTime.now()),
                getMore = getMore
            )
        } else null
        dateTimeOptions?.let { options += it }

        val response = apiService.getTrips(options)
        response.init()
        return response.journeys
    }

    override suspend fun getStopDepartures(
        stopId: String,
        excludedModes: Set<String>,
        scheduleSettings: ScheduledTripSettings?,
        getMore: Int?
    ): List<TripPlannerJourney> {
        val dateTimeOptions =
            if (scheduleSettings?.isActive == true && scheduleSettings.isDeparture) {
                getDateTimeOptions(settings = scheduleSettings, getMore = getMore)
            } else if (getMore != null) {
                getDateTimeOptions(
                    ScheduledTripSettings(time = LocalTime.now()),
                    getMore = getMore
                )
            } else null

        val response = openApiClient.tfnswDmRequest(
            outputFormat = DefaultTripPlannerApi.OutputFormatTfnswDmRequest.rapidJSON,
            coordOutputFormat = DefaultTripPlannerApi.CoordOutputFormatTfnswDmRequest.ePSGColon4326,
            typeDm = DefaultTripPlannerApi.TypeDmTfnswDmRequest.stop,
            nameDm = stopId,
            mode = DefaultTripPlannerApi.ModeTfnswDmRequest.direct,
            itdDate = dateTimeOptions?.get("itdDate"),
            itdTime = dateTimeOptions?.get("itdTime"),
            excludedMeans = DefaultTripPlannerApi.ExcludedMeansTfnswDmRequest.checkbox.takeIf { excludedModes.isNotEmpty() },
            exclMOT1 = DefaultTripPlannerApi.ExclMOT1TfnswDmRequest._1.takeIf {
                excludedModes.contains(TransportMode.TRAIN.value.toString())
            },
            exclMOT4 = DefaultTripPlannerApi.ExclMOT4TfnswDmRequest._1.takeIf {
                excludedModes.contains(TransportMode.LIGHT_RAIL.value.toString())
            },
            exclMOT5 = DefaultTripPlannerApi.ExclMOT5TfnswDmRequest._1.takeIf {
                excludedModes.contains(TransportMode.BUS.value.toString())
            },
            exclMOT7 = DefaultTripPlannerApi.ExclMOT7TfnswDmRequest._1.takeIf {
                excludedModes.contains(TransportMode.COACH.value.toString())
            },
            exclMOT9 = DefaultTripPlannerApi.ExclMOT9TfnswDmRequest._1.takeIf {
                excludedModes.contains(TransportMode.FERRY.value.toString())
            },
            exclMOT11 = DefaultTripPlannerApi.ExclMOT11TfnswDmRequest._1.takeIf {
                excludedModes.contains(TransportMode.SCHOOL_BUS.value.toString())
            },
            tfNSWDM = null,
            version = TFNSWApiVersion
        )
        if (!response.isSuccessful) {
            throw HttpException(response)
        }
        return response.body()?.stopEvents?.let { events ->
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
                                info.infoLinks
                                TripPlannerAlert(
                                    id = info.id ?: UUID.randomUUID().toString(),
                                    priority = info.priority.toString(),
                                    infoLinks = info.infoLinks ?: listOf(),
                                )
                            } ?: listOf(),
                            properties = event.properties?.let { props ->
                                TripPlannerLegProperties(
                                    PlanWheelChairAccess = props.wheelchairAccess?.let {
                                        if (it == DepartureMonitorResponseStopEventProperties.WheelchairAccess.`true`) "1" else "0"
                                    },
                                )
                            }
                        )
                    )
                )
            }
        } ?: throw IOException("Missing stopEvents in response")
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
        getMore: Int?
    ): Map<String, String> {
        if (settings.date != null || settings.time != null) {
            return getDateTimeOptions(
                settings.getDateTime().plusMinutes((getMore ?: 0).toLong()),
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
                "version" to TFNSWApiVersion,
                "outputFormat" to "rapidJSON",
                "TfNSWSF" to "true",
                "type_sf" to "stop",
                "name_sf" to search
            )
        )
        var locations = if (excludedModes.isNotEmpty()) {
            val includedModes = getIncludedModes(excludedModes).map { it.value }
            response.locations.filter { location ->
                location.productClasses.any { includedModes.contains(it) }
            }
        } else {
            response.locations
        }
        locations = locations.sortedWith { o1, o2 ->
            if (o1.productClasses.size != o2.productClasses.size) {
                o2.productClasses.size - o1.productClasses.size
            } else {
                o2.matchQuality - o1.matchQuality
            }
        }
        Log.v("NetworkAPIRequest getStops", search)
        return GenericStopFinderResponse(
            locations = locations.map {
                GenericStopFinderLocation(
                    it.id,
                    it.name,
                    it.productClasses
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
                "version" to TFNSWApiVersion,
                "outputFormat" to "rapidJSON",
                "coordOutputFormat" to "EPSG:4326",
                "coord" to "${longitude}:${latitude}:EPSG:4326",
                "inclFilter" to "1",
                "type_1" to "BUS_POINT",
                "radius_1" to "500",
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
            if (stopId.startsWith("G")) {
                loc.transportModes.add(TransportMode.BUS.value)
            } else if (name.contains("Station", true)) {
                loc.transportModes.add(TransportMode.TRAIN.value)
            }
            if (stop.properties.STOP_AREA_NAME?.startsWith("F") == true) {
                loc.transportModes.add(TransportMode.FERRY.value)
            }
            if (stop.properties.STOP_AREA_NAME?.startsWith("LR") == true) {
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

    override suspend fun getRealtimeForTrips(journeys: List<TripPlannerJourney>): List<TripPlannerJourney> =
        coroutineScope {
            val requests = journeys.flatMap { journey ->
                journey.getLegsWithIds().mapNotNull {
                    val mode = it.transportation.product?.propertyClass?.toString()
                    val id = it.getId()
                    val operator = it.transportation.operator?.id
                    if (mode == null || id == null || operator == null) {
                        null
                    } else {
                        RealtimeRequest(
                            mode = mode,
                            id = id,
                            operator = operator
                        )
                    }
                }
            }

            val itemsList: List<ResponseItem> = realtimeService.getRealtime(
                mapOf("mode" to requests.map { it.mode }.toSet().sorted().joinToString("-")),
                RealtimeProxyBody(requests = requests)
            ).itemsList

            journeys.map { journey ->
                val legs = journey.legs.map { leg ->
                    val response = itemsList.firstOrNull { it.id == leg.getId() }
                    if (response?.hasMessage() == true) {
                        addRealtimeToLeg(leg = leg, message = response.message)
                    } else {
                        leg
                    }
                }
                journey.copy(
                    legs = legs
                )
                    .applyHasRealtime()
                    .applyIsCancelled()
            }
        }

    private fun addRealtimeToLeg(
        leg: TripPlannerLeg,
        message: FeedMessage
    ): TripPlannerLeg {
        val legs = message.entityList
        val originStop = findRealtimeStopInLegs(stopId = leg.origin.id, legs = legs)
        val destStop = findRealtimeStopInLegs(stopId = leg.destination.id, legs = legs)
        val exactLeg = message.entityList.firstOrNull { isExactMatch(it, leg.getId()) }
        val isCancelled =
            exactLeg?.tripUpdate?.trip?.scheduleRelationship == TripDescriptor.ScheduleRelationship.CANCELED
        var occupancy: StopTimeUpdate.OccupancyStatus? = null
        var carriages: List<CarriageDescriptor> = listOf()

        val stopSequence = leg.stopSequence.map { stop ->
            val stopUpdate =
                findRealtimeStopInLegs(stopId = stop.id, legs = legs) ?: return@map stop
            if (occupancy == null) {
                occupancy = stopUpdate.departureOccupancyStatus
            }
            if (carriages.isEmpty()) {
                carriages = stopUpdate.getExtension(carriageSeqPredictiveOccupancy)
            }
            stop.applyStopTimeUpdate(
                departureDelay = stopUpdate.departure?.delay,
                arrivalDelay = stopUpdate.arrival?.delay
            ).applyScheduleRelationship(stopUpdate.scheduleRelationship)
        }

        val origin = if (originStop == null) {
            leg.origin
        } else leg.origin
            .applyStopTimeUpdate(departureDelay = originStop.departure?.delay)
            .applyScheduleRelationship(originStop.scheduleRelationship)

        val destination = if (leg.isDepartureOnly) {
            leg.destination.copy(
                arrivalTimePlanned = origin.departureTimePlanned,
                arrivalTimeEstimated = origin.departureTimeEstimated,
                hasRealtime = origin.hasRealtime,
                isSkipped = origin.isSkipped,
            )
        } else if (destStop == null) {
            leg.destination
        } else leg.destination
            .applyStopTimeUpdate(arrivalDelay = destStop.arrival?.delay)
            .applyScheduleRelationship(destStop.scheduleRelationship)

        return leg.copy(
            occupancy = occupancy,
            carriages = carriages.sortedBy { it.positionInConsist }
                .map { it.departureOccupancyStatus },
            origin = origin,
            destination = destination,
            stopSequence = stopSequence
        )
            .applyHasRealtime()
            .applyIsCancelled(isCancelled)
    }

    private fun isExactMatch(entity: FeedEntity, realtimeId: String?): Boolean {
        if (realtimeId == null) {
            return false
        }
        val entityTripId = entity.tripUpdate.trip.tripId
        if (entityTripId == realtimeId) {
            // For non-rail exact matches
            return true
        }
        val parsedTripId = parseTripId(realtimeId)
        val parsedEntityId = parseTripId(entityTripId)
        return if (parsedEntityId == null || parsedTripId == null) {
            false
        } else parsedEntityId.tripName == parsedTripId.tripName
    }

    private fun findRealtimeLegs(messages: List<FeedMessage>, id: String?): List<FeedEntity> {
        if (id.isNullOrEmpty()) return listOf()
        val parsedTripId = parseTripId(id)
        var exactMatch: FeedEntity? = null
        val partialMatches = mutableListOf<FeedEntity>()
        for (message in messages) {
            for (entity in message.entityList) {
                val entityTripId = entity.tripUpdate.trip.tripId
                if (id == entityTripId) {
                    exactMatch = entity
                    continue
                }
                val parsedEntityId = parseTripId(entityTripId)
                if (parsedEntityId == null || parsedTripId == null) {
                    continue
                }
                if (parsedEntityId.tripName == parsedTripId.tripName) {
                    exactMatch = entity
                } else if (parsedEntityId.tripNameShared == parsedTripId.tripNameShared) {
                    partialMatches.add(entity)
                }
            }
        }
        if (exactMatch != null) {
            partialMatches.add(0, exactMatch)
        }

        return partialMatches
    }

    private fun findRealtimeStopInLegs(stopId: String, legs: List<FeedEntity>): StopTimeUpdate? {
        for (leg in legs) {
            for (stop in leg.tripUpdate.stopTimeUpdateList) {
                if (stop.stopId == stopId) {
                    return stop
                }
            }
        }
        return null
    }
}
