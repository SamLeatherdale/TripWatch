package com.samleatherdale.tripwatch.phone.ui.activity.main

import android.Manifest
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.PermissionChecker
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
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
    var fromStopFinderState: StopFinderState
    var toStopFinderState: StopFinderState
    var fromExpanded: Boolean
    var toExpanded: Boolean
    var originStopId: String
    var originStopName: String
    var destinationStopId: String
    var destinationStopName: String
    var syncsInProgress: Int
    var wearableConnected: ConnectedState
    var permissionDenied: Boolean
    val checkGps: () -> Boolean
    fun getStops(from: Boolean, search: String)
    fun selectOrigin(stop: GenericStopFinderLocation)
    fun selectDestination(stop: GenericStopFinderLocation)
    fun reverseStops()
    fun initGetStopsByLocation(from: Boolean) {}
}

class PhoneSettingsModel(
    private val repo: TFNSWApiRepository,
    private val sendRequest: (path: String, byteArray: ByteArray) -> Unit,
    private val locationPermissionRequest: ActivityResultLauncher<Array<String>>,
    private val checkLocationPermission: () -> Int,
    private val openAppSettings: () -> Unit,
    override val checkGps: () -> Boolean,
    private val locationProvider: FusedLocationProviderClient
) :
    ViewModel(),
    MessageClient.OnMessageReceivedListener,
    PhoneSettingsModelInterface {
    private val logTag = "StopFinderModel"
    private var shouldFetchFromState: Boolean = false
    override var fromStopFinderState: StopFinderState by mutableStateOf(StopFinderState.Initial)
    override var toStopFinderState: StopFinderState by mutableStateOf(StopFinderState.Initial)
    override var fromExpanded: Boolean by mutableStateOf(false)
    override var toExpanded: Boolean by mutableStateOf(false)
    override var originStopId: String by mutableStateOf("")
    override var originStopName: String by mutableStateOf("")
    override var destinationStopId: String by mutableStateOf("")
    override var destinationStopName: String by mutableStateOf("")
    override var syncsInProgress: Int by mutableStateOf(0)
    override var wearableConnected: ConnectedState by mutableStateOf(ConnectedState.Initial)
    override var permissionDenied: Boolean by mutableStateOf(false)

    private fun setStopFinderState(state: StopFinderState, from: Boolean, expand: Boolean? = null) {
        if (from) {
            fromStopFinderState = state
            if (expand != null) {
                fromExpanded = expand
            }
        } else {
            toStopFinderState = state
            if (expand != null) {
                toExpanded = expand
            }
        }
    }

    override fun getStops(from: Boolean, search: String) {
        setStopFinderState(state = StopFinderState.Loading, from = from)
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
            setStopFinderState(state = result, from = from)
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

    override fun initGetStopsByLocation(from: Boolean) {
        shouldFetchFromState = from
        val permission = checkLocationPermission()
        permissionDenied = permission == PermissionChecker.PERMISSION_DENIED
        if (permission == PermissionChecker.PERMISSION_GRANTED) {
            getStopsByGps()
        } else {
            locationPermissionRequest.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    fun permissionResult(allowed: Boolean) {
        permissionDenied = !allowed
        if (allowed) {
            getStopsByGps()
        } else if (checkLocationPermission() == PermissionChecker.PERMISSION_DENIED_APP_OP) {
            openAppSettings()
        }
    }

    private fun getStopsByGps() {
        setStopFinderState(StopFinderState.Loading, shouldFetchFromState)
        try {
            locationProvider.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener { location ->
                    if (location != null) {
                        Log.i("LocationPermission", "Successfully retrieved location")
                        getStopsByLocation(
                            latitude = location.latitude.toString(),
                            longitude = location.longitude.toString(),
                            excludedModes = setOf()
                        )
                    } else {
                        setStopFinderState(
                            StopFinderState.Error(Exception("Unable to retrieve location.")),
                            shouldFetchFromState
                        )
                    }
                }
        } catch (e: SecurityException) {
            // This shouldn't happen as we check for permissions above
            Log.e(
                "LocationPermission",
                e.message ?: "Attempted to access location without permission"
            )
        }
    }

    private fun getStopsByLocation(
        latitude: String,
        longitude: String,
        excludedModes: Set<String>
    ) {
        viewModelScope.launch {
            val state = try {
                StopFinderState.Success(
                    repo.getStopsByLocation(
                        latitude = latitude,
                        longitude = longitude,
                        excludedModes = excludedModes
                    )
                )
            } catch (e: IOException) {
                Log.e(logTag, e.toString())
                StopFinderState.Error(e)
            } catch (e: HttpException) {
                Log.e(logTag, e.toString())
                StopFinderState.Error(e)
            }
            setStopFinderState(state, shouldFetchFromState, true)
        }
    }
}

const val DEFAULT_ORIGIN_ID = "215020"
const val DEFAULT_ORIGIN_NAME = "Parramatta"
const val DEFAULT_DESTINATION_ID = "200060"
const val DEFAULT_DESTINATION_NAME = "Central"

class MockPhoneSettingsModel(
    override var fromStopFinderState: StopFinderState = StopFinderState.Initial,
    override var toStopFinderState: StopFinderState = StopFinderState.Initial,
    override var fromExpanded: Boolean = false,
    override var toExpanded: Boolean = false,
    override var originStopId: String = DEFAULT_ORIGIN_ID,
    override var originStopName: String = DEFAULT_ORIGIN_NAME,
    override var destinationStopId: String = DEFAULT_DESTINATION_ID,
    override var destinationStopName: String = DEFAULT_DESTINATION_NAME,
    override var wearableConnected: ConnectedState = ConnectedState.Initial,
    override var syncsInProgress: Int = 0,
    override var permissionDenied: Boolean = false,
    override val checkGps: () -> Boolean = { true },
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