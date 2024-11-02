package com.samleatherdale.tripwatch.wear.ui.activity.settings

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
import com.samleatherdale.tripwatch.common.model.*
import com.samleatherdale.tripwatch.common.model.mocks.stopCentral
import com.samleatherdale.tripwatch.common.model.mocks.stopParramatta
import com.samleatherdale.tripwatch.common.network.AppContainer
import com.samleatherdale.tripwatch.wear.WearApp
import com.samleatherdale.tripwatch.wear.util.DEFAULT_DESTINATION
import com.samleatherdale.tripwatch.wear.util.DEFAULT_ORIGIN
import com.samleatherdale.tripwatch.wear.util.Preferences
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.Date

sealed interface StopFinderState {
    data class Success(
        val response: GenericStopFinderResponse,
        val isLocation: Boolean,
        val timestamp: String = Date().time.toString()
    ) : StopFinderState

    data class Error(val e: Exception) : StopFinderState
    data object Loading : StopFinderState
    data object Initial : StopFinderState
}

interface SettingsViewModelInterface {
    var stopFinderState: StopFinderState
    var currentTrip: SavedTrip
    var excludedModes: Set<String>
    var fareType: FareType
    var scheduledTrip: ScheduledTripSettings?
    var refreshInterval: Int?
    var recentStops: List<GenericStopFinderLocation>
    var savedTrips: List<SavedTrip>
    var permissionDenied: Boolean
    val checkGps: () -> Boolean
    fun addRecentStop(stop: GenericStopFinderLocation)
    fun clearRecentStops()
    fun deleteStop(stopIdx: Int)
    fun getSelectedTripId(): String {
        return currentTrip.getId()
    }

    fun selectTrip(trip: SavedTrip)
    fun addTrip()
    fun clearTrip(trip: SavedTrip)
    fun reverseTrip() {}
    fun initGetStopsByLocation() {}
    fun setScheduledTime(time: LocalTime) {
        val settings = scheduledTrip ?: ScheduledTripSettings()
        setScheduledTripSettings(settings.copy(time = time, modified = LocalDateTime.now()))
    }

    fun setScheduleDate(date: LocalDate) {
        val settings = scheduledTrip ?: ScheduledTripSettings()
        setScheduledTripSettings(settings.copy(date = date, modified = LocalDateTime.now()))
    }

    fun setScheduledTripSettings(settings: ScheduledTripSettings?) {}

    fun clearCachedTrips() {}
}

