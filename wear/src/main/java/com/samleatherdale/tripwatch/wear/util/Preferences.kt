package com.samleatherdale.tripwatch.wear.util

import android.content.Context
import android.content.SharedPreferences
import android.content.SharedPreferences.Editor
import android.util.Log
import com.samleatherdale.tripwatch.common.model.*
import com.samleatherdale.tripwatch.wear.App
import com.samleatherdale.tripwatch.wear.ui.complication.helper.ComplicationTapBroadcastReceiver
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDateTime

enum class PrefKey(val key: String) {
    LAST_EDIT_TIMESTAMP("lastEditTimestamp"),
    ORIGIN_ID("originId"),
    ORIGIN_NAME("originName"),
    DESTINATION_ID("destinationId"),
    DESTINATION_NAME("destinationName"),
    RECENT_STOPS("recentStops"),
    TRIP_MODES("tripModes"),
    SCHEDULED_TRIP("scheduledTrip"),
    SELECTED_TRIP("selectedTrip"),
    IS_NAVIGATION("isNavigation"),
}

const val DEFAULT_ORIGIN_ID = "215020"
const val DEFAULT_ORIGIN_NAME = "Parramatta"
const val DEFAULT_DESTINATION_ID = "200060"
const val DEFAULT_DESTINATION_NAME = "Central"
const val DEFAULT_IS_NAVIGATION = false
const val MAX_RECENT_STOPS = 20

private val decoder = Json

interface PreferencesInterface {
    fun getEditor(invalidate: Boolean = true): Editor
}

class Preferences : PreferencesInterface {
    private val prefName: String = App.getInstance().packageName
    private val sharedPref: SharedPreferences =
        App.getInstance().getSharedPreferences(prefName, Context.MODE_PRIVATE)
    private val dataStore = App.getInstance().dataStore

    fun getLastEdited() = sharedPref.getString(PrefKey.LAST_EDIT_TIMESTAMP.key, "") ?: ""

    fun getOriginId() =
        sharedPref.getString(PrefKey.ORIGIN_ID.key, DEFAULT_ORIGIN_ID) ?: DEFAULT_ORIGIN_ID

    fun getOriginName() =
        sharedPref.getString(PrefKey.ORIGIN_NAME.key, DEFAULT_ORIGIN_NAME) ?: DEFAULT_ORIGIN_NAME

    fun setOrigin(stop: GenericStopFinderLocation) {
        getEditor()
            .putString(PrefKey.ORIGIN_ID.key, stop.id)
            .putString(PrefKey.ORIGIN_NAME.key, stop.name)
            .resetSelectedTrip()
            .apply()
        resetSelectedTrips()
    }

    fun setDestination(stop: GenericStopFinderLocation) {
        getEditor()
            .putString(PrefKey.DESTINATION_ID.key, stop.id)
            .putString(PrefKey.DESTINATION_NAME.key, stop.name)
            .resetSelectedTrip()
            .apply()
        resetSelectedTrips()
    }

    fun getDestinationId() =
        sharedPref.getString(PrefKey.DESTINATION_ID.key, DEFAULT_DESTINATION_ID)
            ?: DEFAULT_DESTINATION_ID

    fun getDestinationName() =
        sharedPref.getString(PrefKey.DESTINATION_NAME.key, DEFAULT_DESTINATION_NAME)
            ?: DEFAULT_DESTINATION_NAME

    fun getExcludedModes(): Set<String> = sharedPref.getStringSet(
        PrefKey.TRIP_MODES.key, setOf()
    ) ?: setOf()

    fun getScheduledTrip(): ScheduledTripSettings? {
        val scheduleJson = sharedPref.getString(PrefKey.SCHEDULED_TRIP.key, null)
        return if (!scheduleJson.isNullOrEmpty()) try {
            decoder.decodeFromString(scheduleJson)
        } catch (e: SerializationException) {
            null
        } else null
    }

    fun getScheduledTripIfActive(): ScheduledTripSettings? {
        val trip = getScheduledTrip()
        return if (trip?.isActive == true) trip else null
    }

    fun setScheduledTrip(settings: ScheduledTripSettings?) {
        val scheduleJson = decoder.encodeToString(settings)
        getEditor().putString(PrefKey.SCHEDULED_TRIP.key, scheduleJson).apply()
    }

    fun getIsNavigation() = sharedPref.getBoolean(PrefKey.IS_NAVIGATION.key, DEFAULT_IS_NAVIGATION)

