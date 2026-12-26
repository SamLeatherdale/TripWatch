package com.samleatherdale.tripwatch.common.model

import android.content.Context
import androidx.annotation.StringRes
import com.google.transit.realtime.GtfsRealtimeTrains.CarriageDescriptor.OccupancyStatus
import com.samleatherdale.tripwatch.common.R
import com.google.transit.realtime.GtfsRealtimeTrains.TripUpdate.StopTimeUpdate
import com.samleatherdale.tripwatch.common.util.*
import kotlinx.serialization.Serializable
import org.openapitools.client.tfnsw.models.*
import java.time.Duration
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

@Serializable
data class TripPlannerResponse(
    val systemMessages: List<TripPlannerSystemMessage> = listOf(),
    val journeys: List<TripPlannerJourney> = listOf()
)

@Serializable
data class TripPlannerSystemMessage(
    val type: String,
    val text: String,
)

interface TripPlannerSegment {
    fun getFromName(): String
    fun getToName(): String
    fun getDepartureEst(): ZonedDateTime
    fun getDeparturePlanned(): ZonedDateTime
    fun getArrivalEst(): ZonedDateTime
    fun getArrivalPlanned(): ZonedDateTime
}

@Serializable
data class TripPlannerJourney(
    val interchanges: Int,
    val legs: List<TripPlannerLeg>,
    val fare: TripPlannerFare? = null,
    // Custom fields
    val isDepartureOnly: Boolean = false,
    val fromApi: Boolean = true,
    var hasRealtime: Boolean? = null,
    var isCancelled: TripStatus = TripStatus.None,
    var fetchedWithSchedule: ScheduledTripSettings? = null,
) : TripPlannerSegment {
    override fun toString(): String {
        val formatter = DateTimeFormatter.ofPattern(TimeFormat12Hours)
        return "${getId()} ${getFromName()} -> ${getToName()} @ ${formatter.format(getDepartureEst())} -> ${
            formatter.format(
                getArrivalEst()
            )
        } (${getHoursMinutesDiff(getDepartureEst(), getArrivalEst())})"
    }

    fun getDepartureArrivalString(context: Context) = listOfNotNull(
        formatUserTime(context, getDepartureEst(), false),
        formatUserTime(context, getArrivalEst(), false).takeUnless { isDepartureOnly }
    ).joinToString(" - ")

    fun init(fetchedWithSchedule: ScheduledTripSettings?): TripPlannerJourney {
        legs.forEachIndexed { index, leg -> leg.init(this, index) }
        return this.copy(
            fetchedWithSchedule = fetchedWithSchedule
        )
    }

    fun getLegByIndex(idx: Int): TripPlannerLeg? {
        return if (idx >= 0 && idx <= legs.lastIndex) legs[idx] else null
    }

    fun getLegsWithChangeovers(): List<TripPlannerLeg> {
        if (legs.size == 1) {
            return legs
        }
        val newLegs = mutableListOf<TripPlannerLeg>()
        legs.forEachIndexed { index, leg ->
            newLegs.add(leg)
            if (index >= legs.lastIndex) {
                return@forEachIndexed
            }
            val next = legs[index + 1]
            if (leg.transportation.isWalk() || next.transportation.isWalk()) {
                return@forEachIndexed
            }
            val legMode = TransportMode.CHANGE.takeUnless {
                leg.destination.name == next.origin.name
            } ?: TransportMode.WAIT
            newLegs.add(
                TripPlannerLeg(
                    isChangeover = true,
                    origin = TripPlannerOrigin(
                        id = leg.destination.id,
                        name = leg.destination.resolveName(),
                        departureTimePlanned = leg.destination.arrivalTimePlanned,
                        departureTimeEstimated = leg.destination.arrivalTimeEstimated
                    ),
                    destination = TripPlannerDestination(
                        id = next.origin.id,
                        name = next.origin.resolveName(),
                        arrivalTimePlanned = next.origin.departureTimePlanned,
                        arrivalTimeEstimated = next.origin.departureTimeEstimated
                    ),
                    transportation = TripPlannerTransportation(
                        // Display shim until UI resolves [TransportMode.labelRes]; matching uses [mode].
                        name = legMode.niceName,
                        mode = legMode
                    ),
                )
            )
        }
        return newLegs
    }

    fun getChangeoverStatus(): ChangeoverStatus? {
        val legs = getLegsWithChangeovers()
        if (legs.any { it.getChangeoverStatus() == ChangeoverStatus.Impossible && it.isCurrentOrFuture() }) {
            return ChangeoverStatus.Impossible
        }
        if (legs.any { it.getChangeoverStatus() == ChangeoverStatus.Warning && it.isCurrentOrFuture() }) {
            return ChangeoverStatus.Warning
        }
        return null
    }

    fun isDepartureInFuture(): Boolean {
        return legs[0].origin.isDepartureInFuture()
    }

    fun getId(): String {
        return legs.joinToString(";") { it.getId() ?: "walk" }
    }

    fun hasRealtimeId() = getLegsWithIds().isNotEmpty()

    fun getLegsWithIds() = legs.filter { !it.getId().isNullOrEmpty() }

    override fun getFromName() = legs.first().getFromName()

    override fun getToName() = legs.last().getToName()

    override fun getDepartureEst() = legs.first().getDepartureEst()
    override fun getDeparturePlanned() = legs.first().getDeparturePlanned()
    override fun getArrivalEst() = legs.last().getArrivalEst()
    override fun getArrivalPlanned() = legs.last().getArrivalPlanned()
    fun getHasArrived() = ZonedDateTime.now().isAfter(getArrivalEst())
    fun getCurrentEstPlannedTimes(): Pair<ZonedDateTime, ZonedDateTime> {
        val hasDeparted = getDepartureEst() < ZonedDateTime.now()

        return if (hasDeparted) {
            val currentLeg = legs.firstOrNull { it.isCurrentOrFuture() } ?: legs.last()
            currentLeg.getCurrentEstPlannedTimes()
        } else {
            Pair(getDepartureEst(), getDeparturePlanned())
        }
    }

    fun applyHasRealtime(): TripPlannerJourney {
        val newHasRealtime = getLiveLegInfo(includeChangeover = false).next.hasRealtime == true
        if (hasRealtime == false || newHasRealtime) {
            hasRealtime = newHasRealtime
        }
        return this
    }

    fun applyIsCancelled(): TripPlannerJourney {
        isCancelled = if (legs.any { it.isCancelled == TripStatus.Cancelled }) {
            TripStatus.Cancelled
        } else if (legs.any { it.isCancelled == TripStatus.Skipped }) {
            TripStatus.Skipped
        } else {
            TripStatus.None
        }
        return this
    }

    /**
     * Gets the next leg of the journey that has not yet departed
     */
    fun getLiveLegInfo(
        includeChangeover: Boolean,
        time: ZonedDateTime = ZonedDateTime.now(),
        forceLegIdx: Int? = null
    ): NextLegInfo {
        val legs = if (includeChangeover) getLegsWithChangeovers() else legs
        val nextIdx = forceLegIdx ?: legs.indexOfFirst {
            val departureEst = it.getDepartureEst()
            time.isBefore(departureEst)
        }
        val allLegInfo = getAllLegInfo(legs)
        //  We are on the last leg of the trip
        return allLegInfo.getOrElse(nextIdx) { allLegInfo.last() }
    }

    /**
     * Resulting list will be 1 longer than legs.
     */
    fun getAllLegInfo(
        legs: List<TripPlannerLeg>,
    ): List<NextLegInfo> {
        return legs.mapIndexed { index, leg ->
            NextLegInfo(
                next = leg,
                future = legs.getOrNull(index + 1),
                index = index,
                isLast = index == legs.lastIndex
            )
        }.let {
            it + it.last().copy(
                onFinalLeg = true
            )
        }
    }

    fun canSetAlarm(): Boolean {
        return hasRealtimeId() && !getHasArrived() && (
                !isDepartureOnly || isDepartureInFuture()
                )
    }
}

