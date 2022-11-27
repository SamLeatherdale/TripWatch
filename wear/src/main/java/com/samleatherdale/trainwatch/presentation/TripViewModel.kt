package com.samleatherdale.trainwatch.presentation

import android.util.Log
import com.samleatherdale.trainwatch.network.TFNSWApiRepository

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samleatherdale.trainwatch.BuildConfig
import com.samleatherdale.trainwatch.model.TripPlannerResponse
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.time.LocalDateTime
import java.util.Timer
import java.util.TimerTask

/**
 * UI state for the Home screen
 */

sealed interface TripUiState {
    data class Success(val response: TripPlannerResponse) : TripUiState
    data class Error(val e: Exception) : TripUiState
    object Loading : TripUiState
}

const val TAG = "NetworkError"

class TripViewModel(private val repo: TFNSWApiRepository) : ViewModel() {
    /** The mutable State that stores the status of the most recent request */
    var tripUiState: TripUiState by mutableStateOf(TripUiState.Loading)
        private set
    var lastRefresh: LocalDateTime? by mutableStateOf(null)
        private set
    var fromStop: String by mutableStateOf(BuildConfig.DEFAULT_FROM_STOP)
        private set
    var toStop: String by mutableStateOf(BuildConfig.DEFAULT_TO_STOP)
        private set

    /**
     * Call on init so we can display status immediately.
     */
    init {
        Timer().scheduleAtFixedRate(object: TimerTask() {
            override fun run() {
                getTrips()
            }
        }, 0, 30000)
    }

    fun getTrips() {
        viewModelScope.launch {
            tripUiState = TripUiState.Loading
            tripUiState = try {
                TripUiState.Success(repo.getTrips(fromStop, toStop))
            } catch (e: IOException) {
                Log.e(TAG, e.toString())
                TripUiState.Error(e)
            } catch (e: HttpException) {
                Log.e(TAG, e.toString())
                TripUiState.Error(e)
            }
            lastRefresh = LocalDateTime.now()
        }
    }

    fun reverseTrip() {
        val toTemp = toStop
        toStop = fromStop
        fromStop = toTemp
        getTrips()
    }
}
