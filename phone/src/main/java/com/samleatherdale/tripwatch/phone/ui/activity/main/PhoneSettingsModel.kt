package com.samleatherdale.tripwatch.phone.ui.activity.main

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.MessageEvent
import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.model.GenericStopFinderResponse
import com.samleatherdale.tripwatch.common.model.MessagePayload
import com.samleatherdale.tripwatch.common.model.WearHelloPayload
import com.samleatherdale.tripwatch.common.network.TFNSWApiRepository
import kotlinx.coroutines.launch
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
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

sealed interface ConnectedState {
    object Initial : ConnectedState
    data class Connected(val timestamp: String = Date().toString()) : ConnectedState
    object Disconnected : ConnectedState
}

interface PhoneSettingsModelInterface {
    var fromState: StopFinderState
    var toState: StopFinderState
    var originStopId: String
    var originStopName: String
    var destinationStopId: String
    var destinationStopName: String
    var syncsInProgress: Int
    var wearableConnected: ConnectedState
    fun getStops(from: Boolean, search: String)
    fun selectOrigin(stop: GenericStopFinderLocation)
    fun selectDestination(stop: GenericStopFinderLocation)
    fun reverseStops()
}

class PhoneSettingsModel(
    private val repo: TFNSWApiRepository,
    private val sendRequest: (path: String, byteArray: ByteArray) -> Unit
) :
    ViewModel(),
    MessageClient.OnMessageReceivedListener,
    PhoneSettingsModelInterface {
    private val logTag = "StopFinderModel"
    override var fromState: StopFinderState by mutableStateOf(StopFinderState.Initial)
    override var toState: StopFinderState by mutableStateOf(StopFinderState.Initial)
    override var originStopId: String by mutableStateOf("")
    override var originStopName: String by mutableStateOf("")
    override var destinationStopId: String by mutableStateOf("")
    override var destinationStopName: String by mutableStateOf("")
    override var syncsInProgress: Int by mutableStateOf(0)
    override var wearableConnected: ConnectedState by mutableStateOf(ConnectedState.Initial)

    override fun getStops(from: Boolean, search: String) {
        if (from) {
            fromState = StopFinderState.Loading
        } else {
            toState = StopFinderState.Loading
        }
        viewModelScope.launch {
            val result = try {
                StopFinderState.Success(repo.getStops(search, setOf()))
            } catch (e: IOException) {
                Log.e(logTag, e.toString())
                StopFinderState.Error(e)
            } catch (e: HttpException) {
                Log.e(logTag, e.toString())
                StopFinderState.Error(e)
            }
            if (from) {
                fromState = result
            } else {
                toState = result
            }
        }
    }

    override fun onMessageReceived(messageEvent: MessageEvent) {
        val data = String(messageEvent.data)
        val path = messageEvent.path
        Log.d("PhoneMsgRecv", path)
        when (path) {
            MessagePayload.PATH_WEAR_HELLO -> {
                val payload = Json.decodeFromString<WearHelloPayload>(data)
                originStopName = payload.originName
                destinationStopName = payload.destinationName
                wearableConnected = ConnectedState.Connected()
            }
            MessagePayload.PATH_WEAR_CLOSE -> {
                wearableConnected = ConnectedState.Disconnected
            }
        }
    }

    override fun selectOrigin(stop: GenericStopFinderLocation) {
        sendRequest(
            MessagePayload.PATH_SET_ORIGIN,
            Json.encodeToString(stop).toByteArray()
        )
        originStopName = stop.name
        originStopId = stop.id
    }

    override fun selectDestination(stop: GenericStopFinderLocation) {
        sendRequest(
            MessagePayload.PATH_SET_DESTINATION,
            Json.encodeToString(stop).toByteArray()
        )
        destinationStopId = stop.id
        destinationStopName = stop.name
    }

    override fun reverseStops() {
        sendRequest(
            MessagePayload.PATH_REVERSE_STOPS,
            byteArrayOf()
        )
        val tempId = originStopId
        val tempName = originStopName
        originStopId = destinationStopId
        originStopName = destinationStopName
        destinationStopId = tempId
        destinationStopName = tempName
    }
}

const val DEFAULT_ORIGIN_ID = "215020"
const val DEFAULT_ORIGIN_NAME = "Parramatta"
const val DEFAULT_DESTINATION_ID = "200060"
const val DEFAULT_DESTINATION_NAME = "Central"

class MockPhoneSettingsModel(
    override var fromState: StopFinderState = StopFinderState.Initial,
    override var toState: StopFinderState = StopFinderState.Initial,
    override var originStopId: String = DEFAULT_ORIGIN_ID,
    override var originStopName: String = DEFAULT_ORIGIN_NAME,
    override var destinationStopId: String = DEFAULT_DESTINATION_ID,
    override var destinationStopName: String = DEFAULT_DESTINATION_NAME,
    override var wearableConnected: ConnectedState = ConnectedState.Initial,
    override var syncsInProgress: Int = 0
) : PhoneSettingsModelInterface {
    override fun getStops(from: Boolean, search: String) {
        TODO("Not yet implemented")
    }

    override fun selectOrigin(stop: GenericStopFinderLocation) {
        TODO("Not yet implemented")
    }

    override fun selectDestination(stop: GenericStopFinderLocation) {
        TODO("Not yet implemented")
    }

    override fun reverseStops() {
        TODO("Not yet implemented")
    }
}