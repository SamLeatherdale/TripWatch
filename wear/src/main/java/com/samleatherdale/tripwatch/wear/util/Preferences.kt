package com.samleatherdale.tripwatch.wear.util

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.content.SharedPreferences.Editor
import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.model.SavedTripPlannerJourney
import com.samleatherdale.tripwatch.common.model.ScheduledTripSettings
import com.samleatherdale.tripwatch.common.model.TransportMode
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

enum class PrefKey(val key: String) {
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

val decoder = Json

interface PreferencesInterface {
    fun getEditor(): Editor
}

class Preferences(activity: Activity) : PreferencesInterface {
    private val prefName: String = activity.packageName
    private val sharedPref: SharedPreferences =
        activity.getSharedPreferences(prefName, Context.MODE_PRIVATE)

    fun getOriginId() =
        sharedPref.getString(PrefKey.ORIGIN_ID.key, DEFAULT_ORIGIN_ID) as String

    fun getOriginName() =
        sharedPref.getString(PrefKey.ORIGIN_NAME.key, DEFAULT_ORIGIN_NAME) as String

    fun setOrigin(stop: GenericStopFinderLocation) {
        getEditor()
            .putString(PrefKey.ORIGIN_ID.key, stop.id)
            .putString(PrefKey.ORIGIN_NAME.key, stop.name)
            .resetSelectedTrip(getIsNavigation())
            .apply()
    }

    fun setDestination(stop: GenericStopFinderLocation) {
        getEditor()
            .putString(PrefKey.DESTINATION_ID.key, stop.id)
            .putString(PrefKey.DESTINATION_NAME.key, stop.name)
            .resetSelectedTrip(getIsNavigation())
            .apply()
    }

    fun getDestinationId() =
        sharedPref.getString(PrefKey.DESTINATION_ID.key, DEFAULT_DESTINATION_ID) as String

    fun getDestinationName() =
        sharedPref.getString(PrefKey.DESTINATION_NAME.key, DEFAULT_DESTINATION_NAME) as String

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
                journey.init()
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
        getEditor().putString(PrefKey.SELECTED_TRIP.key, json).apply()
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
        val recentStops = if (stops.size > MAX_RECENT_STOPS) stops.subList(0, 5) else stops
        val json = decoder.encodeToString(recentStops)
        getEditor().putString(PrefKey.RECENT_STOPS.key, json).apply()
        return recentStops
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
    fun reverseTrip() = sharedPref.edit()
        .putString(PrefKey.ORIGIN_ID.key, this.getDestinationId())
        .putString(PrefKey.ORIGIN_NAME.key, this.getDestinationName())
        .putString(PrefKey.DESTINATION_ID.key, this.getOriginId())
        .putString(PrefKey.DESTINATION_NAME.key, this.getOriginName())
        .resetSelectedTrip(getIsNavigation())
        .commit()

    override fun getEditor(): Editor = sharedPref.edit()
}

fun Editor.resetSelectedTrip(isNavigation: Boolean): Editor {
    if (!isNavigation) {
        this.putString(PrefKey.SELECTED_TRIP.key, null)
    }
    return this
}

fun Editor.setIsNavigation(isNavigation: Boolean): Editor =
    this.putBoolean(PrefKey.IS_NAVIGATION.key, isNavigation)