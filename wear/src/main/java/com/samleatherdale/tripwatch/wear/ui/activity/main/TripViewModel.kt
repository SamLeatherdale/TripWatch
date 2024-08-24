package com.samleatherdale.tripwatch.wear.ui.activity.main

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.PermissionChecker
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samleatherdale.tripwatch.common.data.AppContainer
import com.samleatherdale.tripwatch.common.exception.TransportApiException
import com.samleatherdale.tripwatch.common.model.*
import com.samleatherdale.tripwatch.common.model.mocks.mockSavedTrip
import com.samleatherdale.tripwatch.common.util.ZonedDateTimeSerializer
import com.samleatherdale.tripwatch.common.util.parseApiDateTime
import com.samleatherdale.tripwatch.wear.AlarmBroadcastReceiver
import com.samleatherdale.tripwatch.wear.WearApp
import com.samleatherdale.tripwatch.wear.ui.activity.AmbientCallbackState
import com.samleatherdale.tripwatch.wear.ui.activity.AmbientState
import com.samleatherdale.tripwatch.wear.ui.complication.helper.ComplicationTapBroadcastReceiver
import com.samleatherdale.tripwatch.wear.ui.tile.CurrentTripTileService
import com.samleatherdale.tripwatch.wear.ui.tile.TripListTileService
import com.samleatherdale.tripwatch.wear.util.*
import kotlinx.coroutines.*
import kotlinx.serialization.Serializable
import retrofit2.HttpException
import java.io.IOException
import java.lang.Runnable
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZonedDateTime
import kotlin.math.absoluteValue
import kotlin.math.ceil


const val REFRESH_INTERVAL_MS = 30000L

