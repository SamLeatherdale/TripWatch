package com.samleatherdale.tripwatch.common.model.mocks

import com.google.transit.realtime.GtfsRealtimeTrains.CarriageDescriptor.OccupancyStatus
import com.google.transit.realtime.GtfsRealtimeTrains.TripUpdate.StopTimeUpdate
import com.samleatherdale.tripwatch.common.model.AlarmSettings
import com.samleatherdale.tripwatch.common.model.AlertPriority
import com.samleatherdale.tripwatch.common.model.FareType
import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.model.SavedTrip
import com.samleatherdale.tripwatch.common.model.SavedTripPlannerJourney
import com.samleatherdale.tripwatch.common.model.ScheduledTripSettings
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.TripPlannerAlert
import com.samleatherdale.tripwatch.common.model.TripPlannerDestination
import com.samleatherdale.tripwatch.common.model.TripPlannerFare
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.common.model.TripPlannerLeg
import com.samleatherdale.tripwatch.common.model.TripPlannerLegProperties
import com.samleatherdale.tripwatch.common.model.TripPlannerOrigin
import com.samleatherdale.tripwatch.common.model.TripPlannerOriginProperties
import com.samleatherdale.tripwatch.common.model.TripPlannerStop
import com.samleatherdale.tripwatch.common.model.TripPlannerStopProperties
import com.samleatherdale.tripwatch.common.model.TripPlannerTicket
import com.samleatherdale.tripwatch.common.model.TripPlannerTicketProperties
import com.samleatherdale.tripwatch.common.model.TripPlannerTransportation
import com.samleatherdale.tripwatch.common.model.TripPlannerTransportationProperties
import com.samleatherdale.tripwatch.common.model.TripStatus
import com.samleatherdale.tripwatch.common.model.WearHelloPayload
import com.samleatherdale.tripwatch.common.util.parseApiDateTime
import com.samleatherdale.tripwatch.common.util.serializeApiDateTime
import org.openapitools.client.tfnsw.models.ParentLocation
import org.openapitools.client.tfnsw.models.RouteProduct
import org.openapitools.client.tfnsw.models.TripRequestResponseJourneyLegStopInfoLink
import org.openapitools.client.tfnsw.models.TripTransportationOperator
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Deterministic, realistic Sydney multi-mode fixtures anchored at Tue 12 May 2026 08:42 AEST
 * for Compose Previews and documentation screenshots.
 */
object DocsFixtures {
    val SYDNEY_ZONE: ZoneId = ZoneId.of("Australia/Sydney")
    val NOW: ZonedDateTime = ZonedDateTime.of(2026, 5, 12, 8, 42, 0, 0, SYDNEY_ZONE)
    val NOW_LOCAL_DATE: LocalDate = NOW.toLocalDate()
    val NOW_LOCAL_TIME: LocalTime = NOW.toLocalTime()
    val NOW_LOCAL_DATE_TIME: LocalDateTime = NOW.toLocalDateTime()

    private fun atOffset(minutes: Long, seconds: Long = 0): String =
        serializeApiDateTime(NOW.plusMinutes(minutes).plusSeconds(seconds))

    // Authentic Sydney TfNSW stops
    val stopParramatta = GenericStopFinderLocation(
        id = "215020",
        name = "Parramatta Station, Parramatta",
        transportModes = listOf(
            TransportMode.TRAIN.value,
            TransportMode.BUS.value,
            TransportMode.COACH.value,
            TransportMode.SCHOOL_BUS.value,
        ),
        isStarred = true,
        modesFetched = true,
    )

    val stopCentral = GenericStopFinderLocation(
        id = "10101100",
        name = "Central Station, Sydney",
        transportModes = listOf(
            TransportMode.TRAIN.value,
            TransportMode.METRO.value,
            TransportMode.LIGHT_RAIL.value,
            TransportMode.BUS.value,
            TransportMode.COACH.value,
        ),
        isStarred = true,
        modesFetched = true,
    )

    val stopCircularQuay = GenericStopFinderLocation(
        id = "200020",
        name = "Circular Quay Station, Sydney",
        transportModes = listOf(
            TransportMode.TRAIN.value,
            TransportMode.LIGHT_RAIL.value,
            TransportMode.BUS.value,
            TransportMode.FERRY.value,
        ),
        modesFetched = true,
    )

    val stopEpping = GenericStopFinderLocation(
        id = "212110",
        name = "Epping Station, Epping",
        transportModes = listOf(
            TransportMode.TRAIN.value,
            TransportMode.METRO.value,
            TransportMode.BUS.value,
        ),
        modesFetched = true,
    )

