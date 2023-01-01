package com.samleatherdale.trainwatch.presentation

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import com.samleatherdale.trainwatch.model.GenericStopFinderLocation
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

enum class PrefKey(val key: String) {
    ORIGIN_ID("originId"),
    ORIGIN_NAME("originName"),
    DESTINATION_ID("destinationId"),
    DESTINATION_NAME("destinationName"),
    TRAINS_ONLY("trainsOnly"),
    SELECTED_TRIP("selectedTrip"),
    RECENT_STOPS("recentStops"),
}

const val DEFAULT_ORIGIN_ID = "215020"
const val DEFAULT_ORIGIN_NAME = "Parramatta"
const val DEFAULT_DESTINATION_ID = "200060"
const val DEFAULT_DESTINATION_NAME = "Central"
const val DEFAULT_TRAINS_ONLY = true
const val MAX_RECENT_STOPS = 8

interface PreferencesInterface {
    fun getValues(): PreferenceValues
    fun getEditor(): SharedPreferences.Editor
}


class Preferences(activity: Activity) : PreferencesInterface {
    private val prefName: String = activity.packageName
    private val sharedPref: SharedPreferences =
        activity.getSharedPreferences(prefName, Context.MODE_PRIVATE)
    private val decoder = Json

    override fun getValues(): PreferenceValues {
        return PreferenceValues(
            originId = getOriginId(),
            originName = getOriginName(),
            destinationId = getDestinationId(),
            destinationName = getDestinationName(),
            trainsOnly = getTrainsOnly()
        )
    }

    fun getOriginId() =
        sharedPref.getString(PrefKey.ORIGIN_ID.key, DEFAULT_ORIGIN_ID) as String

    fun getOriginName() =
        sharedPref.getString(PrefKey.ORIGIN_NAME.key, DEFAULT_ORIGIN_NAME) as String

    fun getDestinationId() =
        sharedPref.getString(PrefKey.DESTINATION_ID.key, DEFAULT_DESTINATION_ID) as String

    fun getDestinationName() =
        sharedPref.getString(PrefKey.DESTINATION_NAME.key, DEFAULT_DESTINATION_NAME) as String

    fun getTrainsOnly() = sharedPref.getBoolean(PrefKey.TRAINS_ONLY.key, DEFAULT_TRAINS_ONLY)

    fun getSelectedTrip() = sharedPref.getString(PrefKey.SELECTED_TRIP.key, null)

    fun getRecentStops(): MutableList<GenericStopFinderLocation> {
        val json = sharedPref.getString(PrefKey.RECENT_STOPS.key, "[]") ?: "[]"
        return decoder.decodeFromString(json)
    }

    fun addRecentStop(stop: GenericStopFinderLocation): List<GenericStopFinderLocation> {
        val stops = getRecentStops().filter { it.id != stop.id }.toMutableList()
        stops.add(0, stop)
        val recentStops = if (stops.size > MAX_RECENT_STOPS) stops.subList(0, 5) else stops
        val json = decoder.encodeToString(recentStops)
        getEditor().putString(PrefKey.RECENT_STOPS.key, json).apply()
        return recentStops
    }

    // We commit so that we can then fetch with the stations reversed
    fun reverseTrip() = sharedPref.edit()
        .putString(PrefKey.ORIGIN_ID.key, this.getDestinationId())
        .putString(PrefKey.ORIGIN_NAME.key, this.getDestinationName())
        .putString(PrefKey.DESTINATION_ID.key, this.getOriginId())
        .putString(PrefKey.DESTINATION_NAME.key, this.getOriginName())
        .commit()

    override fun getEditor() = sharedPref.edit()
}

data class PreferenceValues(
    val originId: String,
    val originName: String,
    val destinationId: String,
    val destinationName: String,
    val trainsOnly: Boolean
)