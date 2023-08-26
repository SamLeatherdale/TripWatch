package com.samleatherdale.tripwatch.phone.ui.activity.main

import android.Manifest
import android.util.Log
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.PermissionChecker
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.MessageEvent
import com.samleatherdale.tripwatch.common.model.*
import com.samleatherdale.tripwatch.common.network.TFNSWApiRepository
import com.samleatherdale.tripwatch.phone.PhoneApp
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import java.util.Date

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
    var payload: WearHelloPayload
    var stopFinderState: StopFinderState
    var syncsInProgress: Int
    var wearableConnected: ConnectedState
    var permissionDenied: Boolean
    val checkGps: () -> Boolean
    fun getStops(search: String)
    fun selectTrip(trip: SavedTrip)
    fun addTrip(trip: SavedTrip)
    fun updateTrip(trip: SavedTrip, id: String?)
    fun deleteTrip(trip: SavedTrip)
    fun initGetStopsByLocation() {}
}

class PhoneSettingsModel(
    private val repo: TFNSWApiRepository,
    private val sendRequest: (path: String, byteArray: ByteArray, callback: (response: ByteArray) -> Unit) -> Unit,
    private val locationPermissionRequest: ActivityResultLauncher<Array<String>>,
    private val checkLocationPermission: () -> Int,
    override val checkGps: () -> Boolean,
    private val locationProvider: FusedLocationProviderClient
) :
    ViewModel(),
    MessageClient.OnMessageReceivedListener,
    PhoneSettingsModelInterface {
    override var payload: WearHelloPayload by mutableStateOf(mockPayload)
    override var stopFinderState: StopFinderState by mutableStateOf(StopFinderState.Initial)
    override var syncsInProgress: Int by mutableIntStateOf(0)
    override var wearableConnected: ConnectedState by mutableStateOf(ConnectedState.Initial)
    override var permissionDenied: Boolean by mutableStateOf(false)

    companion object {
        const val TAG = "PhoneSettingsModel"
    }

    override fun getStops(search: String) {
        stopFinderState = StopFinderState.Loading
        viewModelScope.launch {
            stopFinderState = try {
                StopFinderState.Success(repo.getStops(search, setOf()))
            } catch (e: IOException) {
                Log.e(TAG, e.toString())
                StopFinderState.Error(e)
            } catch (e: HttpException) {
                Log.e(TAG, e.toString())
                StopFinderState.Error(e)
            }
        }
    }

    override fun onMessageReceived(messageEvent: MessageEvent) {
        val path = messageEvent.path
        Log.d("PhoneMsgRecv", path)
        when (path) {
            MessagePayload.PATH_WEAR_HELLO -> {
                tryLoadPayload(messageEvent.data)
            }

            MessagePayload.PATH_WEAR_CLOSE -> {
                wearableConnected = ConnectedState.Disconnected
            }
        }
    }

    private fun tryLoadPayload(bytes: ByteArray) {
        val data = String(bytes)
        Log.d(TAG, "Received payload\n$data")
        try {
            payload = Json.decodeFromString<WearHelloPayload>(data)
            wearableConnected = ConnectedState.Connected()
        } catch (e: IllegalArgumentException) {
            Log.e(TAG, e.toString())
            Toast(PhoneApp.getInstance())
                .apply {
                    setText("Invalid data, make sure watch app is up to date.")
                    duration = Toast.LENGTH_LONG
                }
                .show()
        }
    }

    override fun selectTrip(trip: SavedTrip) {
        sendRequest(
            "${MessagePayload.PATH_SELECT_TRIP}/${trip.getId()}",
            byteArrayOf()
        ) {
            tryLoadPayload(it)
        }
    }

    override fun addTrip(trip: SavedTrip) {
        sendRequest(
            MessagePayload.PATH_ADD_TRIP,
            Json.encodeToString(trip).toByteArray()
        ) {
            tryLoadPayload(it)
        }
    }

    override fun updateTrip(trip: SavedTrip, id: String?) {
        sendRequest(
            "${MessagePayload.PATH_UPDATE_TRIP}${if (id != null) "/$id" else ""}",
            Json.encodeToString(trip).toByteArray()
        ) {
            tryLoadPayload(it)
        }
    }

    override fun deleteTrip(trip: SavedTrip) {
        sendRequest(
            "${MessagePayload.PATH_DELETE_TRIP}/${trip.getId()}",
            byteArrayOf()
        ) {
            tryLoadPayload(it)
        }
    }

    override fun initGetStopsByLocation() {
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
            PhoneApp.getInstance().openPermissionSettings()
        }
    }

    private fun getStopsByGps() {
        stopFinderState = StopFinderState.Loading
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
                        stopFinderState =
                            StopFinderState.Error(Exception("Unable to retrieve location."))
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
            stopFinderState = try {
                StopFinderState.Success(
                    repo.getStopsByLocation(
                        latitude = latitude,
                        longitude = longitude,
                        excludedModes = excludedModes
                    )
                )
            } catch (e: IOException) {
                Log.e(TAG, e.toString())
                StopFinderState.Error(e)
            } catch (e: HttpException) {
                Log.e(TAG, e.toString())
                StopFinderState.Error(e)
            }
        }
    }
}

