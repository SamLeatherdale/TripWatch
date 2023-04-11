package com.samleatherdale.tripwatch.wear.ui.activity.main

import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samleatherdale.tripwatch.common.icons.Change
import com.samleatherdale.tripwatch.common.icons.LineEnd
import com.samleatherdale.tripwatch.common.icons.LineStart
import com.samleatherdale.tripwatch.common.model.*
import com.samleatherdale.tripwatch.common.network.TFNSWApiRepository
import com.samleatherdale.tripwatch.common.util.ZonedDateTimeSerializer
import com.samleatherdale.tripwatch.common.util.parseApiDateTime
import com.samleatherdale.tripwatch.wear.App
import com.samleatherdale.tripwatch.wear.ui.activity.AmbientCallbackState
import com.samleatherdale.tripwatch.wear.ui.activity.AmbientState
import com.samleatherdale.tripwatch.wear.ui.complication.helper.ComplicationTapBroadcastReceiver
import com.samleatherdale.tripwatch.wear.util.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import retrofit2.HttpException
import java.io.IOException
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZonedDateTime

const val REFRESH_INTERVAL_MS = 30000L

sealed interface TripUiState {
    @Serializable
    data class Success(
        val journeys: List<TripPlannerJourney>,
        @Serializable(with = ZonedDateTimeSerializer::class)
        val fetchTime: ZonedDateTime = ZonedDateTime.now(),
    ) : TripUiState {
        fun isFresh(buffer: Long = 0) =
            Duration.between(fetchTime, ZonedDateTime.now()) < Duration.ofMillis(
                REFRESH_INTERVAL_MS + buffer
            )
    }

    object Initial : TripUiState
}

sealed interface JourneySource {
    object NoneSelected : JourneySource
    object Selected : JourneySource
    object NotFound : JourneySource
}

data class JourneyWithSource(
    val source: JourneySource,
    val journey: TripPlannerJourney?
)

interface TripViewModelInterface {
    var route: String
    var tripListState: TripUiState
    var tripTrackState: TripPlannerJourney?
    var isLoading: Boolean
    var error: Exception?
    var lastRefresh: LocalDateTime?
    var prefsLastEdited: String
    var originId: String
    var originName: String
    var destinationId: String
    var destinationName: String
    var scheduledTrip: ScheduledTripSettings?
    var savedTrip: SavedTripPlannerJourney?
    var isNavigation: Boolean
    val testOverrideNavTime: ZonedDateTime?
    fun getMoreTrips(isPrev: Boolean)
    fun getTrips(getMore: Int? = null)
    fun setOrigin(stop: GenericStopFinderLocation)
    fun setDestination(stop: GenericStopFinderLocation)
    fun reverseTrip()
    fun toggleIsNavigation(override: Boolean? = null, trip: TripPlannerJourney? = null)
    fun selectTrip(trip: TripPlannerJourney?)
    fun hasError() = error != null
    fun isAmbient(): Boolean
    fun getAmbientState(): AmbientState

    fun isFresh(buffer: Long = 0) =
        tripListState is TripUiState.Success && (tripListState as TripUiState.Success).isFresh(
            buffer
        )

    fun getElapsedSinceRefresh() = if (lastRefresh != null) {
        try {
            Duration.between(lastRefresh, LocalDateTime.now()).toMillis().coerceAtMost(
                REFRESH_INTERVAL_MS
            )
        } catch (_: ArithmeticException) {
            REFRESH_INTERVAL_MS
        }
    } else 0

    fun getTripById(id: String): TripPlannerJourney? {
        val getTripFromList = getTripFromListById(id)
        if (getTripFromList != null) {
            return getTripFromList
        }
        if (tripTrackState?.getId() == id) {
            return tripTrackState
        }
        val savedTripJourney = savedTrip?.journey
        if (savedTripJourney?.getId() == id) {
            return savedTripJourney
        }
        return null
    }

    fun getTripList(): List<TripPlannerJourney> {
        val state = tripListState
        return if (state is TripUiState.Success) state.journeys else listOf()
    }

    fun getTripFromListById(id: String): TripPlannerJourney? {
        val tripList = tripListState
        if (tripList is TripUiState.Success) {
            val trip = tripList.journeys.firstOrNull { it.getId() == id }
            if (trip != null) {
                return trip
            }
        }
        return null
    }

    fun getSelectedTrip(): TripPlannerJourney? {
        return savedTrip?.journey
    }

    fun hasSelectedTrip(): Boolean = savedTrip?.journey != null

