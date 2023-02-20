package com.samleatherdale.tripwatch.wear.ui.activity.main

import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samleatherdale.tripwatch.common.model.SavedTripPlannerJourney
import com.samleatherdale.tripwatch.common.model.ScheduledTripSettings
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.common.network.TFNSWApiRepository
import com.samleatherdale.tripwatch.common.util.parseApiDateTime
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

interface TripViewModelInterface {
    var tripListState: TripUiState
    var tripTrackState: TripUiState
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

    fun getTripById(id: String): TripPlannerJourney? {
        for (tripList in listOf(tripListState, tripTrackState)) {
            if (tripList is TripUiState.Success) {
                val trip = tripList.journeys.firstOrNull { it.getId() == id }
                if (trip != null) {
                    return trip
                }
            }
        }
        return null
    }

    fun getSelectedTrip(): TripPlannerJourney? {
        val id = savedTrip?.realtimeId
        return if (id != null) getTripById(id) else null
    }
}

class TripViewModel(private val repo: TFNSWApiRepository, private val preferences: Preferences) :
    ViewModel(), TripViewModelInterface {
    companion object {
        const val TAG = "TripViewModel"
    }

    private val tripListCount = 10

    /** The mutable State that stores the status of the most recent request */
    override var tripListState: TripUiState by mutableStateOf(TripUiState.Initial)
    override var tripTrackState: TripUiState by mutableStateOf(TripUiState.Initial)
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
    var isTripList = false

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
                if (isNavigation && localSavedTrip != null && !isTripList) {
                    tripTrackState = TripUiState.Success(
                        repo.getTripsBySaved(
                            savedTrip = localSavedTrip
                        )
                    )
                } else {
                    tripListState = TripUiState.Success(
                        repo.getTrips(
                            tripCount = tripListCount,
                            fromStop = preferences.getOriginId(),
                            toStop = preferences.getDestinationId(),
                            excludedModes = preferences.getExcludedModes(),
                            scheduledTrip = preferences.getScheduledTrip()
                        )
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
            tripTrackState = if (selectedTrip != null) {
                TripUiState.Success(listOf(selectedTrip))
            } else {
                TripUiState.Initial
            }
        } else {
            // Skip resetting if fresh
            if (!(tripList is TripUiState.Success && tripList.isFresh())) {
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
            tripTrackState = TripUiState.Initial
        }
    }

    fun enableTimerAndFetch() {
        isTimerActive = true
        getTrips()
    }

    fun disableTimer() {
        isTimerActive = false
        unscheduleTimer()
    }

    private fun scheduleTimer() {
        unscheduleTimer()
        handler.postDelayed(runnable, REFRESH_INTERVAL_MS)
    }

    private fun unscheduleTimer() {
        handler.removeCallbacks(runnable)
    }

    override fun selectTrip(trip: TripPlannerJourney?) {
        if (trip == null) {
            savedTrip = null
            isNavigation = false
            preferences.getEditor().setIsNavigation(isNavigation).apply()
        } else {
            val startTime = parseApiDateTime(trip.legs[0].origin.departureTimePlanned)
            savedTrip = SavedTripPlannerJourney(
                originId = preferences.getOriginId(),
                destinationId = preferences.getDestinationId(),
                excludedModes = preferences.getExcludedModes(),
                realtimeId = trip.getId(),
                timestampEpochMilli = startTime.toInstant().toEpochMilli()
            )
        }
        preferences.selectTrip(savedTrip)
    }
}

class MockTripViewModel(
    override var tripListState: TripUiState,
    override var tripTrackState: TripUiState = tripListState,
    override var isLoading: Boolean = tripListState == TripUiState.Initial,
    override var error: Exception? = null,
    override var lastRefresh: LocalDateTime? = LocalDateTime.now(),
    override var originName: String = DEFAULT_ORIGIN_NAME,
    override var destinationName: String = DEFAULT_DESTINATION_NAME,
    override var scheduledTrip: ScheduledTripSettings? = null,
    override var savedTrip: SavedTripPlannerJourney? = null,
    override var isNavigation: Boolean = false,
    override val testOverrideNavTime: ZonedDateTime? = null
) : TripViewModelInterface {
    override fun getTrips() {}
    override fun reverseTrip() {}
    override fun toggleIsNavigation() {}
    override fun selectTrip(trip: TripPlannerJourney?) {}
}