    val stopChatswood = GenericStopFinderLocation(
        id = "206710",
        name = "Chatswood Station, Chatswood",
        transportModes = listOf(
            TransportMode.TRAIN.value,
            TransportMode.METRO.value,
            TransportMode.BUS.value,
        ),
        excludedModes = setOf(TransportMode.BUS.value.toString(), TransportMode.TRAIN.value.toString()),
        modesFetched = true,
    )

    val stopStrathfield = GenericStopFinderLocation(
        id = "213510",
        name = "Strathfield Station, Strathfield",
        transportModes = listOf(
            TransportMode.TRAIN.value,
            TransportMode.BUS.value,
        ),
        modesFetched = true,
    )

    val stopRydalmereWharf = GenericStopFinderLocation(
        id = "211655",
        name = "Rydalmere Wharf, Rydalmere",
        transportModes = listOf(TransportMode.FERRY.value),
        modesFetched = true,
    )

    val stopWestmeadHospitalLr = GenericStopFinderLocation(
        id = "10101714",
        name = "Childrens Hospital Light Rail, Westmead",
        transportModes = listOf(TransportMode.LIGHT_RAIL.value),
        modesFetched = true,
    )

    val stopParramattaStandA4 = GenericStopFinderLocation(
        id = "2150138",
        name = "Parramatta Station, Stand A4, Parramatta",
        transportModes = listOf(TransportMode.BUS.value),
        modesFetched = true,
    )

    val stopTownHall = GenericStopFinderLocation(
        id = "200070",
        name = "Town Hall Station, Sydney",
        transportModes = listOf(
            TransportMode.TRAIN.value,
            TransportMode.LIGHT_RAIL.value,
            TransportMode.BUS.value,
        ),
        modesFetched = true,
    )

    val recentStops = listOf(
        stopParramatta,
        stopCentral,
        stopCircularQuay,
        stopRydalmereWharf,
        stopWestmeadHospitalLr,
    )

    val searchResultStops = listOf(
        stopEpping,
        stopChatswood,
        stopStrathfield,
        stopParramattaStandA4,
    )

    val currentTrip = SavedTrip(
        stops = listOf(
            stopParramatta.copy(name = "Parramatta"),
            stopCentral.copy(name = "Central"),
        ),
        added = NOW_LOCAL_DATE_TIME.minusDays(14),
        modified = NOW_LOCAL_DATE_TIME.minusMinutes(5),
    )

    val multiLegSavedTrip = SavedTrip(
        stops = listOf(stopParramatta, stopEpping, stopChatswood),
        added = NOW_LOCAL_DATE_TIME.minusDays(7),
        modified = NOW_LOCAL_DATE_TIME.minusHours(2),
    )

    val ferrySavedTrip = SavedTrip(
        stops = listOf(stopRydalmereWharf, stopCircularQuay),
        added = NOW_LOCAL_DATE_TIME.minusDays(3),
        modified = NOW_LOCAL_DATE_TIME.minusDays(1),
    )

    val singleStopDepartureTrip = SavedTrip(
        stops = listOf(stopParramatta),
        added = NOW_LOCAL_DATE_TIME.minusDays(1),
        modified = NOW_LOCAL_DATE_TIME.minusMinutes(2),
    )

    val activeSchedule = ScheduledTripSettings(
        isSavedTrip = false,
        isActive = true,
        isDeparture = false,
        modified = NOW_LOCAL_DATE_TIME.minusMinutes(10),
        date = LocalDate.of(2026, 5, 13),
        time = LocalTime.of(9, 15),
    )

    val phonePayload = WearHelloPayload(
        currentTrip = currentTrip,
        savedTrips = listOf(multiLegSavedTrip, ferrySavedTrip),
        scheduledTrip = activeSchedule,
        recentStops = recentStops,
    )

    // Realistic TfNSW carriage occupancies (8-car Waratah train)
    private val waratahCarriages = listOf(
        OccupancyStatus.MANY_SEATS_AVAILABLE,
        OccupancyStatus.MANY_SEATS_AVAILABLE,
        OccupancyStatus.FEW_SEATS_AVAILABLE,
        OccupancyStatus.STANDING_ROOM_ONLY,
        OccupancyStatus.STANDING_ROOM_ONLY,
        OccupancyStatus.FEW_SEATS_AVAILABLE,
        OccupancyStatus.MANY_SEATS_AVAILABLE,
        OccupancyStatus.MANY_SEATS_AVAILABLE,
    )

