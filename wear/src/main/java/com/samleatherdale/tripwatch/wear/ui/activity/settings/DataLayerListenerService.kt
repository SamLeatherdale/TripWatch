package com.samleatherdale.tripwatch.wear.ui.activity.settings

import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.WearableListenerService
import com.samleatherdale.tripwatch.common.model.HandshakeProtocol
import com.samleatherdale.tripwatch.common.model.MessagePayload
import com.samleatherdale.tripwatch.common.model.SavedTrip
import com.samleatherdale.tripwatch.common.model.ScheduledTripSettings
import com.samleatherdale.tripwatch.common.model.WearHelloPayload
import com.samleatherdale.tripwatch.wear.BackgroundRefreshWorker
import com.samleatherdale.tripwatch.wear.BuildConfig
import com.samleatherdale.tripwatch.wear.util.Preferences
import kotlinx.serialization.encodeToString
import com.samleatherdale.tripwatch.common.util.AppJson
import kotlinx.serialization.json.Json

class DataLayerListenerService : WearableListenerService() {
    private val preferences by lazy { Preferences() }

    companion object {
        private const val TAG = "DataLayerListenerService"

        fun getWearHelloPayload(preferences: Preferences): ByteArray {
            return Json.encodeToString(
                WearHelloPayload(
                    currentTrip = preferences.getCurrentTrip(),
                    savedTrips = preferences.getSavedTrips(),
                    scheduledTrip = preferences.getScheduledTrip(),
                    recentStops = preferences.getRecentStops(),
                    protocolVersion = HandshakeProtocol.CURRENT_PROTOCOL_VERSION,
                    minPhoneProtocolVersion = HandshakeProtocol.MIN_PHONE_PROTOCOL_VERSION,
                    wearVersionCode = BuildConfig.VERSION_CODE,
                    wearVersionName = BuildConfig.VERSION_NAME,
                )
            ).toByteArray()
        }
    }

    override fun onRequest(nodeId: String, path: String, message: ByteArray): Task<ByteArray> {
        super.onRequest(nodeId, path, message)
        val data = String(message)

        Log.v(TAG, "Received $path")
        if (path == MessagePayload.PhonePing.path) {
            return Tasks.forResult(byteArrayOf())
        } else if (path == MessagePayload.PhoneHello.path) {
            // Default to sending the hello payload
        } else if (path.startsWith(MessagePayload.AddTrip.path)
            || path.startsWith(MessagePayload.UpdateTrip.path)
        ) {
            val trip = AppJson.decodeFromString<SavedTrip>(data)
            val parts = path.split("/")
            val tripId = parts.getOrNull(2)

            if (path.startsWith(MessagePayload.AddTrip.path)) {
                preferences.addTrip(trip)
            } else {
                tripId?.let {
                    preferences.updateTrip(trip, tripId)
                } ?: run {
                    preferences.setCurrentTrip(trip)
                }
                preferences.addRecentStops(trip.stops)
            }
        } else if (path.startsWith(MessagePayload.SelectTrip.path)
            || path.startsWith(MessagePayload.DeleteTrip.path)
        ) {
            val parts = path.split("/")
            val tripId = parts.getOrNull(2)
            val trip = preferences.getSavedTrips().firstOrNull { it.getId() == tripId }

            if (trip == null) {
                Log.e(TAG, "Unknown trip: $tripId")
            }
            trip?.let {
                if (path.startsWith(MessagePayload.SelectTrip.path)) {
                    preferences.setCurrentTrip(trip)
                } else {
                    preferences.clearTrip(trip)
                }
            }
        } else if (path.startsWith(MessagePayload.ImportTrips.path)) {
            val trips: List<SavedTrip> = AppJson.decodeFromString(data)
            preferences.addTrips(trips)
        } else if (path.startsWith(MessagePayload.UpdateSchedule.path)) {
            val schedule: ScheduledTripSettings? = AppJson.decodeFromString(data)
            preferences.setScheduledTrip(schedule)
        } else {
            Log.w(DataLayerListenerService::class.toString(), "Unknown path $path")
            return Tasks.forResult(byteArrayOf())
        }

        if (MessagePayload.findPath(path)?.requiresRefresh == true) {
            BackgroundRefreshWorker.scheduleImmediate()
        }
        return Tasks.forResult(getWearHelloPayload())
    }

    private fun getWearHelloPayload(): ByteArray {
        return getWearHelloPayload(preferences)
    }
}
