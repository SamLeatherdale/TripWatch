package com.samleatherdale.trainwatch.presentation

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences

enum class PrefKey(val key: String) {
    ORIGIN_ID("originId"),
    ORIGIN_NAME("originName"),
    DESTINATION_ID("destinationId"),
    DESTINATION_NAME("destinationName"),
    TRAINS_ONLY("trainsOnly"),
    SELECTED_TRIP("selectedTrip"),
}

const val DEFAULT_ORIGIN_ID = "215020"
const val DEFAULT_ORIGIN_NAME = "Parramatta"
const val DEFAULT_DESTINATION_ID = "200060"
const val DEFAULT_DESTINATION_NAME = "Central"
const val DEFAULT_TRAINS_ONLY = true

interface PreferencesInterface {
    fun getValues(): PreferenceValues
    fun getEditor(): SharedPreferences.Editor
}

class Preferences(activity: Activity) : PreferencesInterface {
    private val prefName: String = activity.packageName
    private val sharedPref: SharedPreferences =
        activity.getSharedPreferences(prefName, Context.MODE_PRIVATE)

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

    fun reverseTrip() {
        // We commit so that we can then fetch with the stations reversed
        sharedPref.edit()
            .putString(PrefKey.ORIGIN_ID.key, this.getDestinationId())
            .putString(PrefKey.ORIGIN_NAME.key, this.getDestinationName())
            .putString(PrefKey.DESTINATION_ID.key, this.getOriginId())
            .putString(PrefKey.DESTINATION_NAME.key, this.getOriginName())
            .commit()
    }

    override fun getEditor() = sharedPref.edit()
}

data class PreferenceValues(
    val originId: String,
    val originName: String,
    val destinationId: String,
    val destinationName: String,
    val trainsOnly: Boolean
)