    fun getCurrentTrip(): JourneyWithSource {
        val tripListState = tripListState
        val journeys =
            if (tripListState is TripUiState.Success) tripListState.journeys else listOf()
        var journey: TripPlannerJourney? = journeys.getFirst(scheduledTrip?.isActive != true)
        var source: JourneySource = JourneySource.NoneSelected
        val savedTrip = savedTrip
        if (savedTrip != null) {
            val selectedTrip = journeys.findTrackedTrip(savedTrip)
            if (selectedTrip != null) {
                source = JourneySource.Selected
                journey = selectedTrip
            } else if (tripTrackState != null) {
                source = JourneySource.Selected
                journey = tripTrackState
            } else {
                journey = savedTrip.journey
                source = JourneySource.NotFound
            }
        }
        return JourneyWithSource(
            source = source,
            journey = journey
        )
    }

    fun getJourneyDetails(journey: TripPlannerJourney): JourneyDetails {
        return getJourneyDetails(journey, isNavigation)
    }
}

fun getJourneyDetails(
    journey: TripPlannerJourney,
    isNavigation: Boolean,
    includeChangeover: Boolean = true
): JourneyDetails {
    // Default to trip overview mode
    val currentLeg = journey.legs.first()
    val lastLeg = journey.legs.last()
    var onFinalLeg = false

    val fromInfo = LegInfo(
        name = journey.getFromName(),
        transport = currentLeg.transportation,
        icon = LineStart
    )
    val toInfo = LegInfo(
        name = journey.getToName(),
        transport = if (journey.legs.size > 1) lastLeg.transportation else null,
        icon = LineEnd
    )
    var timeEst = journey.getDepartureEst()
    var timePlan = journey.getDeparturePlanned()

    var tripDurationStart = journey.getDepartureEst()
    var verb = "Depart"

    // If navigation is on, use turn by turn navigation mode
    if (isNavigation) {
        val currentLegInfo =
            journey.getLiveLegInfo(
                includeChangeover = includeChangeover,
                time = ZonedDateTime.now()
            )
        val nextLeg = currentLegInfo.next
        val futureLeg = currentLegInfo.future

        val now = ZonedDateTime.now()
        if (now.isAfter(tripDurationStart)) {
            tripDurationStart = ZonedDateTime.now()
        }
        fromInfo.name = nextLeg.origin.resolveName()
        fromInfo.transport = nextLeg.transportation
        toInfo.name = nextLeg.destination.resolveName()
        toInfo.transport = futureLeg?.transportation
        timeEst = parseApiDateTime(nextLeg.origin.departureTimeEstimated)
        timePlan = parseApiDateTime(nextLeg.origin.departureTimePlanned)

        if (nextLeg.transportation.getTransportMode()?.isChangeover() == true) {
            verb = "Change"
        }

        if (!currentLegInfo.isFirst) {
            fromInfo.icon = Change
        }
        if (!currentLegInfo.isLast) {
            toInfo.icon = Change
        }
        if (currentLegInfo.onFinalLeg) {
            onFinalLeg = true
            timeEst = parseApiDateTime(nextLeg.destination.arrivalTimeEstimated)
            timePlan = parseApiDateTime(nextLeg.destination.arrivalTimePlanned)
            verb = if (timeEst.isAfter(ZonedDateTime.now())) "Arrive" else "Arrived"
        }
    }

    return JourneyDetails(
        fromInfo = fromInfo,
        toInfo = toInfo,
        timeEst = timeEst,
        timePlan = timePlan,
        tripDurationStart = tripDurationStart,
        onFinalLeg = onFinalLeg,
        verb = verb
    )
}

