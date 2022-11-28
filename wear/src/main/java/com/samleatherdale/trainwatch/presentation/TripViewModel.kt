package com.samleatherdale.trainwatch.presentation

import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samleatherdale.trainwatch.BuildConfig
import com.samleatherdale.trainwatch.model.TripPlannerResponse
import com.samleatherdale.trainwatch.network.TFNSWApiRepository
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.time.LocalDateTime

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
    var isLoading: Boolean by mutableStateOf(true)
        private set
    var lastRefresh: LocalDateTime? by mutableStateOf(null)
        private set
    var fromStop: String by mutableStateOf(BuildConfig.DEFAULT_FROM_STOP)
        private set
    var toStop: String by mutableStateOf(BuildConfig.DEFAULT_TO_STOP)
        private set
    private val handler = Handler(Looper.getMainLooper())
    private val runnable = Runnable {
        getTrips()
    }

    /**
     * Call on init so we can display status immediately.
     */
    init {
        getTrips()
    }

    fun getTrips() {
        handler.removeCallbacks(runnable)
        isLoading = true
        viewModelScope.launch {
            tripUiState = try {
                TripUiState.Success(repo.getTrips(fromStop, toStop))
            } catch (e: IOException) {
                Log.e(TAG, e.toString())
                TripUiState.Error(e)
            } catch (e: HttpException) {
                Log.e(TAG, e.toString())
                TripUiState.Error(e)
            }
            isLoading = false
            lastRefresh = LocalDateTime.now()
            handler.postDelayed(runnable, 30000)
        }

    }

    fun reverseTrip() {
        val toTemp = toStop
        toStop = fromStop
        fromStop = toTemp
        getTrips()
    }
}
