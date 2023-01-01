package com.samleatherdale.trainwatch.presentation.viewmodel

import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samleatherdale.trainwatch.model.TripPlannerJourney
import com.samleatherdale.trainwatch.network.TFNSWApiRepository
import com.samleatherdale.trainwatch.presentation.PrefKey
import com.samleatherdale.trainwatch.presentation.Preferences
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.time.LocalDateTime

sealed interface TripUiState {
    data class Success(val journeys: List<TripPlannerJourney>) : TripUiState
    object Initial : TripUiState
}

interface TripViewModelInterface {
    var tripUiState: TripUiState
    var isLoading: Boolean
    var isError: Exception?
    var lastRefresh: LocalDateTime?
    var selectedTrip: String?
    fun getTrips()
    fun reverseTrip()
    fun selectTrip(tripId: String?)
}

class TripViewModel(private val repo: TFNSWApiRepository, private val preferences: Preferences) :
    ViewModel(), TripViewModelInterface {
    private val logTag = "TripViewModel"

    /** The mutable State that stores the status of the most recent request */
    override var tripUiState: TripUiState by mutableStateOf(TripUiState.Initial)
    override var isLoading: Boolean by mutableStateOf(true)
    override var isError: Exception? by mutableStateOf(null)
    override var lastRefresh: LocalDateTime? by mutableStateOf(null)
    override var selectedTrip: String? by mutableStateOf(preferences.getSelectedTrip())
    private val handler = Handler(Looper.getMainLooper())
    private val runnable = Runnable {
        getTrips()
    }
    private var isTimerActive = false

    override fun getTrips() {
        if (!isTimerActive) {
            return
        }
        unscheduleTimer()
        isLoading = true
        viewModelScope.launch {
            try {
                tripUiState = TripUiState.Success(
                    repo.getTrips(
                        tripCount = 4,
                        fromStop = preferences.getOriginId(),
                        toStop = preferences.getDestinationId(),
                        trainsOnly = preferences.getTrainsOnly()
                    )
                )
                isError = null
            } catch (e: IOException) {
                Log.e(logTag, e.toString())
                isError = e
            } catch (e: HttpException) {
                Log.e(logTag, e.toString())
                isError = e
            }
            isLoading = false
            lastRefresh = LocalDateTime.now()
            scheduleTimer()
        }
    }

    override fun reverseTrip() {
        preferences.reverseTrip()
        getTrips()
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
        handler.postDelayed(runnable, 30000)
    }

    private fun unscheduleTimer() {
        handler.removeCallbacks(runnable)
    }

    override fun selectTrip(tripId: String?) {
        selectedTrip = tripId
        preferences.getEditor().putString(PrefKey.SELECTED_TRIP.key, tripId).apply()
    }
}

class MockTripViewModel(
    override var tripUiState: TripUiState,
    override var isLoading: Boolean = tripUiState == TripUiState.Initial,
    override var isError: Exception? = null,
    override var lastRefresh: LocalDateTime? = LocalDateTime.now(),
    override var selectedTrip: String? = null
) : TripViewModelInterface {
    override fun getTrips() {}
    override fun reverseTrip() {}
    override fun selectTrip(tripId: String?) {}
}
