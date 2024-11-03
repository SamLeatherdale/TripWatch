package com.samleatherdale.tripwatch.wear.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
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
val PREF_KEY_SELECTED_TRIP = stringPreferencesKey("selected_trip")
val PREF_KEY_CACHED_TRIPS = stringPreferencesKey("cached_trips")
private val encoder = Json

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

fun notifyUpdatedServices() {
    TripListTileService.updateTiles()
    CurrentTripTileService.updateTiles()
    ComplicationTapBroadcastReceiver.updateAll()
}