class TripViewModel(
    private val repo: TFNSWApiRepository,
    private val preferences: Preferences,
    private val ambientCallbackState: AmbientCallbackState,
    override var prefsLastEdited: String = "",
) :
    ViewModel(), TripViewModelInterface {
    companion object {
        const val TAG = "TripViewModel"
    }

    private val tripListCount = 10
    private var getPreviousCount = 0
    private var getNextCount = 0

    /** The mutable State that stores the status of the most recent request */
    override var route: String by mutableStateOf(MainActivityRoute.Main.route)
    override var tripListState: TripUiState by mutableStateOf(TripUiState.Initial)
    override var tripTrackState: TripPlannerJourney? by mutableStateOf(null)
    override var isLoading: Boolean by mutableStateOf(true)
    override var error: Exception? by mutableStateOf(null)
    override var lastRefresh: LocalDateTime? by mutableStateOf(null)

    override var originName: String by mutableStateOf(preferences.getOriginName())
    override var originId: String by mutableStateOf(preferences.getOriginId())
    override var destinationName: String by mutableStateOf(preferences.getDestinationName())
    override var destinationId: String by mutableStateOf(preferences.getDestinationId())

    override var scheduledTrip: ScheduledTripSettings? by mutableStateOf(preferences.getScheduledTrip())
    override var savedTrip: SavedTripPlannerJourney? by mutableStateOf(preferences.getSelectedTrip())
    override var isNavigation: Boolean by mutableStateOf(preferences.getIsNavigation())

    override val testOverrideNavTime: ZonedDateTime? = null
    private val handler = Handler(Looper.getMainLooper())
    private val runnable = Runnable {
        getTrips()
    }
    private var isTimerActive = false
    private var tripsJob: Job? = null

    override fun getMoreTrips(isPrev: Boolean) {
        if (isPrev) {
            getPreviousCount--
            getTrips(getPreviousCount * 20)
        } else {
            getNextCount++
            getTrips(getNextCount * 20)
        }
    }

    override fun getTrips(getMore: Int?) {
        if (!isTimerActive) {
            return
        }
        unscheduleTimer()
        isLoading = true
        tripsJob?.cancel()
        tripsJob = viewModelScope.launch {
            var didUpdate = false
            try {
                val localSavedTrip = savedTrip
                val journeys = repo.getTrips(
                    tripCount = tripListCount,
                    fromStop = preferences.getOriginId(),
                    toStop = preferences.getDestinationId(),
                    excludedModes = preferences.getExcludedModes(),
                    savedTrip = if (isNavigation) localSavedTrip else null,
                    scheduledTrip = preferences.getScheduledTrip(),
                    getMore = getMore
                ).sortedBy { it.getDepartureEst() }
                var successTrips = TripUiState.Success(
                    journeys = if (getMore != null) (journeys.concat(getTripList())) else journeys
                )
                // Save trip planner trips now in case something goes wrong with realtime
                tripListState = successTrips
                didUpdate = true

                // Now start realtime augmentation
                var tripsToFetch = successTrips.journeys
                if (localSavedTrip != null
                    && tripsToFetch.findTrackedTrip(localSavedTrip) == null
                ) {
                    tripsToFetch = mutableListOf(localSavedTrip.journey)
                    tripsToFetch.addAll(successTrips.journeys)
                }

                val realtimeJourneys = repo.getRealtimeForTrips(
                    journeys = tripsToFetch
                )
                successTrips = successTrips.copy(
                    journeys = realtimeJourneys
                )
                tripListState = successTrips
                tripTrackState = localSavedTrip?.let {
                    realtimeJourneys.findTrackedTrip(it)
                }

                // Save results to datastore
                val currentTrip = getCurrentTrip()
                App.getInstance().dataStore.setSelectedTrip(currentTrip.journey.takeIf {
                    currentTrip.source == JourneySource.Selected
                })
                error = null
            } catch (e: Exception) {
                // Save progress we've made

                if (e is IOException || e is HttpException) {
                    Log.e(TAG, e.toString())
                    error = e
                } else {
                    if (e is CancellationException) {
                        Log.v(TAG, "getTrips cancelled")
                    }
                    throw e
                }
            } finally {
                if (getMore == null) {
                    getPreviousCount = 0
                    getNextCount = 0
                }
                if (didUpdate && tripListState is TripUiState.Success) {
                    App.getInstance().dataStore.setCachedTrips((tripListState as TripUiState.Success))
                    ComplicationTapBroadcastReceiver.updateAll()
                }
            }
            isLoading = false
            lastRefresh = LocalDateTime.now()
            scheduleTimer()
        }
    }

    override fun setOrigin(stop: GenericStopFinderLocation) {
        tripsJob?.cancel()
        preferences.setOrigin(stop)
        refreshPreferences()
        getTrips()
    }

    override fun setDestination(stop: GenericStopFinderLocation) {
        tripsJob?.cancel()
        preferences.setDestination(stop)
        refreshPreferences()
        getTrips()
    }

    override fun reverseTrip() {
        tripsJob?.cancel()
        preferences.reverseTrip()
        refreshPreferences()
        getTrips()
    }

    override fun toggleIsNavigation(override: Boolean?, trip: TripPlannerJourney?) {
        val tripList = tripListState
        val newIsNavigation = override ?: !isNavigation
        if (newIsNavigation) {
            val selectedTrip =
                trip
                    ?: getSelectedTrip()
                    ?: if (tripList is TripUiState.Success && tripList.journeys.isNotEmpty()) {
                        // Select the first available trip
                        tripList.journeys.first()
                    } else {
                        // If there are no trips, don't start navigation
                        return
                    }
            selectTrip(selectedTrip)
            tripTrackState = selectedTrip
        } else {
            tripListState = TripUiState.Initial
        }
        isNavigation = newIsNavigation
        preferences.setIsNavigation(newIsNavigation)
        getTrips()
    }

    fun refreshPreferences(): Boolean {
        val savedLastEdited = prefsLastEdited
        prefsLastEdited = preferences.getLastEdited()
        val invalidated = savedLastEdited != prefsLastEdited
        if (invalidated) {
            tripListState = TripUiState.Initial
            tripTrackState = null
        }

        originName = preferences.getOriginName()
        originId = preferences.getOriginId()
        destinationName = preferences.getDestinationName()
        destinationId = preferences.getDestinationId()
        scheduledTrip = preferences.getScheduledTrip()
        savedTrip = preferences.getSelectedTrip()
        isNavigation = preferences.getIsNavigation()

        return invalidated
    }

    fun enableTimerAndFetch(force: Boolean) {
        isTimerActive = true
        if (force || !isFresh()) {
            getTrips()
        } else {
            scheduleTimer()
        }
    }

    fun disableTimer() {
        isTimerActive = false
        unscheduleTimer()
    }

    private fun scheduleTimer() {
        unscheduleTimer()
        val scheduleNext = REFRESH_INTERVAL_MS - getElapsedSinceRefresh()
        handler.postDelayed(runnable, scheduleNext)
        Log.v(TAG, "Next refresh in $scheduleNext")
    }

    private fun unscheduleTimer() {
        handler.removeCallbacks(runnable)
    }

    override fun selectTrip(trip: TripPlannerJourney?) {
        tripTrackState = null
        if (trip == null) {
            savedTrip = null
            toggleIsNavigation(false)
        } else {
            val departTime =
                parseApiDateTime(trip.legs[0].origin.departureTimePlanned).toLocalDateTime()
            val selectTime = LocalDateTime.now()
            val useTime = if (selectTime.isBefore(departTime)) selectTime else departTime
            savedTrip = SavedTripPlannerJourney(
                journey = trip,
                originId = preferences.getOriginId(),
                destinationId = preferences.getDestinationId(),
                excludedModes = preferences.getExcludedModes(),
                scheduleSettings = preferences.getScheduledTripIfActive()
                    ?: ScheduledTripSettings(
                        date = useTime.toLocalDate(),
                        time = useTime.toLocalTime().minusMinutes(2)
                    )
            )
        }
        preferences.selectTrip(savedTrip)
    }

    override fun isAmbient() = ambientCallbackState.ambientState is AmbientState.Ambient
    override fun getAmbientState() = ambientCallbackState.ambientState
}