data class NextLegInfo(
    val next: TripPlannerLeg,
    val future: TripPlannerLeg?,
    val index: Int,
    val isFirst: Boolean = index == 0,
    val isLast: Boolean,
    val onFinalLeg: Boolean = false,
)

enum class TripStatus {
    None,
    Cancelled,
    Skipped,
}

@Serializable
data class TripPlannerLeg(
    val origin: TripPlannerOrigin,
    val destination: TripPlannerDestination,
    val transportation: TripPlannerTransportation,
    val stopSequence: List<TripPlannerStop> = listOf(),
    val infos: List<TripPlannerAlert> = listOf(),
    val properties: TripPlannerLegProperties? = null,
    // Custom fields
    val isDepartureOnly: Boolean = false,
    /** Denotes this trip as a custom changeover */
    val isChangeover: Boolean = false,
    var legIndex: Int = -1,
    var isFirst: Boolean = false,
    var isLast: Boolean = false,
    var hasRealtime: Boolean? = null,
    var isCancelled: TripStatus = TripStatus.None,
    val carriages: List<OccupancyStatus> = listOf(),
    val occupancy: StopTimeUpdate.OccupancyStatus? = null,
) : TripPlannerSegment {
    fun init(journey: TripPlannerJourney, idx: Int) {
        legIndex = idx
        isFirst = idx == 0
        isLast = idx == journey.legs.lastIndex
    }

    fun getId() = transportation.properties?.RealtimeTripId
    override fun getFromName() = origin.resolveName()
    override fun getToName() = destination.resolveName()
    override fun getDepartureEst() = parseApiDateTime(origin.departureTimeEstimated)
    override fun getDeparturePlanned() = parseApiDateTime(origin.departureTimePlanned)
    override fun getArrivalEst() = parseApiDateTime(destination.arrivalTimeEstimated)
    override fun getArrivalPlanned() = parseApiDateTime(destination.arrivalTimePlanned)
    fun getCurrentEstPlannedTimes(): Pair<ZonedDateTime, ZonedDateTime> {
        val hasDeparted = getDepartureEst() < ZonedDateTime.now()
        val est = if (hasDeparted) getArrivalEst() else getDepartureEst()
        val planned = if (hasDeparted) getArrivalPlanned() else getDeparturePlanned()
        return Pair(est, planned)
    }

    fun getStops() = stopSequence.filter { it.isIncludedStop() }
    private fun getFutureStops() = getStops().filter { it.isTimeInFuture() }
    fun getAlerts() = infos.filter { it.isNotEmpty() }
        .sortedByDescending { it.getPriorityClass()?.ordinal ?: Int.MAX_VALUE }

    fun hasDeparted() = getDepartureEst() < ZonedDateTime.now()
    fun isCurrentOrFuture() = ZonedDateTime.now() < getArrivalEst()
    fun isWheelchairAccessible(): Boolean? {
        return if (properties?.isWheelchairAccessible() == true &&
            origin.properties?.WheelchairAccess.isApiTrue() &&
            destination.properties?.WheelchairAccess.isApiTrue()
        ) {
            true
        } else if (properties?.isWheelchairAccessible() == false ||
            origin.properties?.WheelchairAccess.isApiFalse() ||
            destination.properties?.WheelchairAccess.isApiFalse()
        ) {
            false
        } else null
    }

    fun getDepartureArrivalString(context: Context) = listOfNotNull(
        formatUserTime(context, getDepartureEst(), true),
        formatUserTime(context, getArrivalEst(), true).takeUnless { isDepartureOnly }
    ).joinToString(" - ")

    fun getChangeoverStatus(): ChangeoverStatus? {
        if (!isChangeover) {
            return null
        }
        val duration = Duration.between(getDepartureEst(), getArrivalEst())
        val minutes = duration.toMinutes()
        return when {
            duration.isNegative -> ChangeoverStatus.Impossible

            (minutes == 0L && transportation.mode != TransportMode.WAIT) -> ChangeoverStatus.Warning

            else -> null
        }
    }

    fun applyHasRealtime(): TripPlannerLeg {
        val futureStops = getFutureStops()
        val stops = futureStops.ifEmpty { getStops() }
        val newHasRealtime =
            stops.any { it.hasRealtime == true } && getTransportMode(transportation) != TransportMode.WALK
        if (hasRealtime == false || newHasRealtime) {
            hasRealtime = newHasRealtime
        }
        return this
    }

    fun applyIsCancelled(cancelled: Boolean): TripPlannerLeg {
        isCancelled = if (cancelled) {
            TripStatus.Cancelled
        } else if (origin.isSkipped == TripStatus.Skipped || destination.isSkipped == TripStatus.Skipped) {
            TripStatus.Skipped
        } else {
            TripStatus.None
        }
        return this
    }

    fun append(leg: TripPlannerLeg): TripPlannerLeg {
        return this.copy(
            destination = leg.destination,
            stopSequence = stopSequence + leg.stopSequence.drop(1), // Second leg duplicates the first leg's last stop
            infos = (infos.groupBy { it.id } + leg.infos.groupBy { it.id }).values.flatten(),
        )
    }

    fun canSetAlarm(): Boolean {
        return !transportation.isWalk() && isCurrentOrFuture() && (
                !isDepartureOnly || !hasDeparted()
                )
    }
}

