package com.samleatherdale.tripwatch.wear.ui.activity.main

import android.Manifest
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.annotation.StringRes
import androidx.core.content.PermissionChecker
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samleatherdale.tripwatch.common.model.*
import com.samleatherdale.tripwatch.common.model.mocks.mockSavedTrip
import com.samleatherdale.tripwatch.common.network.AppContainer
import com.samleatherdale.tripwatch.common.util.parseApiDateTime
import com.samleatherdale.tripwatch.wear.AlarmBroadcastReceiver
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.WearApp
import com.samleatherdale.tripwatch.wear.model.TripUiState
import com.samleatherdale.tripwatch.wear.ui.util.journeyVerbRes
import com.samleatherdale.tripwatch.wear.network.FetchTripService
import com.samleatherdale.tripwatch.wear.util.Preferences
import com.samleatherdale.tripwatch.wear.util.dataStore
import com.samleatherdale.tripwatch.wear.util.getCachedTrips
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZonedDateTime
import kotlin.math.absoluteValue
import kotlin.math.ceil


const val REFRESH_INTERVAL_MS = 30000L

sealed interface JourneySource {
    data object NoneSelected : JourneySource
    data object Selected : JourneySource
    data object NotFound : JourneySource
}

data class JourneyWithSource(
    val source: JourneySource,
    val journey: TripPlannerJourney?
)

interface TripViewModelInterface {
    var tripListState: TripUiState
    var isLoading: Boolean
    var loadingType: LoadingType
    var error: Throwable?
    var lastRefresh: LocalDateTime?
    var prefsLastEdited: String
    var currentTrip: SavedTrip
    var scheduledTrip: ScheduledTripSettings?
    var savedTrip: SavedTripPlannerJourney?
    var isNavigation: Boolean
    var alarms: List<AlarmSettings>
    var fareType: FareType
    val testOverrideNavTime: ZonedDateTime?
    fun getMoreTrips(isPrev: Boolean)
    fun getTrips(getMore: Int? = null)
    fun reverseTrip()
    fun toggleIsNavigation(override: Boolean? = null, trip: TripPlannerJourney? = null)
    fun selectTrip(trip: TripPlannerJourney?)
    fun hasError() = error != null
    fun hasConnectionError() = FetchTripService.hasConnectionError(error)

