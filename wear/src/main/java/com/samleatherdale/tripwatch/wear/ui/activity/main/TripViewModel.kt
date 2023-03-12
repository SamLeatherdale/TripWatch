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
import com.samleatherdale.tripwatch.common.model.SavedTripPlannerJourney
import com.samleatherdale.tripwatch.common.model.ScheduledTripSettings
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.common.network.TFNSWApiRepository
import com.samleatherdale.tripwatch.common.util.parseApiDateTime
import com.samleatherdale.tripwatch.wear.ui.activity.AmbientCallbackState
import com.samleatherdale.tripwatch.wear.ui.activity.AmbientState
import com.samleatherdale.tripwatch.wear.util.DEFAULT_DESTINATION_NAME
import com.samleatherdale.tripwatch.wear.util.DEFAULT_ORIGIN_NAME
import com.samleatherdale.tripwatch.wear.util.Preferences
import com.samleatherdale.tripwatch.wear.util.setIsNavigation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.time.LocalDateTime
import java.time.ZonedDateTime

const val REFRESH_INTERVAL_MS = 30000L

sealed interface TripUiState {
    data class Success(
        val journeys: List<TripPlannerJourney>,
        val time: ZonedDateTime = ZonedDateTime.now()
    ) : TripUiState {
        fun isFresh() = time.isAfter(ZonedDateTime.now().minusSeconds(REFRESH_INTERVAL_MS / 1000))
    }

    object Initial : TripUiState
}

sealed interface JourneySource {
    object TripPlanner : JourneySource
    object TripPlannerSelected : JourneySource
    object Realtime : JourneySource
    object Saved : JourneySource
}

data class JourneyWithSource(
    val source: JourneySource,
    val journey: TripPlannerJourney?
)

interface TripViewModelInterface {
    var tripListState: TripUiState
    var tripTrackState: TripPlannerJourney?
    var isLoading: Boolean
    var error: Exception?
    var lastRefresh: LocalDateTime?
    var originName: String
    var destinationName: String
    var scheduledTrip: ScheduledTripSettings?
    var savedTrip: SavedTripPlannerJourney?
    var isNavigation: Boolean
    val testOverrideNavTime: ZonedDateTime?
    fun getTrips()
    fun reverseTrip()
    fun toggleIsNavigation()
    fun selectTrip(trip: TripPlannerJourney?)
    fun hasError() = error != null
    fun isAmbient(): Boolean
    fun getAmbientState(): AmbientState