    // Priority-sorted realistic TfNSW service alerts (HTML content)
    val sampleAlerts: List<TripPlannerAlert> = listOf(
        TripPlannerAlert(
            priority = AlertPriority.High.value,
            id = "doc-alert-high",
            infoLinks = listOf(
                TripRequestResponseJourneyLegStopInfoLink(
                    subtitle = "Urgent signal repair near Strathfield",
                    urlText = "Urgent signal repair near Strathfield",
                    content = "<div>Services on the <b>T1 Western Line</b> and <b>T2 Inner West Line</b> are experiencing delays of up to 10 minutes due to urgent signal repairs near Strathfield.</div><div>Please allow extra travel time and check station screens before boarding.</div>",
                )
            ),
        ),
        TripPlannerAlert(
            priority = AlertPriority.Normal.value,
            id = "doc-alert-normal",
            infoLinks = listOf(
                TripRequestResponseJourneyLegStopInfoLink(
                    subtitle = "Rear carriage closed on Tangara sets",
                    urlText = "Rear carriage closed on Tangara sets",
                    content = "<div>On Tangara trains, the rear carriage is temporarily closed after 8pm as part of proactive security measures.</div><div>Please travel in other carriages and check the carriage indicator before boarding.</div>",
                )
            ),
        ),
        TripPlannerAlert(
            priority = AlertPriority.Low.value,
            id = "doc-alert-low",
            infoLinks = listOf(
                TripRequestResponseJourneyLegStopInfoLink(
                    subtitle = "Lift maintenance at Central Station",
                    urlText = "Lift maintenance at Central Station",
                    content = "<div>The lift connecting Platform 16 to the Suburban Concourse will undergo scheduled maintenance until 2pm.</div><div>Accessible access remains available via the Grand Concourse ramp.</div>",
                )
            ),
        ),
        TripPlannerAlert(
            priority = AlertPriority.VeryLow.value,
            id = "doc-alert-info",
            infoLinks = listOf(
                TripRequestResponseJourneyLegStopInfoLink(
                    subtitle = "Quiet carriages in cars 1 and 8",
                    urlText = "Quiet carriages in cars 1 and 8",
                    content = "<div>Please keep conversations low and devices on silent when travelling in quiet carriages.</div>",
                )
            ),
        ),
    )

    private fun origin(
        id: String,
        name: String,
        disassembledName: String,
        parentId: String,
        parentName: String,
        plannedMin: Long,
        estMin: Long,
        productClasses: List<Int>,
        wheelchair: String = "true",
        cars: String? = null,
        travelInCarsFrom: String? = null,
        travelInCarsTo: String? = null,
        travelInCarsMessage: String? = null,
        hasRealtime: Boolean = true,
    ) = TripPlannerOrigin(
        id = id,
        name = name,
        disassembledName = disassembledName,
        parent = ParentLocation(id = parentId, name = parentName),
        productClasses = productClasses,
        departureTimePlanned = atOffset(plannedMin),
        departureTimeEstimated = atOffset(estMin),
        properties = TripPlannerOriginProperties(
            WheelchairAccess = wheelchair,
            NumberOfCars = cars,
            TravelInCarsFrom = travelInCarsFrom,
            TravelInCarsTo = travelInCarsTo,
            TravelInCarsMessage = travelInCarsMessage,
        ),
        hasRealtime = hasRealtime,
    )

    private fun destination(
        id: String,
        name: String,
        disassembledName: String,
        parentId: String,
        parentName: String,
        plannedMin: Long,
        estMin: Long,
        productClasses: List<Int>,
        wheelchair: String = "true",
        hasRealtime: Boolean = true,
    ) = TripPlannerDestination(
        id = id,
        name = name,
        disassembledName = disassembledName,
        parent = ParentLocation(id = parentId, name = parentName),
        productClasses = productClasses,
        arrivalTimePlanned = atOffset(plannedMin),
        arrivalTimeEstimated = atOffset(estMin),
        properties = TripPlannerStopProperties(WheelchairAccess = wheelchair),
        hasRealtime = hasRealtime,
    )

