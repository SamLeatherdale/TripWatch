package com.samleatherdale.tripwatch.wear.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.wear.model.TripUiState
import com.samleatherdale.tripwatch.wear.ui.complication.helper.ComplicationTapBroadcastReceiver
import com.samleatherdale.tripwatch.wear.ui.tile.CurrentTripTileService
import com.samleatherdale.tripwatch.wear.ui.tile.TripListTileService
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "TripWatch")
private val encoder = Json

private val PREF_KEY_SELECTED_TRIP = stringPreferencesKey("selected_trip")
private val PREF_KEY_CACHED_TRIPS = stringPreferencesKey("cached_trips")
private val PREF_KEY_LAUNCHED_VERSION_CODE = intPreferencesKey("launched_version_code")

suspend fun DataStore<Preferences>.getSelectedTrip(): TripPlannerJourney? =
    tryParseJson<TripPlannerJourney>(this.data.map {
        it[PREF_KEY_SELECTED_TRIP]
    }.first(), "DataStore getSelectedTrip")

suspend fun DataStore<Preferences>.setSelectedTrip(trip: TripPlannerJourney?) =
    this.edit {
        it[PREF_KEY_SELECTED_TRIP] = encoder.encodeToString(trip)
    }

suspend fun DataStore<Preferences>.getCachedTrips(): TripUiState.Success? =
    tryParseJson<TripUiState.Success>(this.data.map {
        it[PREF_KEY_CACHED_TRIPS]
    }.first(), "DataStore getCachedTrips")

suspend fun DataStore<Preferences>.setCachedTrips(trips: TripUiState.Success?) =
    this.edit {
        it[PREF_KEY_CACHED_TRIPS] = encoder.encodeToString(trips)
    }

suspend fun DataStore<Preferences>.getLaunchedVersionCode(): Int? =
    this.data.map {
        it[PREF_KEY_LAUNCHED_VERSION_CODE]
    }.first()

suspend fun DataStore<Preferences>.setLaunchedVersionCode(versionCode: Int) =
    this.edit {
        it[PREF_KEY_LAUNCHED_VERSION_CODE] = versionCode
    }

suspend fun DataStore<Preferences>.clearLaunchedVersionCode() =
    this.edit {
        it.remove(PREF_KEY_LAUNCHED_VERSION_CODE)
    }

fun notifyUpdatedServices() {
    TripListTileService.updateTiles()
    CurrentTripTileService.updateTiles()
    ComplicationTapBroadcastReceiver.updateAll()
}