package com.samleatherdale.tripwatch.wear.util

import android.content.Context
import android.content.SharedPreferences
import android.content.SharedPreferences.Editor
import android.util.Log
import com.samleatherdale.tripwatch.common.model.*
import com.samleatherdale.tripwatch.wear.WearApp
import com.samleatherdale.tripwatch.wear.ui.complication.helper.ComplicationTapBroadcastReceiver
import com.samleatherdale.tripwatch.wear.ui.tile.CurrentTripTileService
import com.samleatherdale.tripwatch.wear.ui.tile.TripListTileService
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.DateTimeException
import java.time.LocalDateTime

enum class PrefKey(val key: String) {
    // Legacy keys
    @Deprecated("Use CURRENT_TRIP")
    ORIGIN_ID("originId"),

    @Deprecated("Use CURRENT_TRIP")
    ORIGIN_NAME("originName"),

    @Deprecated("Use CURRENT_TRIP")
    ORIGIN_STOP("originStop"),

    @Deprecated("Use CURRENT_TRIP")
    DESTINATION_ID("destinationId"),

    @Deprecated("Use CURRENT_TRIP")
    DESTINATION_NAME("destinationName"),

    @Deprecated("Use CURRENT_TRIP")
    DESTINATION_STOP("destinationStop"),

    @Deprecated("Use CURRENT_TRIP")
    STOP_LIST("stopList"),

    // Modern keys
    CURRENT_TRIP("currentTrip"),
    RECENT_STOPS("recentStops"),
    SAVED_TRIPS("savedTrips"),
    TRIP_MODES("tripModes"),
    FARE_TYPE("fareType"),
    SCHEDULED_TRIP("scheduledTrip"),
    SELECTED_TRIP("selectedTrip"),
    IS_NAVIGATION("isNavigation"),
    SCHEDULED_ALARMS("scheduledAlarms"),
    LAST_ALARM("lastAlarm"),
    LAST_EDIT_TIMESTAMP("lastEditTimestamp"),
}

private const val DEFAULT_ORIGIN_ID = "215020"
private const val DEFAULT_ORIGIN_NAME = "Parramatta"
private const val DEFAULT_DESTINATION_ID = "200060"
private const val DEFAULT_DESTINATION_NAME = "Central"
private const val DEFAULT_IS_NAVIGATION = false
private const val MAX_RECENT_STOPS = 20
val DEFAULT_ORIGIN = GenericStopFinderLocation(
    id = DEFAULT_ORIGIN_ID,
    name = DEFAULT_ORIGIN_NAME,
    transportModes = listOf(TransportMode.TRAIN.value)
)
val DEFAULT_DESTINATION = GenericStopFinderLocation(
    id = DEFAULT_DESTINATION_ID,
    name = DEFAULT_DESTINATION_NAME,
    transportModes = listOf(TransportMode.TRAIN.value)
)
private val decoder = Json

interface PreferencesInterface {
    fun getEditor(invalidate: Boolean = true): Editor
}

class Preferences : PreferencesInterface {
    private val prefName: String = WearApp.getInstance().packageName
    private val sharedPref: SharedPreferences =
        WearApp.getInstance().getSharedPreferences(prefName, Context.MODE_PRIVATE)
    private val dataStore = WearApp.getInstance().dataStore

    fun getLastEdited() = sharedPref.getString(PrefKey.LAST_EDIT_TIMESTAMP.key, "") ?: ""

    @Deprecated("Use getCurrentTrip()")
    private fun getStops(): List<GenericStopFinderLocation> {
        return tryGetJson(PrefKey.STOP_LIST, listOf())
    }

    @Deprecated("Use getCurrentTrip()")
    private fun getOrigin(): GenericStopFinderLocation {
        val stop = getStop(PrefKey.ORIGIN_STOP)
        if (stop != null) {
            return stop
        }
        val id = getOriginId()
        val name = getOriginName()
        if (!id.isNullOrBlank() && !name.isNullOrBlank()) {
            return GenericStopFinderLocation(id, name, listOf())
        }
        return DEFAULT_ORIGIN
    }

    @Deprecated("Use getCurrentTrip()")
    private fun getDestination(): GenericStopFinderLocation {
        val stop = getStop(PrefKey.DESTINATION_STOP)
        if (stop != null) {
            return stop
        }
        val id = getDestinationId()
        val name = getDestinationName()
        if (!id.isNullOrBlank() && !name.isNullOrBlank()) {
            return GenericStopFinderLocation(id, name, listOf())
        }
        return DEFAULT_DESTINATION
    }