enum class ChangeoverStatus(
    val message: String,
    @StringRes val messageRes: Int,
) {
    Warning("<1 min", R.string.common_changeover_warning),
    Impossible("Impossible", R.string.common_changeover_impossible);

    fun getMessage(context: Context): String = context.getString(messageRes)
}

@Serializable
data class TripPlannerLegProperties(
    val PlanLowFloorVehicle: String? = null,
    val PlanWheelChairAccess: String? = null
) {
    fun isWheelchairAccessible(): Boolean? {
        return if (PlanLowFloorVehicle.isApiOne() && PlanWheelChairAccess.isApiOne()) {
            true
        } else if (PlanLowFloorVehicle.isApiZero() || PlanWheelChairAccess.isApiZero()) {
            false
        } else null
    }

}

@Serializable
data class TripPlannerFare(
    val tickets: List<TripPlannerTicket> = listOf()
)

@Serializable
data class TripPlannerTicket(
    val id: String = "",
    /** Corresponds to person field in FareType */
    val person: String? = null,
    val fromLeg: Int? = null,
    val toLeg: Int? = null,
    val properties: TripPlannerTicketProperties? = null,
)

@Serializable
data class TripPlannerTicketProperties(
    val priceTotalFare: String? = null
)

interface TripPlannerLocation {
    val id: String
    val name: String
    val disassembledName: String?
    val productClasses: List<Int>
    val parent: ParentLocation?