data class JourneyDetails(
    val fromInfo: LegInfo,
    val toInfo: LegInfo,
    val timeEst: ZonedDateTime,
    val timePlan: ZonedDateTime,
    val tripDurationStart: ZonedDateTime,
    val onFinalLeg: Boolean,
    val verb: String
)

class MockTripViewModel(
    override var tripListState: TripUiState,
    override var tripTrackState: TripPlannerJourney? = null,
    override var isLoading: Boolean = tripListState is TripUiState.Initial,
    override var error: Exception? = null,
    override var lastRefresh: LocalDateTime? = LocalDateTime.now(),
    override var prefsLastEdited: String = "",
    override var originId: String = DEFAULT_ORIGIN_ID,
    override var originName: String = DEFAULT_ORIGIN_NAME,
    override var destinationId: String = DEFAULT_DESTINATION_ID,
    override var destinationName: String = DEFAULT_DESTINATION_NAME,
    override var scheduledTrip: ScheduledTripSettings? = null,
    override var savedTrip: SavedTripPlannerJourney? = null,
    override var isNavigation: Boolean = false,
    override val testOverrideNavTime: ZonedDateTime? = null,
    override var route: String = MainActivityRoute.Main.route,
    val mockIsAmbient: Boolean = false
) : TripViewModelInterface {
    override fun getMoreTrips(isPrev: Boolean) {
        TODO("Not yet implemented")
    }

    override fun getTrips(getMore: Int?) {
        TODO("Not yet implemented")
    }

    override fun setOrigin(stop: GenericStopFinderLocation) {
        TODO("Not yet implemented")
    }

    override fun setDestination(stop: GenericStopFinderLocation) {
        TODO("Not yet implemented")
    }

    override fun reverseTrip() {
        TODO("Not yet implemented")
    }

    override fun toggleIsNavigation(override: Boolean?, trip: TripPlannerJourney?) {
        TODO("Not yet implemented")
    }

    override fun selectTrip(trip: TripPlannerJourney?) {
        TODO("Not yet implemented")
    }

    override fun isAmbient() = mockIsAmbient
    override fun getAmbientState() =
        if (mockIsAmbient) AmbientState.Ambient(
            isLowBitAmbient = true,
            doBurnInProtection = true
        ) else AmbientState.Interactive
}