    fun getCurrentTrip(): SavedTrip {
        val trip: SavedTrip? = tryGetJson(PrefKey.CURRENT_TRIP, null)
        if (trip != null) {
            return trip
        }
        return SavedTrip(
            stops = listOf(getOrigin()) + getStops() + listOf(getDestination())
        )
    }

    fun setCurrentTrip(trip: SavedTrip) {
        getEditor()
            .saveCurrentTrip(trip)
            .resetSelectedTrip()
            .save()
        resetSelectedTrips()
    }

    private fun getStop(key: PrefKey): GenericStopFinderLocation? = tryGetJson(key, null)

    @Deprecated("Use getCurrentTrip()")
    private fun getOriginId() = sharedPref.getString(PrefKey.ORIGIN_ID.key, null)

    @Deprecated("Use getCurrentTrip()")
    private fun getOriginName() = sharedPref.getString(PrefKey.ORIGIN_NAME.key, null)

    @Deprecated("Use getCurrentTrip()")
    private fun getDestinationId() = sharedPref.getString(PrefKey.DESTINATION_ID.key, null)

    @Deprecated("Use getCurrentTrip()")
    private fun getDestinationName() = sharedPref.getString(PrefKey.DESTINATION_NAME.key, null)

    fun getExcludedModes(): Set<String> = sharedPref.getStringSet(
        PrefKey.TRIP_MODES.key, setOf()
    ) ?: setOf()

    fun getScheduledTrip(): ScheduledTripSettings? {
        return tryGetJson(PrefKey.SCHEDULED_TRIP, null)
    }

    fun getScheduledTripIfActive(): ScheduledTripSettings? {
        val trip = getScheduledTrip()
        return if (trip.isScheduleActive()) trip else null
    }

    fun setScheduledTrip(settings: ScheduledTripSettings?) {
        val scheduleJson = decoder.encodeToString(settings)
        getEditor().putString(PrefKey.SCHEDULED_TRIP.key, scheduleJson).save()
    }

    fun getIsNavigation() = sharedPref.getBoolean(PrefKey.IS_NAVIGATION.key, DEFAULT_IS_NAVIGATION)

    fun getSelectedTrip(): SavedTripPlannerJourney? {
        return tryGetJson(PrefKey.SELECTED_TRIP, null)
    }

    fun selectTrip(savedTripPlannerJourney: SavedTripPlannerJourney?) {
        val json = decoder.encodeToString(savedTripPlannerJourney)
        getEditor(invalidate = false).putString(PrefKey.SELECTED_TRIP.key, json).save()
        // Also update in the model
        runBlocking {
            setDataStoreSelectedTripAsync(savedTripPlannerJourney?.journey)
        }
    }

    fun getAlarms(): List<AlarmSettings> {
        return tryGetJson(PrefKey.SCHEDULED_ALARMS, listOf())
    }


    fun setAlarms(alarms: List<AlarmSettings>) {
        // Clear out any alarms that have alerted and are stale
        val json = decoder.encodeToString(alarms.filterNot {
            (it.hasAlerted || !it.isActive) && it.modified.isBefore(
                LocalDateTime.now().minusMinutes(5)
            )
        })
        getEditor(invalidate = false).putString(PrefKey.SCHEDULED_ALARMS.key, json).save()
    }

    fun getLastAlarm(): AlarmSettings? {
        return tryGetJson(PrefKey.LAST_ALARM, null)
    }

    fun setLastAlarm(alarm: AlarmSettings) {
        val json = decoder.encodeToString(alarm)
        getEditor(invalidate = false).putString(PrefKey.LAST_ALARM.key, json).save()
    }

    private fun resetSelectedTrips() {
        runBlocking {
            dataStore.setSelectedTrip(null)
            dataStore.setCachedTrips(null)

            // Notify services that depend on trip list
            TripListTileService.updateTiles()
            CurrentTripTileService.updateTiles()
            ComplicationTapBroadcastReceiver.updateAll()
        }
    }

    private suspend fun setDataStoreSelectedTripAsync(journey: TripPlannerJourney?) =
        coroutineScope {
            dataStore.setSelectedTrip(journey)

            // Notify services that depend on selected trip
            TripListTileService.updateTiles()
            CurrentTripTileService.updateTiles()
            ComplicationTapBroadcastReceiver.updateAll()
        }

    fun getRecentStops(): MutableList<GenericStopFinderLocation> {
        return tryGetJson(PrefKey.RECENT_STOPS, mutableListOf())
    }

