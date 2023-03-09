package com.samleatherdale.tripwatch.wear.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.wear.ui.activity.main.JourneyDetails
import com.samleatherdale.tripwatch.wear.ui.activity.main.TripUiState
import com.samleatherdale.tripwatch.wear.ui.activity.main.getJourneyDetails
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "TripWatch")
val PREF_KEY_SELECTED_TRIP = stringPreferencesKey("selected_trip")
val PREF_KEY_CACHED_TRIPS = stringPreferencesKey("cached_trips")
private val encoder = Json

suspend fun DataStore<Preferences>.getSelectedTrip(): TripPlannerJourney? =
    tryParse<TripPlannerJourney>(this.data.map {
        it[PREF_KEY_SELECTED_TRIP]
    }.first())

suspend fun DataStore<Preferences>.setSelectedTrip(trip: TripPlannerJourney?) =
    this.edit {
        it[PREF_KEY_SELECTED_TRIP] = encoder.encodeToString(trip)
    }

suspend fun DataStore<Preferences>.getCachedTrips(): TripUiState.Success? =
    tryParse<TripUiState.Success>(this.data.map {
        it[PREF_KEY_CACHED_TRIPS]
    }.first())

suspend fun DataStore<Preferences>.setCachedTrips(trips: TripUiState.Success?) =
    this.edit {
        it[PREF_KEY_CACHED_TRIPS] = encoder.encodeToString(trips)
    }

suspend fun DataStore<Preferences>.getCurrentTrip(): TripPlannerJourney? {
    val selectedTrip = getSelectedTrip()
    if (selectedTrip != null) {
        if (Preferences().getIsNavigation() || selectedTrip.isDepartureInFuture()) {
            return selectedTrip
        }
    }
    val cachedTrips = getCachedTrips()?.journeys ?: listOf()
    return cachedTrips.firstOrNull { it.isDepartureInFuture() }
}

suspend fun DataStore<Preferences>.getCurrentTripDetails(): JourneyDetails? {
    val trip = getCurrentTrip()
    return trip?.let {
        getJourneyDetails(
            trip,
            Preferences().getIsNavigation()
        )
    }
}