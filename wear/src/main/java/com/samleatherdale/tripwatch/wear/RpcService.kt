package com.samleatherdale.tripwatch.wear

import android.util.Log
import androidx.lifecycle.LifecycleCoroutineScope
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.MessageClient
import com.samleatherdale.tripwatch.common.model.MessagePayload
import com.samleatherdale.tripwatch.wear.ui.activity.settings.DataLayerListenerService
import com.samleatherdale.tripwatch.wear.util.Preferences
import kotlinx.coroutines.*
import kotlinx.coroutines.tasks.await
import kotlin.time.Duration.Companion.milliseconds

class RpcService(
    private val capabilityClient: CapabilityClient,
    private val messageClient: MessageClient,
    private val preferences: Preferences,
    private val lifecycleScope: LifecycleCoroutineScope,
    parentActivityName: String,
    private val refreshPreferences: () -> Unit,
) : MessageClient.RpcService {
    private val TAG = "WearRpc[$parentActivityName]"

    private fun sendMessage(path: String, byteArray: ByteArray, nodeId: String?) {
        lifecycleScope.launch {
            try {
                val nodeIds = if (nodeId != null) listOf(nodeId) else {
                    capabilityClient
                        .getCapability(
                            MessagePayload.Capability.MOBILE,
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
            MessagePayload.WearHello.path,
            DataLayerListenerService.getWearHelloPayload(preferences),
            nodeId
        )
    }


    override fun onRequest(nodeId: String, path: String, bytes: ByteArray): Task<ByteArray> {
        Log.d(TAG, path)

        val message = MessagePayload.all.find { path.startsWith(it.path) }
        if (message?.requiresRefresh == true) {
            // Wait for the DataLayerListenerService to finish processing the message, then refresh the preferences
            lifecycleScope.launch {
                delay(200.milliseconds)
                refreshPreferences()
            }
        } else if (message == null) {
            Log.e(TAG, "Unknown path: $path")
        }

        // This RPC request doesn't return a response
        return Tasks.forCanceled()
    }
}