    // Custom fields
    val hasRealtime: Boolean?
    val isSkipped: TripStatus
    fun resolveName(): String {
        val resolved = disassembledName ?: return name
        return if (com.samleatherdale.tripwatch.common.util.formatStationName(resolved, true).isBlank()) {
            name
        } else {
            resolved
        }
    }
}

@Serializable
data class TripPlannerOrigin(
    override val id: String,
    override val name: String,
    override val disassembledName: String? = null,
    override val parent: ParentLocation? = null,
    override val productClasses: List<Int> = listOf(),
    val departureTimePlanned: String,
    val departureTimeEstimated: String,
    val properties: TripPlannerOriginProperties? = null,
    // Custom fields
    override val hasRealtime: Boolean? = null,
    override val isSkipped: TripStatus = TripStatus.None
) : TripPlannerLocation {
    fun asTripPlannerStop(): TripPlannerStop {
        return TripPlannerStop(
            id = id,
            name = name,
            disassembledName = disassembledName,
            parent = parent,
            productClasses = productClasses,
            departureTimePlanned = departureTimePlanned,
            departureTimeEstimated = departureTimeEstimated,
            properties = properties?.let {
                TripPlannerStopProperties(
                    WheelchairAccess = it.WheelchairAccess,
                )
            },
            hasRealtime = hasRealtime,
            isSkipped = isSkipped
        )
    }

    fun isDepartureInFuture(): Boolean {
        return ZonedDateTime.now() < parseApiDateTime(this.departureTimeEstimated)
    }


    fun applyStopTimeUpdate(departureDelay: Int?) = this.copy(
        departureTimeEstimated = if (departureDelay != null && departureDelay != 0) applyDateTimeUpdate(
            departureTimePlanned,
            departureDelay
        ) else departureTimePlanned,
    )

    fun applyScheduleRelationship(scheduleRelationship: StopTimeUpdate.ScheduleRelationship?) =
        this.copy(
            hasRealtime = scheduleRelationship != StopTimeUpdate.ScheduleRelationship.NO_DATA,
            isSkipped = if (scheduleRelationship == StopTimeUpdate.ScheduleRelationship.SKIPPED) TripStatus.Skipped else TripStatus.None
        )
}

