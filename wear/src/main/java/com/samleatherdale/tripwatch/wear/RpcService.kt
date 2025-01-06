package com.samleatherdale.tripwatch.wear

import android.util.Log
import androidx.lifecycle.LifecycleCoroutineScope
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.MessageClient
import com.samleatherdale.tripwatch.common.model.MessagePayload
import com.samleatherdale.tripwatch.common.model.SavedTrip
import com.samleatherdale.tripwatch.common.model.ScheduledTripSettings
import com.samleatherdale.tripwatch.common.model.WearHelloPayload
import com.samleatherdale.tripwatch.wear.util.Preferences
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class RpcService(
    private val capabilityClient: CapabilityClient,
    private val messageClient: MessageClient,
    private val preferences: Preferences,
    private val lifecycleScope: LifecycleCoroutineScope,
    parentActivityName: String,
    private val refreshPreferences: () -> Unit,
) : MessageClient.RpcService {
    private val TAG = "WearRpc[$parentActivityName]"

    fun sendCloseMessage() {
        sendMessage(
            MessagePayload.PATH_WEAR_CLOSE,
            byteArrayOf(),
            null
        )
    }

    private fun sendMessage(path: String, byteArray: ByteArray, nodeId: String?) {
        lifecycleScope.launch {
            try {
                val nodeIds = if (nodeId != null) listOf(nodeId) else {
                    capabilityClient
                        .getCapability(
                            MessagePayload.CAPABILITY_MOBILE,
                            CapabilityClient.FILTER_REACHABLE
                        )
                        .await()
                        .nodes.map { node -> node.id }
                }
                Log.d(TAG, nodeIds.toString())

                if (nodeIds.isNotEmpty()) {
                    // Send a message to all nodes in parallel
                    nodeIds.map { id ->
                        async {
                            messageClient.sendMessage(id, path, byteArray)
                                .await()
                        }
                    }.awaitAll()

                    Log.d(TAG, "Watch hello requests sent successfully")
                }
            } catch (cancellationException: CancellationException) {
                throw cancellationException
            } catch (exception: Exception) {
                Log.d(TAG, "Starting activity failed: $exception")
            }
        }
    }

    fun sendWearHello(nodeId: String?) {
        Log.d(TAG, "Sending wear hello")
        sendMessage(
            MessagePayload.PATH_WEAR_HELLO,
            getWearHelloPayload(),
            nodeId
        )
    }

    private fun getWearHelloPayload(): ByteArray {
        return Json.encodeToString(
            WearHelloPayload(
                currentTrip = preferences.getCurrentTrip(),
                savedTrips = preferences.getSavedTrips(),
                scheduledTrip = preferences.getScheduledTrip(),
                recentStops = preferences.getRecentStops()
            )
        ).toByteArray()
    }

    override fun onRequest(nodeId: String, path: String, bytes: ByteArray): Task<ByteArray> {
        val data = String(bytes)
        Log.d(TAG, path)
        if (path == MessagePayload.PATH_PHONE_PING) {
            Log.v(TAG, "Phone ping received")
        } else if (path == MessagePayload.START_ACTIVITY_PATH) {
            sendWearHello(nodeId)
        } else if (path.startsWith(MessagePayload.PATH_ADD_TRIP)
            || path.startsWith(MessagePayload.PATH_UPDATE_TRIP)
        ) {
            val trip = Json.decodeFromString<SavedTrip>(data)
            val parts = path.split("/")
            val tripId = parts.getOrNull(2)

            if (path.startsWith(MessagePayload.PATH_ADD_TRIP)) {
                preferences.addTrip(trip)
            } else {
                tripId?.let {
                    preferences.updateTrip(trip, tripId)
                } ?: run {
                    preferences.setCurrentTrip(trip)
                }
                preferences.addRecentStops(trip.stops)
            }
            refreshPreferences()
            return Tasks.forResult(getWearHelloPayload())
        } else if (path.startsWith(MessagePayload.PATH_SELECT_TRIP)
            || path.startsWith(MessagePayload.PATH_DELETE_TRIP)
        ) {
            val parts = path.split("/")
            val tripId = parts.getOrNull(2)
            val trip = preferences.getSavedTrips().firstOrNull { it.getId() == tripId }

            if (trip == null) {
                Log.e(TAG, "Unknown trip: $tripId")
            }
            trip?.let {
                if (path.startsWith(MessagePayload.PATH_SELECT_TRIP)) {
                    preferences.setCurrentTrip(trip)
                } else {
                    preferences.clearTrip(trip)
                }
            }
            refreshPreferences()
            return Tasks.forResult(getWearHelloPayload())
        } else if (path.startsWith(MessagePayload.PATH_IMPORT_TRIPS)) {
            val trips: List<SavedTrip> = Json.decodeFromString(data)
            preferences.addTrips(trips)
            refreshPreferences()
            return Tasks.forResult(getWearHelloPayload())
        } else if (path.startsWith(MessagePayload.PATH_UPDATE_SCHEDULE)) {
            val schedule: ScheduledTripSettings? = Json.decodeFromString(data)
            preferences.setScheduledTrip(schedule)
            refreshPreferences()
            return Tasks.forResult(getWearHelloPayload())
        } else {
            Log.e(TAG, "Unknown path: $path")
        }

        return Tasks.forResult(byteArrayOf())
    }
}