    fun addRecentStops(addStops: List<GenericStopFinderLocation>): List<GenericStopFinderLocation> {
        val indexedStops = addStops.groupBy { it.id }
        val stops =
            addStops + getRecentStops().filter { !indexedStops.containsKey(it.id) }.toMutableList()
        val recentStops = truncateStops(stops)
        val json = decoder.encodeToString(recentStops)
        getEditor(invalidate = false).putString(PrefKey.RECENT_STOPS.key, json).save()
        return recentStops
    }

    fun clearRecentStops(): List<GenericStopFinderLocation> {
        val stops = getRecentStops().filter { it.isStarred }
        val json = decoder.encodeToString(stops)
        getEditor(invalidate = false).putString(PrefKey.RECENT_STOPS.key, json).save()
        return stops
    }

    fun getSavedTrips(): List<SavedTrip> {
        val trips: List<SavedTrip>? = tryGetJson(PrefKey.SAVED_TRIPS, null)
        return trips ?: tryGetJson<List<LegacySavedTrip>>(PrefKey.SAVED_TRIPS, listOf()).map {
            it.toSavedTrip()
        }
    }

    fun addTrip(trip: SavedTrip): List<SavedTrip> {
        return addTrips(listOf(trip))
    }

    fun addTrips(newTrips: List<SavedTrip>): List<SavedTrip> {
        val trips = getSavedTrips().filter { trip ->
            // Remove any existing trips with the same ID or UUID
            newTrips.none { it.getId() == trip.getId() || (it.uuid != null && it.uuid == trip.uuid) }
        }.toMutableList()

        val allTrips = newTrips + trips
        getEditor(invalidate = false).saveTrips(allTrips).save()
        return allTrips
    }

    fun updateTrip(trip: SavedTrip, tripId: String): List<SavedTrip> {
        val trips = getSavedTrips().map {
            if (it.getId() == tripId) {
                trip
            } else {
                it
            }
        }
        getEditor(invalidate = false).saveTrips(trips).save()
        return trips
    }

    fun clearTrip(trip: SavedTrip): List<SavedTrip> {
        val trips = getSavedTrips().filter { it.getId() != trip.getId() }
        getEditor(invalidate = false).saveTrips(trips).save()
        return trips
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
        getEditor().putStringSet(PrefKey.TRIP_MODES.key, modes).save()
        return modes
    }

    fun getFareType(): FareType {
        return try {
            sharedPref.getString(PrefKey.FARE_TYPE.key, FareType.ADULT.name)
                ?.let { FareType.valueOf(it) }
                ?: FareType.ADULT
        } catch (e: IllegalArgumentException) {
            Log.e("Preferences", "Error parsing fare type: $e")
            FareType.ADULT
        }
    }

    fun setFareType(fare: FareType) {
        getEditor().putString(PrefKey.FARE_TYPE.key, fare.name).save()
    }

    // We commit so that we can then fetch with the stations reversed
    fun reverseTrip() {
        getEditor()
            .saveCurrentTrip(getCurrentTrip().reverseStops())
            .resetSelectedTrip()
            .commit()
        resetSelectedTrips()
    }

    fun setIsNavigation(nav: Boolean) {
        getEditor(invalidate = false).setIsNavigation(nav).commit()
        // Need to also notify complications
        CurrentTripTileService.updateTiles()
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

    private inline fun <reified T> tryGetJson(
        key: PrefKey,
        defaultValue: T
    ): T {
        val json = sharedPref.getString(key.key, null) ?: return defaultValue
        return tryParseJson<T>(json, "Error parsing ${key.key}\n") ?: defaultValue
    }
}

inline fun <reified T> tryParseJson(json: String?, errMessage: String = ""): T? {
    return try {
        return Json.decodeFromString(json ?: "")
    } catch (e: SerializationException) {
        Log.e("JSON Decoder", errMessage + e.toString())
        null
    } catch (e: DateTimeException) {
        Log.e("JSON Decoder", errMessage + e.toString())
        null
    }
}

private fun Editor.save(immediate: Boolean = true) {
    if (immediate) this.commit() else this.apply()
}

private fun Editor.resetSelectedTrip(): Editor =
    this.putString(PrefKey.SELECTED_TRIP.key, null)
        .setIsNavigation(false)

private fun Editor.setIsNavigation(isNavigation: Boolean): Editor =
    this.putBoolean(PrefKey.IS_NAVIGATION.key, isNavigation)

private fun Editor.saveCurrentTrip(trip: SavedTrip) =
    this.putString(PrefKey.CURRENT_TRIP.key, decoder.encodeToString(trip))

private fun Editor.saveTrips(trips: List<SavedTrip>) =
    this.putString(PrefKey.SAVED_TRIPS.key, decoder.encodeToString(trips))