    private fun stop(
        id: String,
        name: String,
        disassembledName: String,
        parentId: String,
        parentName: String,
        plannedMin: Long,
        estMin: Long,
        productClasses: List<Int>,
        dwellMin: Long = 1,
        hasRealtime: Boolean = true,
        isSkipped: TripStatus = TripStatus.None,
    ) = TripPlannerStop(
        id = id,
        name = name,
        disassembledName = disassembledName,
        parent = ParentLocation(id = parentId, name = parentName),
        productClasses = productClasses,
        arrivalTimePlanned = atOffset(plannedMin),
        arrivalTimeEstimated = atOffset(estMin),
        departureTimePlanned = atOffset(plannedMin + dwellMin),
        departureTimeEstimated = atOffset(estMin + dwellMin),
        properties = TripPlannerStopProperties(WheelchairAccess = "true"),
        hasRealtime = hasRealtime,
        isSkipped = isSkipped,
    )

    private fun transport(
        line: String,
        fullName: String,
        headsign: String,
        mode: TransportMode,
        operatorName: String,
        tripId: String?,
    ) = TripPlannerTransportation(
        name = fullName,
        disassembledName = line,
        number = fullName,
        description = headsign,
        product = RouteProduct(name = mode.niceName, propertyClass = mode.value, iconId = mode.value),
        operator = TripTransportationOperator(id = operatorName.lowercase().replace(" ", "-"), name = operatorName),
        properties = tripId?.let { TripPlannerTransportationProperties(RealtimeTripId = it) },
        mode = mode,
    )

    // Flagship T1 Train leg with rich intermediate stops (including a skipped stop), carriages, wheelchair, alerts
    val t1Leg: TripPlannerLeg = TripPlannerLeg(
        origin = origin(
            id = "2150413",
            name = "Parramatta, Parramatta Station, Platform 3",
            disassembledName = "Parramatta Station, Platform 3",
            parentId = "215020",
            parentName = "Parramatta Station, Parramatta",
            plannedMin = 5,
            estMin = 5,
            productClasses = listOf(1, 5),
            cars = "8",
            travelInCarsFrom = "1",
            travelInCarsTo = "6",
            travelInCarsMessage = "front carriages",
        ),
        destination = destination(
            id = "2000336",
            name = "Sydney, Central Station, Platform 16",
            disassembledName = "Central Station, Platform 16",
            parentId = "10101100",
            parentName = "Central Station, Sydney",
            plannedMin = 31,
            estMin = 31,
            productClasses = listOf(1, 2, 4, 5),
        ),
        transportation = transport(
            line = "T1",
            fullName = "T1 North Shore & Western Line",
            headsign = "Berowra via Gordon",
            mode = TransportMode.TRAIN,
            operatorName = "Sydney Trains",
            tripId = "doc-t1-0847",
        ),
        stopSequence = listOf(
            stop(
                id = "2150413",
                name = "Parramatta, Parramatta Station, Platform 3",
                disassembledName = "Parramatta Station, Platform 3",
                parentId = "215020",
                parentName = "Parramatta Station, Parramatta",
                plannedMin = 5,
                estMin = 5,
                productClasses = listOf(1, 5),
                dwellMin = 0,
                hasRealtime = true,
            ),
            stop(
                id = "2142313",
                name = "Granville, Granville Station, Platform 3",
                disassembledName = "Granville Station, Platform 3",
                parentId = "214210",
                parentName = "Granville Station, Granville",
                plannedMin = 8,
                estMin = 8,
                productClasses = listOf(1, 5),
                hasRealtime = true,
            ),
            stop(
                id = "2141313",
                name = "Lidcombe, Lidcombe Station, Platform 3",
                disassembledName = "Lidcombe Station, Platform 3",
                parentId = "214110",
                parentName = "Lidcombe Station, Lidcombe",
                plannedMin = 13,
                estMin = 15,
                productClasses = listOf(1, 5),
                hasRealtime = true,
            ),
            stop(
                id = "2135314",
                name = "Strathfield, Strathfield Station, Platform 4",
                disassembledName = "Strathfield Station, Platform 4",
                parentId = "213510",
                parentName = "Strathfield Station, Strathfield",
                plannedMin = 19,
                estMin = 19,
                productClasses = listOf(1, 5),
                hasRealtime = true,
                isSkipped = TripStatus.Skipped,
            ),
            stop(
                id = "2015311",
                name = "Redfern, Redfern Station, Platform 1",
                disassembledName = "Redfern Station, Platform 1",
                parentId = "201510",
                parentName = "Redfern Station, Redfern",
                plannedMin = 27,
                estMin = 28,
                productClasses = listOf(1, 5),
                hasRealtime = false,
            ),
            stop(
                id = "2000336",
                name = "Sydney, Central Station, Platform 16",
                disassembledName = "Central Station, Platform 16",
                parentId = "10101100",
                parentName = "Central Station, Sydney",
                plannedMin = 31,
                estMin = 31,
                productClasses = listOf(1, 2, 4, 5),
                hasRealtime = true,
            ),
        ),
        infos = sampleAlerts,
        properties = TripPlannerLegProperties(PlanLowFloorVehicle = "1", PlanWheelChairAccess = "1"),
        hasRealtime = true,
        carriages = waratahCarriages,
        occupancy = StopTimeUpdate.OccupancyStatus.FEW_SEATS_AVAILABLE,
    )

