package com.samleatherdale.trainwatch.presentation.viewmodel

import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samleatherdale.trainwatch.model.TripPlannerResponse
import com.samleatherdale.trainwatch.network.TFNSWApiRepository
import com.samleatherdale.trainwatch.presentation.Preferences
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.time.LocalDateTime

sealed interface TripUiState {
    data class Success(val response: TripPlannerResponse) : TripUiState
    data class Error(val e: Exception) : TripUiState
    object Loading : TripUiState
}

class TripViewModel(private val repo: TFNSWApiRepository, private val preferences: Preferences) :
    ViewModel() {
    private val logTag = "TripViewModel"

    /** The mutable State that stores the status of the most recent request */
    var tripUiState: TripUiState by mutableStateOf(TripUiState.Loading)
        private set
    var isLoading: Boolean by mutableStateOf(true)
        private set
    var lastRefresh: LocalDateTime? by mutableStateOf(null)
        private set
    private val handler = Handler(Looper.getMainLooper())
    private val runnable = Runnable {
        getTrips()
    }

    fun getTrips() {
        stopTimer()
        isLoading = true
        viewModelScope.launch {
            tripUiState = try {
                TripUiState.Success(
                    repo.getTrips(
                        preferences.getOriginId(),
                        preferences.getDestinationId(),
                        preferences.getTrainsOnly()
                    )
                )
            } catch (e: IOException) {
                Log.e(logTag, e.toString())
                TripUiState.Error(e)
            } catch (e: HttpException) {
                Log.e(logTag, e.toString())
                TripUiState.Error(e)
            }
            isLoading = false
            lastRefresh = LocalDateTime.now()
            startTimer()
        }

    }

    fun reverseTrip() {
        preferences.reverseTrip()
        getTrips()
    }

    fun stopTimer() {
        handler.removeCallbacks(runnable)
    }

    fun startTimer() {
        stopTimer()
        handler.postDelayed(runnable, 30000)
    }
}