class SettingsViewModel(
    private val container: AppContainer,
    private val preferences: Preferences,
    private val multiPermissionRequest: ActivityResultLauncher<Array<String>>,
    private val checkLocationPermission: () -> Int,
    private val notifyRpcUpdate: () -> Unit,
    override val checkGps: () -> Boolean,
    private val locationProvider: FusedLocationProviderClient
) : ViewModel(),
    SettingsViewModelInterface {
    private val logTag = "StopFinderModel"

    /** The mutable State that stores the status of the most recent request */
    override var stopFinderState: StopFinderState by mutableStateOf(StopFinderState.Initial)
    override var currentTrip: SavedTrip by mutableStateOf(preferences.getCurrentTrip())
    override var excludedModes: Set<String> by mutableStateOf(preferences.getExcludedModes())
    override var fareType: FareType by mutableStateOf(preferences.getFareType())
    override var refreshInterval: Int? by mutableStateOf(preferences.getRefreshInterval())
    override var scheduledTrip: ScheduledTripSettings? by mutableStateOf(preferences.getScheduledTrip())
    override var recentStops: List<GenericStopFinderLocation> by mutableStateOf(preferences.getRecentStops())
    override var savedTrips: List<SavedTrip> by mutableStateOf(preferences.getSavedTrips())
    override var permissionDenied: Boolean by mutableStateOf(checkLocationPermission() == PermissionChecker.PERMISSION_DENIED)

    fun getStops(search: String) {
        stopFinderState = StopFinderState.Loading
        viewModelScope.launch {
            stopFinderState = try {
                StopFinderState.Success(
                    response = container.tripPlanner.getStops(search, excludedModes),
                    isLocation = false
                )
            } catch (e: IOException) {
                Log.e(logTag, e.toString())
                StopFinderState.Error(e)
            } catch (e: HttpException) {
                Log.e(logTag, e.toString())
                StopFinderState.Error(e)
            }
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
                    response = container.tripPlanner.getStopsByLocation(
                        latitude = latitude,
                        longitude = longitude,
                        excludedModes = excludedModes
                    ),
                    isLocation = true
                )
            } catch (e: IOException) {
                Log.e(logTag, e.toString())
                StopFinderState.Error(e)
            } catch (e: HttpException) {
                Log.e(logTag, e.toString())
                StopFinderState.Error(e)
            }
        }
    }

    override fun initGetStopsByLocation() {
        val permission = checkLocationPermission()
        permissionDenied = permission == PermissionChecker.PERMISSION_DENIED
        if (permission == PermissionChecker.PERMISSION_GRANTED) {
            getStopsByGps()
        } else {
            multiPermissionRequest.launch(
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
            WearApp.getInstance().openPermissionSettings()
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
                            excludedModes = excludedModes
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

    override fun reverseTrip() {
        preferences.reverseTrip()
        notifyRpcUpdate()
        refreshPreferences()
    }

    fun selectStop(
        stopType: StopSelectType,
        stopIdx: Int,
        stop: GenericStopFinderLocation
    ) {
        currentTrip = preferences.getCurrentTrip().applyStopUpdate(
            stopType,
            stopIdx,
            stop
        )
        preferences.setCurrentTrip(currentTrip)
        recentStops = preferences.addRecentStops(listOf(stop))
        clearSearchedStops()
        notifyRpcUpdate()
        refreshPreferences()
    }

    override fun deleteStop(stopIdx: Int) {
        currentTrip = preferences.getCurrentTrip().removeStop(stopIdx)
        preferences.setCurrentTrip(currentTrip)
        notifyRpcUpdate()
        refreshPreferences()
    }

    override fun addRecentStop(stop: GenericStopFinderLocation) {
        recentStops = preferences.addRecentStops(listOf(stop))
        notifyRpcUpdate()
    }

    override fun clearRecentStops() {
        recentStops = preferences.clearRecentStops()
        notifyRpcUpdate()
    }

    override fun selectTrip(trip: SavedTrip) {
        // Resort list but don't apply it immediately so items don't jump
        preferences.addTrip(trip.copy(modified = LocalDateTime.now()))
        currentTrip = trip
        preferences.setCurrentTrip(trip)
        notifyRpcUpdate()
    }

    override fun addTrip() {
        savedTrips = preferences.addTrip(currentTrip)
        notifyRpcUpdate()
    }

    override fun clearTrip(trip: SavedTrip) {
        savedTrips = preferences.clearTrip(trip)
        notifyRpcUpdate()
    }

    fun setTripMode(mode: TransportMode, on: Boolean) {
        excludedModes = preferences.setTripMode(mode, on)
    }

    fun setFare(fare: FareType) {
        fareType = fare
        preferences.setFareType(fare)
    }

    fun setRefresh(interval: Int?) {
        refreshInterval = interval
        preferences.setRefreshInterval(interval)
    }

    override fun setScheduledTripSettings(settings: ScheduledTripSettings?) {
        scheduledTrip = settings
        preferences.setScheduledTrip(settings)
    }

    fun refreshPreferences() {
        currentTrip = preferences.getCurrentTrip()
        savedTrips = preferences.getSavedTrips()
        recentStops = preferences.getRecentStops()
    }

    fun clearSearchedStops() {
        stopFinderState = StopFinderState.Initial
    }

    override fun clearCachedTrips() {
        preferences.clearCachedTrips()
    }
}

class MockSettingsViewModel(
    override var stopFinderState: StopFinderState = StopFinderState.Initial,
    override var currentTrip: SavedTrip = SavedTrip(
        stops = listOf(
            DEFAULT_ORIGIN,
            DEFAULT_DESTINATION
        )
    ),
    override var excludedModes: Set<String> = setOf(),
    override var fareType: FareType = FareType.ADULT,
    override var refreshInterval: Int? = refreshIntervals.keys.firstOrNull(),
    override var scheduledTrip: ScheduledTripSettings? = null,
    override var recentStops: List<GenericStopFinderLocation> = listOf(
        Central,
        stopParramatta,
        GenericStopFinderLocation(
            "10002",
            "Surry Hills",
            listOf(TransportMode.LIGHT_RAIL.value)
        ),
    ),
    override var savedTrips: List<SavedTrip> = listOf(SavedTrip),
    override var permissionDenied: Boolean = false,
    override var checkGps: () -> Boolean = { true }
) : SettingsViewModelInterface {
    companion object {
        val Central = stopCentral.copy(
            transportModes = listOf(TransportMode.TRAIN.value),
            isStarred = true
        )
        val SavedTrip = SavedTrip(
            stops = listOf(
                stopParramatta,
                Central,
            )
        )
    }

    override fun addRecentStop(stop: GenericStopFinderLocation) {
        TODO("Not yet implemented")
    }

    override fun clearRecentStops() {
        TODO("Not yet implemented")
    }

    override fun deleteStop(stopIdx: Int) {
        TODO("Not yet implemented")
    }

    override fun selectTrip(trip: SavedTrip) {
        TODO("Not yet implemented")
    }

    override fun addTrip() {
        TODO("Not yet implemented")
    }

    override fun clearTrip(trip: SavedTrip) {
        TODO("Not yet implemented")
    }
}