    val t1OnTimeJourney: TripPlannerJourney = TripPlannerJourney(
        interchanges = 0,
        legs = listOf(t1Leg),
        fare = TripPlannerFare(
            tickets = listOf(
                TripPlannerTicket(
                    id = "doc-ticket-adult",
                    person = FareType.ADULT.person,
                    fromLeg = 0,
                    toLeg = 0,
                    properties = TripPlannerTicketProperties(priceTotalFare = "4.72"),
                )
            )
        ),
        hasRealtime = true,
    ).init(null)

    // M1 Metro leg (early: -2m)
    private val m1EarlyLeg = TripPlannerLeg(
        origin = origin(
            id = "2121301",
            name = "Epping, Epping Station, Platform 1",
            disassembledName = "Epping Station, Platform 1",
            parentId = "212110",
            parentName = "Epping Station, Epping",
            plannedMin = 9,
            estMin = 7,
            productClasses = listOf(2, 1),
        ),
        destination = destination(
            id = "2067301",
            name = "Chatswood, Chatswood Station, Platform 1",
            disassembledName = "Chatswood Station, Platform 1",
            parentId = "206710",
            parentName = "Chatswood Station, Chatswood",
            plannedMin = 21,
            estMin = 19,
            productClasses = listOf(2, 1),
        ),
        transportation = transport(
            line = "M1",
            fullName = "Sydney Metro M1 North West & Bankstown",
            headsign = "Sydenham via City",
            mode = TransportMode.METRO,
            operatorName = "Metro Trains Sydney",
            tripId = "doc-m1-0849",
        ),
        hasRealtime = true,
        occupancy = StopTimeUpdate.OccupancyStatus.MANY_SEATS_AVAILABLE,
    )

    // 601 Bus leg (bit late: +1m)
    private val bus601BitLateLeg = TripPlannerLeg(
        origin = origin(
            id = "2150138",
            name = "Parramatta, Parramatta Station, Stand A4",
            disassembledName = "Parramatta Station, Stand A4",
            parentId = "215020",
            parentName = "Parramatta Station, Parramatta",
            plannedMin = 10,
            estMin = 11,
            productClasses = listOf(5),
        ),
        destination = destination(
            id = "2155384",
            name = "Rouse Hill, Rouse Hill Station",
            disassembledName = "Rouse Hill Station",
            parentId = "2155384",
            parentName = "Rouse Hill Station",
            plannedMin = 44,
            estMin = 45,
            productClasses = listOf(2, 5),
        ),
        transportation = transport(
            line = "601",
            fullName = "Bus Route 601",
            headsign = "Rouse Hill Station",
            mode = TransportMode.BUS,
            operatorName = "Hillsbus",
            tripId = "doc-601-0853",
        ),
        hasRealtime = true,
    )

    // Realistic Parramatta -> Central T1/T9 journeys (all 6 realtime statuses)
    private fun parraToCentralT1Leg(
        tripId: String,
        platform: String = "3",
        destPlatform: String = "16",
        plannedDepMin: Long,
        estDepMin: Long,
        durationMin: Long = 26,
        isCancelled: TripStatus = TripStatus.None,
    ) = TripPlannerLeg(
        origin = origin(
            id = if (platform == "2") "2150412" else "2150413",
            name = "Parramatta, Parramatta Station, Platform $platform",
            disassembledName = "Parramatta Station, Platform $platform",
            parentId = "215020",
            parentName = "Parramatta Station, Parramatta",
            plannedMin = plannedDepMin,
            estMin = estDepMin,
            productClasses = listOf(1, 5),
        ),
        destination = destination(
            id = if (destPlatform == "17") "2000337" else "2000336",
            name = "Sydney, Central Station, Platform $destPlatform",
            disassembledName = "Central Station, Platform $destPlatform",
            parentId = "10101100",
            parentName = "Central Station, Sydney",
            plannedMin = plannedDepMin + durationMin,
            estMin = estDepMin + durationMin,
            productClasses = listOf(1, 2, 4, 5),
        ),
        transportation = transport(
            line = "T1",
            fullName = "T1 North Shore & Western Line",
            headsign = "Berowra via Gordon",
            mode = TransportMode.TRAIN,
            operatorName = "Sydney Trains",
            tripId = tripId,
        ),
        hasRealtime = true,
        isCancelled = isCancelled,
    )

