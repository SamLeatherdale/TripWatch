package com.samleatherdale.tripwatch.phone.ui.activity.main

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samleatherdale.tripwatch.common.model.GenericStopFinderResponse
import com.samleatherdale.tripwatch.common.network.TFNSWApiRepository
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.util.*

sealed interface StopFinderState {
    data class Success(
        val response: GenericStopFinderResponse,
        val timestamp: String = Date().time.toString()
    ) : StopFinderState

    data class Error(val e: Exception) : StopFinderState
    object Loading : StopFinderState
    object Initial : StopFinderState
}

interface MobileSettingsModelInterface {
    var stopFinderState: StopFinderState
    var originStopId: String
    var originStopName: String
    var destinationStopId: String
    var destinationStopName: String
}

class PhoneSettingsModel(private val repo: TFNSWApiRepository) : ViewModel(),
    MobileSettingsModelInterface {
    private val logTag = "StopFinderModel"
    override var stopFinderState: StopFinderState by mutableStateOf(StopFinderState.Initial)
    override var originStopId: String by mutableStateOf("")
    override var originStopName: String by mutableStateOf("")
    override var destinationStopId: String by mutableStateOf("")
    override var destinationStopName: String by mutableStateOf("")

    fun getStops(search: String) {
        stopFinderState = StopFinderState.Loading
        viewModelScope.launch {
            stopFinderState = try {
                StopFinderState.Success(repo.getStops(search, setOf()))
            } catch (e: IOException) {
                Log.e(logTag, e.toString())
                StopFinderState.Error(e)
            } catch (e: HttpException) {
                Log.e(logTag, e.toString())
                StopFinderState.Error(e)
            }
        }
    }
}