package com.samleatherdale.tripwatch.wear.ui.activity.settings

import android.content.Intent
import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.WearableListenerService
import com.samleatherdale.tripwatch.common.model.MessagePayload.Companion.START_ACTIVITY_PATH
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

class DataLayerListenerService : WearableListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onRequest(nodeId: String, path: String, message: ByteArray): Task<ByteArray> {
        super.onRequest(nodeId, path, message)

        when (path) {
            START_ACTIVITY_PATH -> {
                startActivity(
                    Intent(this, SettingsActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        .putExtra(
                            SettingsActivity.EXTRA_START_DESTINATION,
                            SettingsScreenRoute.serialize(SettingsScreenRoute.ManageTrips)
                        )
                )
            }

            else -> {
                Log.w(DataLayerListenerService::class.toString(), "Unknown path $path")
            }
        }
        return Tasks.forResult(byteArrayOf())
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}