    private fun parraToCentralViaT9Journey(
        tripIdPrefix: String,
        plannedDepMin: Long,
        delayMin: Long,
    ): TripPlannerJourney {
        val estDepMin = plannedDepMin + delayMin
        val leg1 = TripPlannerLeg(
            origin = origin(
                id = "2150413",
                name = "Parramatta, Parramatta Station, Platform 3",
                disassembledName = "Parramatta Station, Platform 3",
                parentId = "215020",
                parentName = "Parramatta Station, Parramatta",
                plannedMin = plannedDepMin,
                estMin = estDepMin,
                productClasses = listOf(1, 5),
            ),
            destination = destination(
                id = "2135314",
                name = "Strathfield, Strathfield Station, Platform 4",
                disassembledName = "Strathfield Station, Platform 4",
                parentId = "213510",
                parentName = "Strathfield Station, Strathfield",
                plannedMin = plannedDepMin + 14,
                estMin = estDepMin + 14,
                productClasses = listOf(1, 5),
            ),
            transportation = transport(
                line = "T1",
                fullName = "T1 North Shore & Western Line",
                headsign = "Berowra via Gordon",
                mode = TransportMode.TRAIN,
                operatorName = "Sydney Trains",
                tripId = "$tripIdPrefix-t1",
            ),
            hasRealtime = true,
        )
        val leg2 = TripPlannerLeg(
            origin = origin(
                id = "2135313",
                name = "Strathfield, Strathfield Station, Platform 3",
                disassembledName = "Strathfield Station, Platform 3",
                parentId = "213510",
                parentName = "Strathfield Station, Strathfield",
                plannedMin = plannedDepMin + 18,
                estMin = estDepMin + 18,
                productClasses = listOf(1, 5),
            ),
            destination = destination(
                id = "2000337",
                name = "Sydney, Central Station, Platform 17",
                disassembledName = "Central Station, Platform 17",
                parentId = "10101100",
                parentName = "Central Station, Sydney",
                plannedMin = plannedDepMin + 32,
                estMin = estDepMin + 32,
                productClasses = listOf(1, 2, 4, 5),
            ),
            transportation = transport(
                line = "T9",
                fullName = "T9 Northern Line",
                headsign = "Hornsby via Central",
                mode = TransportMode.TRAIN,
                operatorName = "Sydney Trains",
                tripId = "$tripIdPrefix-t9",
            ),
            hasRealtime = true,
        )
        return TripPlannerJourney(interchanges = 1, legs = listOf(leg1, leg2), hasRealtime = true).init(null)
    }

    // Parramatta -> Central trip list (T1 direct and T1 -> T9 via Strathfield) showcasing
    // on-time, early, bit-late, late, very-late, and cancelled statuses
    val mixedModeTripList: List<TripPlannerJourney> = listOf(
        t1OnTimeJourney,
        TripPlannerJourney(
            interchanges = 0,
            legs = listOf(parraToCentralT1Leg(tripId = "doc-t1-0852", plannedDepMin = 10, estDepMin = 8)),
            hasRealtime = true,
        ).init(null),
        parraToCentralViaT9Journey(tripIdPrefix = "doc-0855", plannedDepMin = 13, delayMin = 1),
        TripPlannerJourney(
            interchanges = 0,
            legs = listOf(parraToCentralT1Leg(tripId = "doc-t1-0902", plannedDepMin = 20, estDepMin = 24)),
            hasRealtime = true,
        ).init(null),
        parraToCentralViaT9Journey(tripIdPrefix = "doc-0910", plannedDepMin = 28, delayMin = 7),
        TripPlannerJourney(
            interchanges = 0,
            legs = listOf(
                parraToCentralT1Leg(
                    tripId = "doc-t1-0918",
                    platform = "2",
                    destPlatform = "17",
                    plannedDepMin = 36,
                    estDepMin = 36,
                    isCancelled = TripStatus.Cancelled,
                )
            ),
            hasRealtime = true,
            isCancelled = TripStatus.Cancelled,
        ).init(null),
    )

