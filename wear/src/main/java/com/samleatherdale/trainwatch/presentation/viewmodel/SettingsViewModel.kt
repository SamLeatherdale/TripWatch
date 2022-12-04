package com.samleatherdale.trainwatch.presentation.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samleatherdale.trainwatch.model.StopFinderLocation
import com.samleatherdale.trainwatch.network.TFNSWApiRepository
import com.samleatherdale.trainwatch.presentation.Preferences
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class StopFinderFilteredResponse(
    val locations: List<StopFinderLocation>,
    val initialLength: Int,
    val filteredLength: Int
)

sealed interface StopFinderState {
    data class Success(val response: StopFinderFilteredResponse) : StopFinderState

    data class Error(val e: Exception) : StopFinderState
    object Loading : StopFinderState
    object Initial : StopFinderState
}

class SettingsViewModel(
    private val repo: TFNSWApiRepository,
    preferences: Preferences
) : ViewModel() {
    private val logTag = "StopFinderModel"

    /** The mutable State that stores the status of the most recent request */
    var stopFinderState: StopFinderState by mutableStateOf(StopFinderState.Initial)
        private set
    var originStopId: String by mutableStateOf(preferences.getOriginId())
    var originStopName: String by mutableStateOf(preferences.getOriginName())
    var destinationStopId: String by mutableStateOf(preferences.getDestinationId())
    var destinationStopName: String by mutableStateOf(preferences.getDestinationName())
    var trainsOnly: Boolean by mutableStateOf(preferences.getTrainsOnly())


    fun getStops(search: String) {
        stopFinderState = StopFinderState.Loading
        viewModelScope.launch {
            stopFinderState = try {
                StopFinderState.Success(repo.getStops(search, trainsOnly))
            } catch (e: IOException) {
                Log.e(logTag, e.toString())
                StopFinderState.Error(e)
            } catch (e: HttpException) {
                Log.e(logTag, e.toString())
                StopFinderState.Error(e)
            }
        }
    }

    fun reset() {
        stopFinderState = StopFinderState.Initial
    }
}