    fun getTripById(id: String): TripPlannerJourney? {
        if (tripTrackState?.getId() == id) {
            return tripTrackState
        }
        val getTripFromList = getTripFromListById(id)
        if (getTripFromList != null) {
            return getTripFromList
        }
        val savedTripJourney = savedTrip?.journey
        if (savedTripJourney?.getId() == id) {
            return savedTripJourney
        }
        return null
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

    fun getCurrentTrip(): JourneyWithSource {
        val tripListState = tripListState
        val journeys =
            if (tripListState is TripUiState.Success) tripListState.journeys else listOf()
        var journey: TripPlannerJourney? = journeys.firstOrNull()
        var source: JourneySource = JourneySource.TripPlanner
        val savedTrip = savedTrip
        if (savedTrip != null) {
            if (tripTrackState != null) {
                journey = tripTrackState
                source = JourneySource.Realtime
            } else {
                val selectedTrip = findTrackedTrip(savedTrip, journeys)
                if (selectedTrip != null) {
                    journey = selectedTrip
                    source = JourneySource.TripPlannerSelected
                } else {
                    journey = savedTrip.journey
                    source = JourneySource.Saved
                }
            }

        }
        return JourneyWithSource(
            source = source,
            journey = journey
        )
    }

    fun getJourneyDetails(journey: TripPlannerJourney): JourneyDetails {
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

        // If navigation is on, use turn by turn navigation mode
        if (isNavigation) {
            val currentLegInfo =
                journey.getLiveLegInfo(
                    includeChangeover = true,
                    time = testOverrideNavTime ?: ZonedDateTime.now()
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
            }
        }
        return JourneyDetails(
            fromInfo = fromInfo,
            toInfo = toInfo,
            timeEst = timeEst,
            timePlan = timePlan,
            tripDurationStart = tripDurationStart,
            onFinalLeg = onFinalLeg
        )
    }
}

class TripViewModel(
    private val repo: TFNSWApiRepository,
    private val preferences: Preferences,
    private val ambientCallbackState: AmbientCallbackState
) :
    ViewModel(), TripViewModelInterface {
    companion object {
        const val TAG = "TripViewModel"
    }

    private val tripListCount = 10

    /** The mutable State that stores the status of the most recent request */
    override var tripListState: TripUiState by mutableStateOf(TripUiState.Initial)
    override var tripTrackState: TripPlannerJourney? by mutableStateOf(null)
    override var isLoading: Boolean by mutableStateOf(true)
    override var error: Exception? by mutableStateOf(null)
    override var lastRefresh: LocalDateTime? by mutableStateOf(null)

    override var originName: String by mutableStateOf(preferences.getOriginName())
    private var originId: String by mutableStateOf(preferences.getOriginId())
    override var destinationName: String by mutableStateOf(preferences.getDestinationName())
    private var destinationId: String by mutableStateOf(preferences.getDestinationId())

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
    var route: String = MainActivityRoute.Main.route

    override fun getTrips() {
        if (!isTimerActive) {
            return
        }
        unscheduleTimer()
        isLoading = true
        tripsJob?.cancel()
        tripsJob = viewModelScope.launch {
            try {
                val localSavedTrip = savedTrip
                tripListState = TripUiState.Success(
                    repo.getTrips(
                        tripCount = tripListCount,
                        fromStop = preferences.getOriginId(),
                        toStop = preferences.getDestinationId(),
                        excludedModes = preferences.getExcludedModes(),
                        savedTrip = if (isNavigation) localSavedTrip else null,
                        scheduledTrip = preferences.getScheduledTrip()
                    )
                )
                // Only fetch realtime data if Trip Planner API fails us
                if (localSavedTrip != null) {
                    tripTrackState = repo.getRealtimeTrip(
                        journey = localSavedTrip.journey,
                        isAllLegs = route.contains(localSavedTrip.journey.getId())
                    )
                }
                error = null
            } catch (e: IOException) {
                Log.e(TAG, e.toString())
                error = e
            } catch (e: HttpException) {
                Log.e(TAG, e.toString())
                error = e
            } catch (e: CancellationException) {
                Log.v(TAG, "getTrips cancelled")
                throw e
            }
            isLoading = false
            lastRefresh = LocalDateTime.now()
            scheduleTimer()
        }
    }

    override fun reverseTrip() {
        tripsJob?.cancel()
        preferences.reverseTrip()
        refreshPreferences()
        getTrips()
    }

    override fun toggleIsNavigation() {
        val tripList = tripListState
        val newIsNavigation = !isNavigation
        if (newIsNavigation) {
            var selectedTrip = getSelectedTrip()
            if (savedTrip == null) {
                // Select the first available trip
                if (tripList is TripUiState.Success && tripList.journeys.isNotEmpty()) {
                    selectedTrip = tripList.journeys.first()
                    selectTrip(selectedTrip)
                } else {
                    // If there are no trips, don't start navigation
                    return
                }
            }
            tripTrackState = selectedTrip
        } else {
            // Skip resetting if fresh
            if (!isFresh()) {
                tripListState = TripUiState.Initial
            }
        }
        isNavigation = newIsNavigation
        preferences.getEditor().setIsNavigation(newIsNavigation).apply()
        getTrips()
    }

    fun refreshPreferences() {
        val oldOriginId = originId
        val oldDestinationId = destinationId

        originName = preferences.getOriginName()
        originId = preferences.getOriginId()
        destinationName = preferences.getDestinationName()
        destinationId = preferences.getDestinationId()

        if (oldOriginId != originId || oldDestinationId != destinationId) {
            tripListState = TripUiState.Initial
        }

        scheduledTrip = preferences.getScheduledTrip()
        savedTrip = preferences.getSelectedTrip()
        isNavigation = preferences.getIsNavigation()

        if (savedTrip == null) {
            // Don't show stale trip tracker data
            tripTrackState = null
        }
    }

    fun enableTimerAndFetch(force: Boolean = true) {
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

    fun isFresh() =
        tripListState is TripUiState.Success && (tripListState as TripUiState.Success).isFresh()

    private fun scheduleTimer() {
        unscheduleTimer()
        handler.postDelayed(runnable, REFRESH_INTERVAL_MS)
    }

    private fun unscheduleTimer() {
        handler.removeCallbacks(runnable)
    }

    override fun selectTrip(trip: TripPlannerJourney?) {
        tripTrackState = null
        if (trip == null) {
            savedTrip = null
            isNavigation = false
            preferences.getEditor().setIsNavigation(isNavigation).apply()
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
    val onFinalLeg: Boolean
)

class MockTripViewModel(
    override var tripListState: TripUiState,
    override var tripTrackState: TripPlannerJourney? = null,
    override var isLoading: Boolean = tripListState is TripUiState.Initial,
    override var error: Exception? = null,
    override var lastRefresh: LocalDateTime? = LocalDateTime.now(),
    override var originName: String = DEFAULT_ORIGIN_NAME,
    override var destinationName: String = DEFAULT_DESTINATION_NAME,
    override var scheduledTrip: ScheduledTripSettings? = null,
    override var savedTrip: SavedTripPlannerJourney? = null,
    override var isNavigation: Boolean = false,
    override val testOverrideNavTime: ZonedDateTime? = null,
    val mockIsAmbient: Boolean = false
) : TripViewModelInterface {
    override fun getTrips() {}
    override fun reverseTrip() {}
    override fun toggleIsNavigation() {}
    override fun selectTrip(trip: TripPlannerJourney?) {}
    override fun isAmbient() = mockIsAmbient
    override fun getAmbientState() =
        if (mockIsAmbient) AmbientState.Ambient(
            isLowBitAmbient = true,
            doBurnInProtection = true
        ) else AmbientState.Interactive
}