    fun getSelectedTrip(): SavedTripPlannerJourney? {
        val json = sharedPref.getString(PrefKey.SELECTED_TRIP.key, null)
        return if (json != null) {
            try {
                val journey: SavedTripPlannerJourney = decoder.decodeFromString(json)
                journey
            } catch (e: SerializationException) {
                // We've changed the format, so need to clear
                null
            }
        } else {
            null
        }
    }

    fun selectTrip(savedTripPlannerJourney: SavedTripPlannerJourney?) {
        val json = decoder.encodeToString(savedTripPlannerJourney)
        getEditor(invalidate = false).putString(PrefKey.SELECTED_TRIP.key, json).apply()
        // Also update in the model
        runBlocking {
            setDataStoreSelectedTripAsync(savedTripPlannerJourney?.journey)
        }
        ComplicationTapBroadcastReceiver.updateAll()
    }

    private fun resetSelectedTrips() {
        runBlocking {
            dataStore.setSelectedTrip(null)
            dataStore.setCachedTrips(null)
            ComplicationTapBroadcastReceiver.updateAll()
        }
    }

    private suspend fun setDataStoreSelectedTripAsync(journey: TripPlannerJourney?) =
        coroutineScope {
            dataStore.setSelectedTrip(journey)
            ComplicationTapBroadcastReceiver.updateAll()
        }

    fun getRecentStops(): MutableList<GenericStopFinderLocation> {
        val json = sharedPref.getString(PrefKey.RECENT_STOPS.key, "[]") ?: "[]"
        return try {
            decoder.decodeFromString(json)
        } catch (e: SerializationException) {
            mutableListOf()
        }
    }

    fun addRecentStop(stop: GenericStopFinderLocation): List<GenericStopFinderLocation> {
        val stops = getRecentStops().filter { it.id != stop.id }.toMutableList()
        stops.add(0, stop)
        val recentStops = truncateStops(stops)
        val json = decoder.encodeToString(recentStops)
        getEditor(invalidate = false).putString(PrefKey.RECENT_STOPS.key, json).apply()
        return recentStops
    }

    fun clearRecentStops(): List<GenericStopFinderLocation> {
        val stops = getRecentStops().filter { it.isStarred }
        val json = decoder.encodeToString(stops)
        getEditor(invalidate = false).putString(PrefKey.RECENT_STOPS.key, json).apply()
        return stops
    }

    private fun truncateStops(stops: List<GenericStopFinderLocation>): List<GenericStopFinderLocation> {
        var count = 0
        return stops.filter {
            if (it.isStarred) {
                true
            } else (++count <= MAX_RECENT_STOPS)
        }
    }

    fun setTripMode(mode: TransportMode, on: Boolean): Set<String> {
        val modes = getExcludedModes().toMutableSet()
        if (on) {
            modes.remove(mode.value.toString())
        } else {
            modes.add(mode.value.toString())
        }
        getEditor().putStringSet(PrefKey.TRIP_MODES.key, modes).apply()
        return modes
    }

    // We commit so that we can then fetch with the stations reversed
    fun reverseTrip() {
        getEditor()
            .putString(PrefKey.ORIGIN_ID.key, this.getDestinationId())
            .putString(PrefKey.ORIGIN_NAME.key, this.getDestinationName())
            .putString(PrefKey.DESTINATION_ID.key, this.getOriginId())
            .putString(PrefKey.DESTINATION_NAME.key, this.getOriginName())
            .resetSelectedTrip()
            .commit()
        resetSelectedTrips()
    }

    fun setIsNavigation(nav: Boolean) {
        getEditor(invalidate = false).setIsNavigation(nav).commit()
        // Need to also notify complications
        ComplicationTapBroadcastReceiver.updateAll()
    }


    override fun getEditor(invalidate: Boolean): Editor {
        val editor = sharedPref.edit()
        if (invalidate) {
            editor.putString(
                PrefKey.LAST_EDIT_TIMESTAMP.key, LocalDateTime.now().toString()
            )
        }
        return editor
    }
}

inline fun <reified T> tryParse(json: String?): T? {
    return try {
        return Json.decodeFromString(json ?: "")
    } catch (e: SerializationException) {
        Log.e("JSON Decoder", e.toString())
        null
    }
}

private fun Editor.resetSelectedTrip(): Editor =
    this.putString(PrefKey.SELECTED_TRIP.key, null)
        .setIsNavigation(false)

private fun Editor.setIsNavigation(isNavigation: Boolean): Editor =
    this.putBoolean(PrefKey.IS_NAVIGATION.key, isNavigation)