    // Single-stop departure monitor list from Parramatta Station
    val departureMonitorList: List<TripPlannerJourney> = listOf(
        t1Leg.copy(isDepartureOnly = true),
        bus601BitLateLeg.copy(isDepartureOnly = true),
        TripPlannerLeg(
            origin = origin(
                id = "2150141",
                name = "Parramatta, Parramatta Station, Stand B2",
                disassembledName = "Parramatta Station, Stand B2",
                parentId = "215020",
                parentName = "Parramatta Station, Parramatta",
                plannedMin = 14,
                estMin = 14,
                productClasses = listOf(5),
            ),
            destination = destination(
                id = "206710",
                name = "Hornsby Station",
                disassembledName = "Hornsby",
                parentId = "207710",
                parentName = "Hornsby Station",
                plannedMin = 56,
                estMin = 56,
                productClasses = listOf(5, 1),
            ),
            transportation = transport(
                line = "M60",
                fullName = "Bus Route M60",
                headsign = "Hornsby",
                mode = TransportMode.BUS,
                operatorName = "Busways",
                tripId = "doc-m60-0856",
            ),
            hasRealtime = true,
            isDepartureOnly = true,
        ),
        TripPlannerLeg(
            origin = origin(
                id = "2150411",
                name = "Parramatta, Parramatta Station, Platform 1",
                disassembledName = "Parramatta Station, Platform 1",
                parentId = "215020",
                parentName = "Parramatta Station, Parramatta",
                plannedMin = 17,
                estMin = 21,
                productClasses = listOf(1),
            ),
            destination = destination(
                id = "200020",
                name = "Sydney, Circular Quay, Platform 1",
                disassembledName = "Circular Quay",
                parentId = "200020",
                parentName = "Circular Quay Station, Sydney",
                plannedMin = 52,
                estMin = 56,
                productClasses = listOf(1),
            ),
            transportation = transport(
                line = "T2",
                fullName = "T2 Inner West & Leppington Line",
                headsign = "City Circle",
                mode = TransportMode.TRAIN,
                operatorName = "Sydney Trains",
                tripId = "doc-t2-0859",
            ),
            hasRealtime = true,
            isDepartureOnly = true,
        ),
    ).map { leg ->
        TripPlannerJourney(
            interchanges = 0,
            legs = listOf(leg),
            isDepartureOnly = true,
            hasRealtime = true,
        ).init(null)
    }

    // Multi-leg journey for navigation mode: T1 -> WALK -> L1/M1
    val multiLegNavigationJourney: TripPlannerJourney = TripPlannerJourney(
        interchanges = 1,
        legs = listOf(
            t1Leg.copy(
                destination = destination(
                    id = "2135314",
                    name = "Strathfield, Strathfield Station, Platform 4",
                    disassembledName = "Strathfield Station, Platform 4",
                    parentId = "213510",
                    parentName = "Strathfield Station, Strathfield",
                    plannedMin = 17,
                    estMin = 17,
                    productClasses = listOf(1, 5),
                ),
            ),
            TripPlannerLeg(
                origin = origin(
                    id = "2135314",
                    name = "Strathfield, Strathfield Station, Platform 4",
                    disassembledName = "Strathfield Station, Platform 4",
                    parentId = "213510",
                    parentName = "Strathfield Station, Strathfield",
                    plannedMin = 17,
                    estMin = 17,
                    productClasses = listOf(100),
                ),
                destination = destination(
                    id = "2135312",
                    name = "Strathfield, Strathfield Station, Platform 2",
                    disassembledName = "Strathfield Station, Platform 2",
                    parentId = "213510",
                    parentName = "Strathfield Station, Strathfield",
                    plannedMin = 20,
                    estMin = 20,
                    productClasses = listOf(100),
                ),
                transportation = TripPlannerTransportation(name = "footpath", mode = TransportMode.WALK),
                hasRealtime = false,
            ),
            TripPlannerLeg(
                origin = origin(
                    id = "2135312",
                    name = "Strathfield, Strathfield Station, Platform 2",
                    disassembledName = "Strathfield Station, Platform 2",
                    parentId = "213510",
                    parentName = "Strathfield Station, Strathfield",
                    plannedMin = 24,
                    estMin = 24,
                    productClasses = listOf(1, 2),
                ),
                destination = destination(
                    id = "2121301",
                    name = "Epping, Epping Station, Platform 1",
                    disassembledName = "Epping Station, Platform 1",
                    parentId = "212110",
                    parentName = "Epping Station, Epping",
                    plannedMin = 39,
                    estMin = 39,
                    productClasses = listOf(1, 2),
                ),
                transportation = transport(
                    line = "T9",
                    fullName = "T9 Northern Line",
                    headsign = "Hornsby via Epping",
                    mode = TransportMode.TRAIN,
                    operatorName = "Sydney Trains",
                    tripId = "doc-t9-0906",
                ),
                hasRealtime = true,
            ),
        ),
        hasRealtime = true,
    ).init(null)