    fun isFresh(buffer: Duration = Duration.ZERO) =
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
        val localSavedTrip = savedTrip
        if (localSavedTrip != null) {
            source = JourneySource.NotFound
            val selectedTrip = journeys.findTrackedTrip(localSavedTrip)
            // We will always find the trip as it's appended to the journeys list
            if (selectedTrip != null) {
                journey = selectedTrip
                if (selectedTrip.fromApi) {
                    source = JourneySource.Selected
                }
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
    includeChangeover: Boolean = true,
    forceLegIdx: Int? = null
): JourneyDetails {
    return if (isNavigation) {
        val legInfo = journey.getLiveLegInfo(
            includeChangeover = includeChangeover,
            time = ZonedDateTime.now(),
            forceLegIdx = forceLegIdx
        )
        getNavigationJourneyDetails(
            currentLegInfo = legInfo,
            compareTime = ZonedDateTime.now()
        )
    } else {
        getOverviewJourneyDetails(journey)
    }
}

/**
 * Get the journey details displayed for a trip in overview mode (i.e. not navigation mode)
 */
fun getOverviewJourneyDetails(
    journey: TripPlannerJourney,
    isDeparture: Boolean = journey.isDepartureInFuture()
): JourneyDetails {
    // Default to trip overview mode
    val currentLeg = journey.legs.first()
    val lastLeg = journey.legs.last()

    val fromInfo = NavigationInfo(
        name = journey.getFromName(),
        transport = currentLeg.transportation,
        navType = NavigationType.START
    )
    val toInfo = NavigationInfo(
        name = journey.getToName(),
        transport = if (journey.legs.size > 1) lastLeg.transportation else null,
        navType = NavigationType.END
    )

    return if (isDeparture) {
        val (verbRes, verbLowerRes) = journeyVerbRes(depart = true)
        JourneyDetails(
            fromInfo = fromInfo,
            toInfo = toInfo,
            timeEst = journey.getDepartureEst(),
            timePlan = journey.getDeparturePlanned(),
            onFinalLeg = false,
            verbRes = verbRes,
            verbLowerRes = verbLowerRes
        )
    } else {
        val (verbRes, verbLowerRes) = journeyVerbRes(
            depart = false,
            arrived = journey.getHasArrived()
        )
        JourneyDetails(
            fromInfo = fromInfo,
            toInfo = toInfo,
            timeEst = journey.getArrivalEst(),
            timePlan = journey.getArrivalPlanned(),
            onFinalLeg = true,
            verbRes = verbRes,
            verbLowerRes = verbLowerRes
        )
    }

}

fun getNavigationJourneyDetails(
    currentLegInfo: NextLegInfo,
    compareTime: ZonedDateTime? = null
): JourneyDetails {
    val nextLeg = currentLegInfo.next
    val futureLeg = currentLegInfo.future

    val fromInfo = NavigationInfo(
        name = nextLeg.origin.resolveName(),
        transport = nextLeg.transportation,
        navType = NavigationType.START.takeIf { currentLegInfo.isFirst } ?: NavigationType.CHANGE
    )
    val toInfo = NavigationInfo(
        name = nextLeg.destination.resolveName(),
        transport = futureLeg?.transportation,
        navType = NavigationType.END.takeIf { currentLegInfo.isLast } ?: NavigationType.CHANGE
    )
    val timeEst = parseApiDateTime(nextLeg.origin.departureTimeEstimated)
        .takeUnless { currentLegInfo.onFinalLeg }
        ?: parseApiDateTime(nextLeg.destination.arrivalTimeEstimated)
    val timePlan = parseApiDateTime(nextLeg.origin.departureTimePlanned)
        .takeUnless { currentLegInfo.onFinalLeg }
        ?: parseApiDateTime(nextLeg.destination.arrivalTimePlanned)

    val isChangeover = nextLeg.transportation.getTransportMode()?.isChangeover() == true
    val arrived = currentLegInfo.onFinalLeg && compareTime?.isAfter(timeEst) == true
    val (verbRes, verbLowerRes) = journeyVerbRes(
        depart = !currentLegInfo.onFinalLeg,
        arrived = arrived,
        change = isChangeover
    )

    return JourneyDetails(
        fromInfo = fromInfo,
        toInfo = toInfo,
        timeEst = timeEst,
        timePlan = timePlan,
        onFinalLeg = currentLegInfo.onFinalLeg,
        verbRes = verbRes,
        verbLowerRes = verbLowerRes
    )
}

enum class LoadingType {
    REFRESH,
    GET_PREVIOUS,
    GET_NEXT
}

class TripViewModel(
    container: AppContainer,
    private val preferences: Preferences,
    private val singlePermissionRequest: ActivityResultLauncher<String>,
    private val checkPermission: (String) -> Int,
    override var prefsLastEdited: String = "",
    private val notifyRpcUpdate: () -> Unit
) :
    ViewModel(), TripViewModelInterface {
    companion object {
        const val TAG = "TripViewModel"
        const val GET_MORE_OFFSET = 15
    }

    private val fetchTripService = FetchTripService(container, preferences)
    private var getPreviousCount = 0
    private var getNextCount = 0

    /** The mutable State that stores the status of the most recent request */
    override var tripListState: TripUiState by mutableStateOf(TripUiState.Initial)
    override var isLoading: Boolean by mutableStateOf(true)
    override var loadingType: LoadingType by mutableStateOf(LoadingType.REFRESH)
    override var error: Throwable? by mutableStateOf(null)
    override var lastRefresh: LocalDateTime? by mutableStateOf(null)

    override var currentTrip: SavedTrip by mutableStateOf(preferences.getCurrentTrip())
    override var scheduledTrip: ScheduledTripSettings? by mutableStateOf(preferences.getScheduledTrip())

    /** Watched trip */
    override var savedTrip: SavedTripPlannerJourney? by mutableStateOf(preferences.getSelectedTrip())
    override var isNavigation: Boolean by mutableStateOf(preferences.getIsNavigation())

    override var alarms: List<AlarmSettings> by mutableStateOf(preferences.getAlarms())
    override var fareType: FareType by mutableStateOf(preferences.getFareType())
    var lastAlarm: AlarmSettings? by mutableStateOf(preferences.getLastAlarm())

    override val testOverrideNavTime: ZonedDateTime? = null
    private val handler = Handler(Looper.getMainLooper())
    private val runnable = Runnable {
        getTrips()
    }
    private var permissionCallback: ((Boolean) -> Unit)? = null
    private var isTimerActive = false
    private var tripsJob: Job? = null

    suspend fun asyncInit() {
        getCachedTrips()
    }

    private suspend fun getCachedTrips() {
        val cachedTrips = WearApp.getInstance().dataStore.getCachedTrips() ?: return
        if (cachedTrips.isFresh(Duration.ofHours(1))) {
            tripListState = cachedTrips
        }
    }

    fun clearStaleTrip(): Boolean {
        if (fetchTripService.clearStaleTrip()) {
            selectTrip(null)
            return true
        }
        return false
    }

    override fun getMoreTrips(isPrev: Boolean) {
        val minutesToGet = getAverageGap() * 3
        if (isPrev) {
            getPreviousCount--
            getTrips(getPreviousCount * minutesToGet)
        } else {
            getNextCount++
            getTrips(getNextCount * minutesToGet)
        }
    }

    private fun getAverageGap(): Int {
        // Find the average gap between trains and fetch x number
        val state = tripListState
        return if (state is TripUiState.Success && state.journeys.size >= 2) {
            val trips = state.journeys
            val average = trips.take(trips.size - 1).mapIndexed { index, tripPlannerJourney ->
                // Calculate gap between this and next trip
                Duration.between(
                    tripPlannerJourney.getDeparturePlanned(),
                    trips[index + 1].getDeparturePlanned()
                ).toMinutes().absoluteValue
            }.average()
            ceil(average).toInt()
        } else {
            GET_MORE_OFFSET
        }
    }

    override fun getTrips(getMore: Int?) {
        if (!isTimerActive) {
            return
        }
        unscheduleTimer()
        isLoading = true
        loadingType = if (getMore == null) {
            LoadingType.REFRESH
        } else if (getMore < 0) {
            LoadingType.GET_PREVIOUS
        } else {
            LoadingType.GET_NEXT
        }
        tripsJob?.cancel()
        tripsJob = viewModelScope.launch {
            val result = fetchTripService.getTrips(getMore, getTripList())
            result.onFailure {
                error = it
            }
            result.onSuccess {
                tripListState = it.state
                alarms = it.alarms
                error = it.error
            }

            if (getMore == null) {
                getPreviousCount = 0
                getNextCount = 0
            }
            isLoading = false
            lastRefresh = LocalDateTime.now()
            scheduleTimer()
        }
    }


    fun getFreshCurrentTrip() = preferences.getCurrentTrip()

    fun saveCurrentTrip(trip: SavedTrip) {
        tripsJob?.cancel()
        preferences.setCurrentTrip(trip)
        refreshPreferences()
        getTrips()
        notifyRpcUpdate()
    }

    fun addRecentStops(stops: List<GenericStopFinderLocation>) {
        preferences.addRecentStops(stops)
        notifyRpcUpdate()
    }

    override fun reverseTrip() {
        tripsJob?.cancel()
        preferences.reverseTrip()
        refreshPreferences()
        getTrips()
        notifyRpcUpdate()
    }

    private fun setIsNavigation(newIsNavigation: Boolean) {
        isNavigation = newIsNavigation
        preferences.setIsNavigation(newIsNavigation)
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
        }
        isNavigation = newIsNavigation
        preferences.setIsNavigation(newIsNavigation)
    }

    fun getPendingAlarm(tripId: String, legIdx: Int?): AlarmSettings? {
        return alarms.firstOrNull {
            !it.hasAlerted && it.tripId == tripId && it.legIdx == legIdx
        }
    }

    fun permissionResult(isGranted: Boolean) {
        permissionCallback?.invoke(isGranted)
        permissionCallback = null
    }

    fun getNotificationPermission(callback: () -> Unit) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            checkPermission(Manifest.permission.POST_NOTIFICATIONS) == PermissionChecker.PERMISSION_GRANTED
        ) {
            callback()
            return
        }
        permissionCallback = { isGranted ->
            if (isGranted) {
                callback()
            } else {
                Toast.makeText(
                    WearApp.getInstance().applicationContext,
                    WearApp.getInstance().getString(R.string.alarm_enable_notifications),
                    Toast.LENGTH_SHORT
                ).show()
                if (checkPermission(Manifest.permission.POST_NOTIFICATIONS) == PermissionChecker.PERMISSION_DENIED_APP_OP) {
                    WearApp.getInstance().openNotificationSettings()
                }
            }
        }
        singlePermissionRequest.launch(Manifest.permission.POST_NOTIFICATIONS)
    }


    fun saveAlarm(alarm: AlarmSettings) {
        writeAlarm(alarm)
        if (!alarm.isActive) {
            AlarmBroadcastReceiver.cancelAlarm(alarm)
        } else {
            AlarmBroadcastReceiver.scheduleAlarm(alarm)
        }
    }

    private fun writeAlarm(alarm: AlarmSettings) {
        alarms = alarm.removeFromList(alarms) + listOf(alarm)
        lastAlarm = alarm
        preferences.setAlarms(alarms)
        preferences.setLastAlarm(alarm)
    }

    fun refreshPreferences(): Boolean {
        val savedLastEdited = prefsLastEdited
        prefsLastEdited = preferences.getLastEdited()
        val invalidated = savedLastEdited != prefsLastEdited
        if (invalidated) {
            tripListState = TripUiState.Initial
        }

        currentTrip = preferences.getCurrentTrip()
        scheduledTrip = preferences.getScheduledTrip()
        savedTrip = preferences.getSelectedTrip()
        isNavigation = preferences.getIsNavigation()
        alarms = preferences.getAlarms()
        fareType = preferences.getFareType()
        lastAlarm = preferences.getLastAlarm()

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
        if (trip == null) {
            savedTrip = null
            setIsNavigation(false)
            getTrips()
        } else {
            // We save the time that the trip departs, in order to keep it visible
            val departTime = trip.getDepartureEst().minusMinutes(2)
            savedTrip = SavedTripPlannerJourney(
                journey = trip,
                excludedModes = currentTrip.origin.excludedModes ?: emptySet(),
                scheduleSettings = trip.fetchedWithSchedule.takeIf { trip.isDepartureInFuture() }
                    ?: ScheduledTripSettings(
                        isDeparture = true,
                        date = departTime.toLocalDate(),
                        time = departTime.toLocalTime()
                    )
            )
        }
        preferences.selectTrip(savedTrip)
    }
}