@Serializable
data class TripPlannerDestination(
    override val id: String,
    override val name: String,
    override val disassembledName: String? = null,
    override val parent: ParentLocation? = null,
    override val productClasses: List<Int> = listOf(),
    val arrivalTimePlanned: String,
    val arrivalTimeEstimated: String,
    val properties: TripPlannerStopProperties? = null,
    // Custom fields
    override val hasRealtime: Boolean? = null,
    override val isSkipped: TripStatus = TripStatus.None,
) : TripPlannerLocation {
    fun asTripPlannerStop(): TripPlannerStop {
        return TripPlannerStop(
            id = id,
            name = name,
            disassembledName = disassembledName,
            parent = parent,
            productClasses = productClasses,
            arrivalTimePlanned = arrivalTimePlanned,
            arrivalTimeEstimated = arrivalTimeEstimated,
            properties = properties,
            hasRealtime = hasRealtime,
            isSkipped = isSkipped
        )
    }

    fun applyStopTimeUpdate(arrivalDelay: Int?) = this.copy(
        arrivalTimeEstimated = if (arrivalDelay != null && arrivalDelay != 0) applyDateTimeUpdate(
            arrivalTimePlanned,
            arrivalDelay
        ) else arrivalTimePlanned,
    )

    fun applyScheduleRelationship(scheduleRelationship: StopTimeUpdate.ScheduleRelationship?) =
        this.copy(
            hasRealtime = scheduleRelationship != StopTimeUpdate.ScheduleRelationship.NO_DATA,
            isSkipped = if (scheduleRelationship == StopTimeUpdate.ScheduleRelationship.SKIPPED) TripStatus.Skipped else TripStatus.None
        )
}