sealed interface TripUiState {
    @Serializable
    data class Success(
        val journeys: List<TripPlannerJourney>,
        @Serializable(with = ZonedDateTimeSerializer::class)
        val fetchTime: ZonedDateTime = ZonedDateTime.now(),
    ) : TripUiState {
        fun isFresh(buffer: Duration) =
            Duration.between(fetchTime, ZonedDateTime.now()) < (Duration.ofMillis(
                REFRESH_INTERVAL_MS
            ) + buffer)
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
    fun getAnyActiveSchedule(): ScheduledTripSettings?
    fun getMoreTrips(isPrev: Boolean)
    fun getTrips(getMore: Int? = null)
    fun reverseTrip()
    fun toggleIsNavigation(override: Boolean? = null, trip: TripPlannerJourney? = null)
    fun selectTrip(trip: TripPlannerJourney?)
    fun hasError() = error != null
    fun hasConnectionError(error: Throwable?) = error is IOException || error is HttpException
    fun isAmbient(): Boolean
    fun getAmbientState(): AmbientState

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
        JourneyDetails(
            fromInfo = fromInfo,
            toInfo = toInfo,
            timeEst = journey.getDepartureEst(),
            timePlan = journey.getDeparturePlanned(),
            onFinalLeg = false,
            verb = "Depart"
        )
    } else {
        JourneyDetails(
            fromInfo = fromInfo,
            toInfo = toInfo,
            timeEst = journey.getArrivalEst(),
            timePlan = journey.getArrivalPlanned(),
            onFinalLeg = true,
            verb = "Arrive".takeUnless { journey.getHasArrived() } ?: "Arrived"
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

    val verb = if (nextLeg.transportation.getTransportMode()?.isChangeover() == true) {
        "Change"
    } else if (currentLegInfo.onFinalLeg) {
        if (compareTime?.isAfter(timeEst) == true) "Arrived" else "Arrive"
    } else "Depart"

    return JourneyDetails(
        fromInfo = fromInfo,
        toInfo = toInfo,
        timeEst = timeEst,
        timePlan = timePlan,
        onFinalLeg = currentLegInfo.onFinalLeg,
        verb = verb
    )
}

enum class LoadingType {
    REFRESH,
    GET_PREVIOUS,
    GET_NEXT
}

class TripViewModel(
    private val container: AppContainer,
    private val preferences: Preferences,
    private val ambientCallbackState: AmbientCallbackState,
    private val singlePermissionRequest: ActivityResultLauncher<String>,
    private val checkPermission: (String) -> Int,
    override var prefsLastEdited: String = "",
) :
    ViewModel(), TripViewModelInterface {
    companion object {
        const val TAG = "TripViewModel"
        const val MAX_TRIP_COUNT = 10
        const val GET_MORE_OFFSET = 15
    }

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
        val localSavedTrip = savedTrip ?: return false
        if (localSavedTrip.journey.getArrivalEst().plusHours(1).isBefore(ZonedDateTime.now())) {
            selectTrip(null)
            return true
        }
        return false
    }

    override fun getAnyActiveSchedule(): ScheduledTripSettings? {
        return savedTrip?.scheduleSettings ?: preferences.getScheduledTrip()?.takeIf { it.isActive }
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

    private fun getStopGroups(): List<Pair<GenericStopFinderLocation, GenericStopFinderLocation>> {
        val stops = currentTrip.stops
        val groups = mutableListOf<Pair<GenericStopFinderLocation, GenericStopFinderLocation>>()
        for (i in 1 until stops.size) {
            groups.add(Pair(stops[i - 1], stops[i]))
        }
        return groups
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
        // Be careful with launch propagating exceptions
        // See https://kotlinlang.org/docs/exception-handling.html#exception-propagation
        val exceptionHandler = CoroutineExceptionHandler { _, e ->
            val ex = e.cause?.takeIf { e is CancellationException } ?: e
            if (hasConnectionError(ex) || ex is TransportApiException) {
                Log.d(TAG, "Dropping already handled error ${ex.javaClass.name}")
                error = ex
            } else {
                throw ex
            }
        }
        tripsJob = viewModelScope.launch(exceptionHandler) {
            var tempState: TripUiState? = null
            val localSavedTrip = savedTrip
            val scheduleSettings = if (getMore != null) {
                (getAnyActiveSchedule() ?: ScheduledTripSettings.fromNow()).applyGetMore(getMore)
            } else getAnyActiveSchedule()
            try {
                val tripLists = if (currentTrip.isDepartureOnly()) {
                    listOf(
                        container.tripPlanner.getStopDepartures(
                            stopId = currentTrip.origin.id,
                            excludedModes = preferences.getExcludedModes(),
                            scheduleSettings = scheduleSettings,
                        )
                    )
                } else {
                    getStopGroups().map { it ->
                        async {
                            container.tripPlanner.getTrips(
                                tripCount = MAX_TRIP_COUNT,
                                fromStop = it.first.id,
                                toStop = it.second.id,
                                excludedModes = preferences.getExcludedModes(),
                                scheduleSettings = scheduleSettings,
                            ).sortedBy { it.getDepartureEst() }
                        }
                    }.awaitAll()
                }
                var journeys = linkTrips(tripLists)
                if (getMore != null) {
                    journeys = journeys.concat(getTripList())
                }
                if (localSavedTrip != null && journeys.findTrackedTrip(localSavedTrip) == null) {
                    journeys = listOf(localSavedTrip.journey) + journeys
                }
                var successTrips = TripUiState.Success(
                    journeys = journeys
                )
                // If there are no trips and there was an error, record the error
                if (journeys.isEmpty()) {
                    error = error ?: Exception("No trips found")
                }
                // Save trip planner trips now in case something goes wrong with realtime
                @Suppress("UNUSED_VALUE") // It's not unused because it might throw an exception
                tempState = successTrips

                // Now start realtime augmentation
                val tripsToFetch = successTrips.journeys
                val realtimeJourneys = container.realtime.getRealtimeForTrips(
                    journeys = tripsToFetch
                )
                successTrips = successTrips.copy(
                    journeys = realtimeJourneys
                )
                tempState = successTrips

                // Save results to datastore
                WearApp.getInstance().dataStore.setSelectedTrip(localSavedTrip?.let {
                    realtimeJourneys.findTrackedTrip(localSavedTrip)
                })
                rescheduleAllAlarms(realtimeJourneys)
                error = null
            } catch (e: Exception) {
                // Save progress we've made
                val ex = e.cause?.takeIf { e is CancellationException } ?: e
                if (hasConnectionError(ex) || ex is TransportApiException) {
                    Log.e(TAG, ex.toString())
                    error = ex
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
                if (tempState != null) {
                    if (tempState is TripUiState.Success) {
                        tripListState = tempState.copy(
                            journeys = tempState.journeys.sorted(
                                scheduledTrip.isScheduleActive() && scheduledTrip?.isDeparture == false,
                            )
                        )
                        WearApp.getInstance().dataStore.setCachedTrips(tempState)
                        // Update all services that depend on the cached trip list
                        TripListTileService.updateTiles()
                        CurrentTripTileService.updateTiles()
                        ComplicationTapBroadcastReceiver.updateAll()
                    } else {
                        tripListState = tempState
                    }
                }

            }
            isLoading = false
            lastRefresh = LocalDateTime.now()
            scheduleTimer()
        }
    }

    private fun linkTrips(tripLists: List<List<TripPlannerJourney>>): List<TripPlannerJourney> {
        val subtrips = getSubtrips(tripLists[0], tripLists.drop(1))
        return subtrips.map { journeys ->
            // Create a new journey from the subtrips
            val first = journeys.first()
            if (journeys.size == 1) {
                return@map first
            }
            // Collapse any consecutive legs with the same ID
            val allLegs = journeys.flatMap { it.legs }
            val legs = mutableListOf(allLegs.first())
            for (i in 1 until allLegs.size) {
                val lastLeg = legs.last()
                val leg = allLegs[i]
                if (leg.getId() == lastLeg.getId() && leg.getId() != null) {
                    legs[legs.lastIndex] = lastLeg.append(leg)
                } else {
                    legs.add(leg)
                }
            }
            return@map first.copy(
                interchanges = legs.size - 1,
                legs = legs
            ).init(first.fetchedWithSchedule)
        }
    }

    private fun getSubtrips(
        subtrips: List<TripPlannerJourney>,
        restLists: List<List<TripPlannerJourney>>,
        parentNext: TripPlannerJourney? = null
    ): List<List<TripPlannerJourney>> {
        return subtrips.mapIndexed { index, trip ->
            val trips = if (restLists.isNotEmpty()) {
                getLinkedTrips(
                    trip,
                    if (subtrips.lastIndex == index) parentNext else subtrips[index + 1],
                    restLists
                ).map { listOf(trip) + it }
            } else {
                listOf(listOf(trip))
            }
            trips
        }.flatten()
    }

    private fun getLinkedTrips(
        current: TripPlannerJourney,
        next: TripPlannerJourney?,
        tripLists: List<List<TripPlannerJourney>>
    ): List<List<TripPlannerJourney>> {
        val list = tripLists[0]
        val restLists = tripLists.drop(1)
        val subtrips = list.filter { trip ->
            trip.getDepartureEst().isAfter(current.getArrivalEst())
                    && (next == null || trip.getDepartureEst().isBefore(next.getArrivalEst()))
        }
        return getSubtrips(subtrips, restLists, next)
    }

    fun getFreshCurrentTrip() = preferences.getCurrentTrip()

    fun saveCurrentTrip(trip: SavedTrip) {
        tripsJob?.cancel()
        preferences.setCurrentTrip(trip)
        refreshPreferences()
        getTrips()
    }

    fun addRecentStops(stops: List<GenericStopFinderLocation>) {
        preferences.addRecentStops(stops)
    }

    override fun reverseTrip() {
        tripsJob?.cancel()
        preferences.reverseTrip()
        refreshPreferences()
        getTrips()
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

    private fun getAlarmManager() =
        WearApp.getInstance().getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun supportsExactAlarm(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S || getAlarmManager().canScheduleExactAlarms()
    }

    fun permissionResult(isGranted: Boolean) {
        permissionCallback?.invoke(isGranted)
        permissionCallback = null
    }

    fun getNotificationPermission(callback: () -> Unit) {
        val context = WearApp.getInstance().applicationContext
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || checkPermission(Manifest.permission.POST_NOTIFICATIONS) == PermissionChecker.PERMISSION_GRANTED) {
            callback()
        } else {
            permissionCallback = {
                if (it) {
                    callback()
                } else {
                    Toast.makeText(
                        context,
                        "Enable notifications to use alarms",
                        Toast.LENGTH_SHORT
                    ).show()
                    if (checkPermission(Manifest.permission.POST_NOTIFICATIONS) == PermissionChecker.PERMISSION_DENIED_APP_OP) {
                        WearApp.getInstance().openPermissionSettings()
                    }
                }
            }
            singlePermissionRequest.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun rescheduleAllAlarms(trips: List<TripPlannerJourney>) {
        val tripById = trips.associateBy { it.getId() }
        alarms = preferences.getAlarms().map {
            // If the alarm has already gone off, don't reschedule it
            if (it.hasAlerted || !it.isActive) {
                return@map it
            }
            // If we can't find the trip, leave the alarm as is
            val trip = tripById[it.tripId] ?: return@map it

            // Cancel the existing alarm
            cancelAlarm(it)

            // Create a new alarm with the new time
            val leg = it.legIdx?.let { idx -> trip.legs[idx] }
            val alarm = it.setTrip(trip, leg)

            // Reschedule the alarm at the new time
            scheduleAlarm(alarm)
            alarm
        }
        preferences.setAlarms(alarms)
    }

    private fun getAlarmIntent(alarm: AlarmSettings): PendingIntent {
        val context = WearApp.getInstance().applicationContext
        val handleAlarmIntent = Intent(context, AlarmBroadcastReceiver::class.java)
            .setData(Uri.parse(AlarmBroadcastReceiver.createAlarmBroadcastUri(alarm.alarmId)))
            .putExtra(AlarmBroadcastReceiver.EXTRA_ALARM_ID, alarm.alarmId)
            .putExtra(
                AlarmBroadcastReceiver.EXTRA_ALARM_MESSAGE,
                alarm.getNotificationMessage(context)
            )
            .putExtra(
                MainActivity.EXTRA_START_DESTINATION,
                MainActivityRoute.serialize(MainActivityRoute.RingAlarm(alarm.alarmId))
            )
        return PendingIntent.getBroadcast(
            context,
            0,
            handleAlarmIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /**
     * Handles scheduling the alarm with the system alarm manager.
     */
    private fun scheduleAlarm(
        alarm: AlarmSettings,
    ) {
        val context = WearApp.getInstance().applicationContext
        val alarmManager = getAlarmManager()
        val pendingHandleAlarm = getAlarmIntent(alarm)
        val alarmId = alarm.alarmId
        val alarmTime = alarm.getAlarmTime()
        val epochMillis = alarmTime.toInstant().toEpochMilli()

        if (supportsExactAlarm()) {
            Log.v(TAG, "Setting alarm for $alarmTime ($alarmId)")
            val editAlarmIntent = Intent(context, MainActivity::class.java)
                .setData(Uri.parse(AlarmBroadcastReceiver.createAlarmEditUri(alarmId)))
                .putExtra(
                    MainActivity.EXTRA_START_DESTINATION,
                    MainActivityRoute.serialize(
                        MainActivityRoute.ScheduleAlarm(
                            alarm.tripId,
                            alarm.legIdx?.toString()
                        )
                    )
                )
            val pendingEditAlarm = PendingIntent.getActivity(
                context, 0, editAlarmIntent,
                PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.setAlarmClock(
                AlarmManager.AlarmClockInfo(
                    epochMillis,
                    pendingEditAlarm
                ), pendingHandleAlarm
            )
        } else {
            Log.v(TAG, "Setting idle wakeup for $alarmTime ($alarmId)")
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                epochMillis,
                pendingHandleAlarm
            )
        }
    }

    private fun cancelAlarm(alarm: AlarmSettings) {
        getAlarmManager().cancel(getAlarmIntent(alarm))
    }

    fun saveAlarm(alarm: AlarmSettings) {
        writeAlarm(alarm)
        if (!alarm.isActive) {
            cancelAlarm(alarm)
        } else {
            scheduleAlarm(alarm)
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
                excludedModes = preferences.getExcludedModes(),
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

    override fun isAmbient() = ambientCallbackState.ambientState is AmbientState.Ambient
    override fun getAmbientState() = ambientCallbackState.ambientState
}

data class JourneyDetails(
    val fromInfo: NavigationInfo,
    val toInfo: NavigationInfo,
    val timeEst: ZonedDateTime,
    val timePlan: ZonedDateTime,
    val onFinalLeg: Boolean,
    val verb: String
)

class MockTripViewModel(
    override var tripListState: TripUiState = TripUiState.Success(getTripPlannerResponseExample()),
    override var isLoading: Boolean = tripListState is TripUiState.Initial,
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
    override val testOverrideNavTime: ZonedDateTime? = null,
    val mockIsAmbient: Boolean = false,
    val mockActiveSchedule: ScheduledTripSettings? = null
) : TripViewModelInterface {
    override fun getAnyActiveSchedule(): ScheduledTripSettings? {
        return mockActiveSchedule
    }

    override fun getMoreTrips(isPrev: Boolean) {
        TODO("Not yet implemented")
    }

    override fun getTrips(getMore: Int?) {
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