data class JourneyDetails(
    val fromInfo: NavigationInfo,
    val toInfo: NavigationInfo,
    val timeEst: ZonedDateTime,
    val timePlan: ZonedDateTime,
    val onFinalLeg: Boolean,
    @StringRes val verbRes: Int,
    @StringRes val verbLowerRes: Int,
) {
    fun verb(context: Context): String = context.getString(verbRes)
    fun verbLower(context: Context): String = context.getString(verbLowerRes)
}

class MockTripViewModel(
    override var tripListState: TripUiState = TripUiState.Success(getTripPlannerResponseExample()),
    override var isLoading: Boolean = true,
    override var loadingType: LoadingType = LoadingType.REFRESH,
    override var error: Throwable? = null,
    override var lastRefresh: LocalDateTime? = LocalDateTime.now(),
    override var prefsLastEdited: String = "",
    override var currentTrip: SavedTrip = mockSavedTrip,
    override var scheduledTrip: ScheduledTripSettings? = null,
    override var savedTrip: SavedTripPlannerJourney? = null,
    override var isNavigation: Boolean = false,
    override var alarms: List<AlarmSettings> = listOf(),
    override var fareType: FareType = FareType.ADULT,
    override val testOverrideNavTime: ZonedDateTime? = null
) : TripViewModelInterface {
    override fun getMoreTrips(isPrev: Boolean) = throw NotImplementedError()

    override fun getTrips(getMore: Int?) = throw NotImplementedError()

    override fun reverseTrip() = throw NotImplementedError()

    override fun toggleIsNavigation(override: Boolean?, trip: TripPlannerJourney?) =
        throw NotImplementedError()

    override fun selectTrip(trip: TripPlannerJourney?) = throw NotImplementedError()
}

data class NavigationInfo(
    val name: String,
    val transport: TripPlannerTransportation?,
    val navType: NavigationType
)

enum class NavigationType {
    START,
    END,
    CHANGE
}
