package com.samleatherdale.trainwatch.presentation.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samleatherdale.trainwatch.model.StopFinderLocation
import com.samleatherdale.trainwatch.network.TFNSWApiRepository
import com.samleatherdale.trainwatch.presentation.*
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class StopFinderFilteredResponse(
    val locations: List<StopFinderLocation>,
    val initialLength: Int,
)

sealed interface StopFinderState {
    data class Success(val response: StopFinderFilteredResponse) : StopFinderState

    data class Error(val e: Exception) : StopFinderState
    object Loading : StopFinderState
    object Initial : StopFinderState
}

interface SettingsViewModelInterface {
    var stopFinderState: StopFinderState
    var originStopId: String
    var originStopName: String
    var destinationStopId: String
    var destinationStopName: String
    var trainsOnly: Boolean
}

class SettingsViewModel(
    private val repo: TFNSWApiRepository,
    preferences: Preferences
) : ViewModel(), SettingsViewModelInterface {
    private val logTag = "StopFinderModel"

    /** The mutable State that stores the status of the most recent request */
    override var stopFinderState: StopFinderState by mutableStateOf(StopFinderState.Initial)
    override var originStopId: String by mutableStateOf(preferences.getOriginId())
    override var originStopName: String by mutableStateOf(preferences.getOriginName())
    override var destinationStopId: String by mutableStateOf(preferences.getDestinationId())
    override var destinationStopName: String by mutableStateOf(preferences.getDestinationName())
    override var trainsOnly: Boolean by mutableStateOf(preferences.getTrainsOnly())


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

class MockSettingsViewModel(private val state: StopFinderState = StopFinderState.Initial): SettingsViewModelInterface {
    override var stopFinderState: StopFinderState
        get() = state
        set(value) {}
    override var originStopId: String
        get() = DEFAULT_ORIGIN_ID
        set(value) {}
    override var originStopName: String
        get() = DEFAULT_ORIGIN_NAME
        set(value) {}
    override var destinationStopId: String
        get() = DEFAULT_DESTINATION_ID
        set(value) {}
    override var destinationStopName: String
        get() = DEFAULT_DESTINATION_NAME
        set(value) {}
    override var trainsOnly: Boolean
        get() = true
        set(value) {}
}