const val DEFAULT_ORIGIN_ID = "215020"
const val DEFAULT_ORIGIN_NAME = "Parramatta"
const val DEFAULT_DESTINATION_ID = "200060"
const val DEFAULT_DESTINATION_NAME = "Central"
val stopParramatta = GenericStopFinderLocation(
    id = DEFAULT_ORIGIN_ID,
    name = DEFAULT_ORIGIN_NAME,
    transportModes = listOf(TransportMode.TRAIN.value, TransportMode.BUS.value)
)
val stopStrathfield = GenericStopFinderLocation(
    id = "200010",
    name = "Strathfield",
    transportModes = listOf(TransportMode.BUS.value)
)
val stopCentral = GenericStopFinderLocation(
    id = DEFAULT_DESTINATION_ID,
    name = DEFAULT_DESTINATION_NAME,
    transportModes = listOf(
        TransportMode.LIGHT_RAIL.value
    )
)
val stopHaymarket = GenericStopFinderLocation(
    id = "200011",
    name = "Haymarket",
    transportModes = listOf(
        TransportMode.LIGHT_RAIL.value
    )
)
val mockPayload = WearHelloPayload(
    currentTrip = SavedTrip(
        origin = stopParramatta,
        destination = stopCentral,
        stops = listOf(
            stopStrathfield
        )
    ),
    savedTrips = listOf(
        SavedTrip(
            origin = stopParramatta,
            destination = stopCentral.copy(
                transportModes = listOf()
            ),
            stops = listOf()
        ),
    ),
    recentStops = listOf(stopParramatta, stopStrathfield, stopCentral)
)

class MockPhoneSettingsModel(
    override var payload: WearHelloPayload = mockPayload,
    override var stopFinderState: StopFinderState = StopFinderState.Initial,
    override var wearableConnected: ConnectedState = ConnectedState.Initial,
    override var syncsInProgress: Int = 0,
    override var permissionDenied: Boolean = false,
    override val checkGps: () -> Boolean = { true },
) : PhoneSettingsModelInterface {
    override fun getStops(search: String) {
        TODO("Not yet implemented")
    }

    override fun selectTrip(trip: SavedTrip) {
        TODO("Not yet implemented")
    }

    override fun addTrip(trip: SavedTrip) {
        TODO("Not yet implemented")
    }

    override fun updateTrip(trip: SavedTrip, id: String?) {
        TODO("Not yet implemented")
    }

    override fun deleteTrip(trip: SavedTrip) {
        TODO("Not yet implemented")
    }

}