@Serializable
data class TripPlannerStop(
    override val id: String,
    override val name: String,
    override val disassembledName: String? = null,
    override val parent: ParentLocation? = null,
    override val productClasses: List<Int> = listOf(),
    // Can have departure, arrival, both, or neither if the train does not stop
    val departureTimePlanned: String? = null,
    val departureTimeEstimated: String? = null,
    val arrivalTimePlanned: String? = null,
    val arrivalTimeEstimated: String? = null,
    val properties: TripPlannerStopProperties? = null,
    // Custom fields
    override val hasRealtime: Boolean? = null,
    override val isSkipped: TripStatus = TripStatus.None,
) : TripPlannerLocation {
    fun isIncludedStop(): Boolean =
        departureTimePlanned != null
                || departureTimeEstimated != null
                || arrivalTimePlanned != null
                || arrivalTimeEstimated != null

    fun getTimeEst(): ZonedDateTime? =
        if (departureTimeEstimated != null) parseApiDateTime(departureTimeEstimated)
        else if (arrivalTimeEstimated != null) parseApiDateTime(arrivalTimeEstimated)
        else null

    fun getTimePlanned(): ZonedDateTime? =
        if (departureTimePlanned != null) parseApiDateTime(departureTimePlanned)
        else if (arrivalTimePlanned != null) parseApiDateTime(arrivalTimePlanned)
        else null

    fun isTimeInFuture(): Boolean {
        val time = getTimeEst() ?: getTimePlanned()
        return if (time != null) ZonedDateTime.now() < time else false
    }

    fun applyStopTimeUpdate(departureDelay: Int?, arrivalDelay: Int?): TripPlannerStop {
        val newHasRealtime = departureDelay != null && arrivalDelay != null
        return this.copy(
            hasRealtime = if (hasRealtime == false || newHasRealtime) newHasRealtime else hasRealtime,
            departureTimeEstimated = if (departureTimePlanned != null && departureDelay != null && departureDelay != 0) applyDateTimeUpdate(
                departureTimePlanned,
                departureDelay
            ) else departureTimePlanned,
            arrivalTimeEstimated = if (arrivalTimePlanned != null && arrivalDelay != null && arrivalDelay != 0) applyDateTimeUpdate(
                arrivalTimePlanned,
                arrivalDelay
            ) else arrivalTimePlanned,
        )
    }

    fun applyScheduleRelationship(scheduleRelationship: StopTimeUpdate.ScheduleRelationship?) =
        this.copy(
            hasRealtime = scheduleRelationship != StopTimeUpdate.ScheduleRelationship.NO_DATA,
            isSkipped = if (scheduleRelationship == StopTimeUpdate.ScheduleRelationship.SKIPPED) TripStatus.Skipped else TripStatus.None
        )
}

fun applyDateTimeUpdate(dateTime: String, update: Int) = serializeApiDateTime(
    parseApiDateTime(
        dateTime
    ).plusSeconds(update.toLong())
)

@Serializable
data class TripPlannerTransportation(
    /** Verbose name of the line, eg Sydney Trains Network T1 North Shore & Western Line */
    val name: String? = null,
    /** Name of the line, eg T8, F2 */
    val disassembledName: String? = null,
    /** Shorter than the verbose name, eg T1 North Shore & Western Line */
    val number: String? = null,
    val description: String? = null,
    val product: RouteProduct? = null,
    val operator: TripTransportationOperator? = null,
    val properties: TripPlannerTransportationProperties? = null,
    // Custom fields
    /** Allows us to set custom modes */
    val mode: TransportMode? = null
) {
    constructor(transport: TripTransportation, realtimeTripId: String?) : this(
        name = transport.name,
        disassembledName = transport.disassembledName,
        number = transport.number,
        description = transport.description,
        product = transport.product,
        operator = transport.operator,
        properties = realtimeTripId?.let {
            TripPlannerTransportationProperties(
                RealtimeTripId = realtimeTripId
            )
        }
    )

    fun getLongName(): List<String> {
        val result = mutableListOf<String>()
        if (!number.isNullOrEmpty()) {
            result.add(number.replace(getLineName(), ""))
            if (!description.isNullOrEmpty()) {
                result.add(description)
            }
            return result
        }
        return if (name.isNullOrEmpty()) listOf() else listOf(name)
    }

    /** Raw API / fixture line token, before display normalization. */
    fun getRawLineName(): String = disassembledName ?: product?.name ?: name ?: ""

    fun isFootpath(): Boolean = getRawLineName().equals(API_FOOTPATH, ignoreCase = true)

    fun getLineName(): String {
        // Display shim: Wear still renders getLineName() until it switches to labelRes.
        return getRawLineName().replace(
            API_FOOTPATH,
            TransportMode.WALK.niceName,
            ignoreCase = true
        )
    }

    fun getTransportText(
        letterOnly: Boolean
    ): String {
        return getTransportMode()?.letter.takeIf { letterOnly } ?: getLineName()
    }

    fun getHeadsign() = description

    fun getOperatorName() = (operator?.name ?: number ?: getLineName()).firstToUpper()

    fun isWalk(): Boolean {
        mode?.let { return it == TransportMode.WALK }
        val raw = getRawLineName()
        return raw.equals(API_FOOTPATH, ignoreCase = true) ||
            raw.equals(WALK_LINE_NAME, ignoreCase = true)
    }

    fun getTransportMode() = getTransportMode(this)

    fun parseTripId() = properties?.RealtimeTripId?.let { parseTripId(it) }
}