    // Multi-leg journey with an impossible changeover (negative connection gap)
    val impossibleChangeoverJourney: TripPlannerJourney = TripPlannerJourney(
        interchanges = 1,
        legs = listOf(
            t1Leg.copy(
                origin = t1Leg.origin.copy(
                    departureTimePlanned = atOffset(5),
                    departureTimeEstimated = atOffset(10),
                ),
                destination = destination(
                    id = "2121304",
                    name = "Epping, Epping Station, Platform 4",
                    disassembledName = "Epping Station, Platform 4",
                    parentId = "212110",
                    parentName = "Epping Station, Epping",
                    plannedMin = 22,
                    estMin = 27,
                    productClasses = listOf(1, 2),
                ),
            ),
            m1EarlyLeg.copy(
                origin = m1EarlyLeg.origin.copy(
                    departureTimePlanned = atOffset(25),
                    departureTimeEstimated = atOffset(24),
                ),
                destination = m1EarlyLeg.destination.copy(
                    arrivalTimePlanned = atOffset(37),
                    arrivalTimeEstimated = atOffset(36),
                ),
            ),
        ),
        fare = TripPlannerFare(
            tickets = listOf(
                TripPlannerTicket(
                    id = "doc-ticket-change",
                    person = FareType.ADULT.person,
                    fromLeg = 0,
                    toLeg = 1,
                    properties = TripPlannerTicketProperties(priceTotalFare = "5.50"),
                )
            )
        ),
        hasRealtime = true,
    ).init(null)

    val watchedJourney: SavedTripPlannerJourney = SavedTripPlannerJourney(
        journey = t1OnTimeJourney,
        excludedModes = emptySet(),
        scheduleSettings = ScheduledTripSettings(
            isActive = false,
            modified = NOW_LOCAL_DATE_TIME,
            date = NOW_LOCAL_DATE,
            time = NOW_LOCAL_TIME,
        ),
    )

    val watchedNavigationJourney: SavedTripPlannerJourney = SavedTripPlannerJourney(
        journey = multiLegNavigationJourney,
        excludedModes = emptySet(),
        scheduleSettings = ScheduledTripSettings(
            isActive = false,
            modified = NOW_LOCAL_DATE_TIME,
            date = NOW_LOCAL_DATE,
            time = NOW_LOCAL_TIME,
        ),
    )

    val activeAlarm: AlarmSettings = AlarmSettings(
        isActive = true,
        isDeparture = true,
        offsetMinutes = 5,
        alarmId = "${t1OnTimeJourney.getId()}|0",
        tripId = t1OnTimeJourney.getId(),
        legIdx = 0,
        fromName = "Parramatta",
        toName = "Central",
        eventTime = t1Leg.getDepartureEst(),
        modified = NOW_LOCAL_DATE_TIME.minusMinutes(2),
    )

    /**
     * Shifts all timestamps in [journey] by the offset between [NOW] and [now] so standalone
     * Compose previews stay upcoming regardless of the wall clock, while Roborazzi tests keep
     * using the fixed [NOW] fixtures directly.
     */
    fun rebaseTo(journey: TripPlannerJourney, now: ZonedDateTime = ZonedDateTime.now()): TripPlannerJourney {
        val delta = Duration.between(NOW, now)
        fun shift(time: String): String = serializeApiDateTime(parseApiDateTime(time).plus(delta))
        return journey.copy(
            legs = journey.legs.map { leg ->
                leg.copy(
                    origin = leg.origin.copy(
                        departureTimePlanned = shift(leg.origin.departureTimePlanned),
                        departureTimeEstimated = shift(leg.origin.departureTimeEstimated),
                    ),
                    destination = leg.destination.copy(
                        arrivalTimePlanned = shift(leg.destination.arrivalTimePlanned),
                        arrivalTimeEstimated = shift(leg.destination.arrivalTimeEstimated),
                    ),
                    stopSequence = leg.stopSequence.map { s ->
                        s.copy(
                            arrivalTimePlanned = s.arrivalTimePlanned?.let(::shift),
                            arrivalTimeEstimated = s.arrivalTimeEstimated?.let(::shift),
                            departureTimePlanned = s.departureTimePlanned?.let(::shift),
                            departureTimeEstimated = s.departureTimeEstimated?.let(::shift),
                        )
                    },
                )
            },
        )
    }
}