@Serializable
data class TripPlannerTransportationProperties(
    val RealtimeTripId: String? = null,
)


interface TripPlannerStopCommonProperties {
    val WheelchairAccess: String?
}

@Serializable
data class TripPlannerStopProperties(
    override val WheelchairAccess: String? = null,
) : TripPlannerStopCommonProperties

@Serializable
data class TripPlannerOriginProperties(
    override val WheelchairAccess: String? = null,
    val NumberOfCars: String? = null,
    val TravelInCarsFrom: String? = null,
    val TravelInCarsTo: String? = null,
    val TravelInCarsMessage: String? = null,
) : TripPlannerStopCommonProperties {
    fun getTravelInCarsBody(): String? {
        if (TravelInCarsMessage.isNullOrEmpty() || TravelInCarsMessage == API_TRAVEL_IN_CARS_ANY) {
            return null
        }
        return "$TravelInCarsMessage ${
            if (!TravelInCarsFrom.isNullOrEmpty() && !TravelInCarsTo.isNullOrEmpty()) "($TravelInCarsFrom - $TravelInCarsTo)" else ""
        }".trim().firstToUpper()
    }
}

@Serializable
data class TripPlannerAlert(
    val priority: String,
    val id: String,
    private val infoLinks: List<TripRequestResponseJourneyLegStopInfoLink> = listOf(),
    // Custom fields
    private val filteredInfos: List<TripPlannerAlertLink> = infoLinks.mapNotNull {
        if (!it.subtitle.isNullOrEmpty() && !it.content.isNullOrEmpty()) {
            TripPlannerAlertLink(
                subtitle = it.subtitle,
                content = it.content
            )
        } else null
    }
) {
    fun getInfo() = filteredInfos.first()
    fun isNotEmpty() = filteredInfos.isNotEmpty()
    fun getPriorityClass() = AlertPriority.entries.firstOrNull { it.value == priority }
}

enum class AlertPriority(val value: String) {
    VeryLow("veryLow"),
    Low("low"),
    Normal("normal"),
    High("high"),
    VeryHigh("veryHigh");
}

@Serializable
data class TripPlannerAlertLink(
    val subtitle: String = "",
    val content: String = "",
)

fun List<TripPlannerJourney>.getFirst(futureOnly: Boolean) =
    if (futureOnly) this.firstOrNull { it.isDepartureInFuture() } else this.firstOrNull()

fun List<TripPlannerJourney>.findTrackedTrip(savedTrip: SavedTripPlannerJourney) = this.find {
    it.getId() == savedTrip.journey.getId()
}

/** TfNSW JSON string booleans and flags. Wire values must stay untranslated. */
private const val API_FLAG_TRUE = "true"
private const val API_FLAG_FALSE = "false"
private const val API_FLAG_ONE = "1"
private const val API_FLAG_ZERO = "0"
private const val API_TRAVEL_IN_CARS_ANY = "any"

private fun String?.isApiTrue(): Boolean = this == API_FLAG_TRUE
private fun String?.isApiFalse(): Boolean = this == API_FLAG_FALSE
private fun String?.isApiOne(): Boolean = this == API_FLAG_ONE
private fun String?.isApiZero(): Boolean = this == API_FLAG_ZERO

fun List<TripPlannerJourney>.concat(trips: List<TripPlannerJourney>) =
    (this + trips).groupBy { it.getId() }.values.map { it.first() }

fun List<TripPlannerJourney>.sorted(isArrival: Boolean) = this
    .sortedBy { it.getDepartureEst() }
    .let { if (isArrival) it.reversed() else it }

fun List<TripPlannerJourney>.initJourneys(
    fetchedWithSchedule: ScheduledTripSettings?
) = this.map { it.init(fetchedWithSchedule) }