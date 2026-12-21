package com.samleatherdale.tripwatch.phone.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

private const val TAG = "PhoneAppUpdateHelper"
private const val PLAY_STORE_PACKAGE = "com.samleatherdale.tripwatch"

fun openPhonePlayStore(context: Context) {
    try {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$PLAY_STORE_PACKAGE"))
        )
    } catch (_: Throwable) {
        context.startActivity(
            Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=$PLAY_STORE_PACKAGE")
            )
        )
    }
}

class PhoneAppUpdateHelper(
    private val context: Context,
    private val appUpdateManager: AppUpdateManager = AppUpdateManagerFactory.create(context),
    private val onUpdateDownloaded: () -> Unit = {},
) {
    var isUpdateAvailable by mutableStateOf(false)
        private set

    var isUpdateDownloaded by mutableStateOf(false)
        private set

    private var appUpdateInfo: AppUpdateInfo? = null
    private var isListenerRegistered = false
    private val installStateListener = InstallStateUpdatedListener { state ->
        if (state.installStatus() == InstallStatus.DOWNLOADED) {
            isUpdateDownloaded = true
            isUpdateAvailable = true
            onUpdateDownloaded()
        }
    }

    fun registerListener() {
        if (!isListenerRegistered) {
            appUpdateManager.registerListener(installStateListener)
            isListenerRegistered = true
        }
    }

    fun unregisterListener() {
        if (isListenerRegistered) {
            appUpdateManager.unregisterListener(installStateListener)
            isListenerRegistered = false
        }
    }

    suspend fun checkForUpdate(
        launcher: ActivityResultLauncher<IntentSenderRequest>? = null,
    ) {
        try {
            val info = appUpdateManager.appUpdateInfo.await()
            val availability = info.updateAvailability()
            val downloaded = info.installStatus() == InstallStatus.DOWNLOADED
            appUpdateInfo = info
            isUpdateDownloaded = downloaded
            isUpdateAvailable = downloaded ||
                availability == UpdateAvailability.UPDATE_AVAILABLE ||
                availability == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS

            if (
                !downloaded &&
                availability == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS &&
                info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) &&
                launcher != null
            ) {
                startUpdateFlow(info, launcher)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Sideloaded, debug, and non-Play builds routinely fail Play Store update queries.
            Log.d(TAG, "Unable to check Play Store for updates: $e")
            appUpdateInfo = null
            isUpdateDownloaded = false
            isUpdateAvailable = false
        }
    }

    fun startUpdateOrOpenPlayStore(
        launcher: ActivityResultLauncher<IntentSenderRequest>,
    ) {
        if (isUpdateDownloaded) {
            completeDownloadedUpdate()
            return
        }
        val info = appUpdateInfo
        if (info != null && startUpdateFlow(info, launcher)) {
            return
        }
        openPhonePlayStore(context)
    }

    private fun completeDownloadedUpdate() {
        try {
            appUpdateManager.completeUpdate().addOnFailureListener { e ->
                Log.w(TAG, "Failed to complete downloaded in-app update: $e")
                openPhonePlayStore(context)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to complete downloaded in-app update: $e")
            openPhonePlayStore(context)
        }
    }

    private fun startUpdateFlow(
        info: AppUpdateInfo,
        launcher: ActivityResultLauncher<IntentSenderRequest>,
    ): Boolean {
        val updateType = when {
            info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) -> AppUpdateType.IMMEDIATE
            info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) -> AppUpdateType.FLEXIBLE
            else -> return false
        }
        return try {
            appUpdateManager.startUpdateFlowForResult(
                info,
                launcher,
                AppUpdateOptions.newBuilder(updateType).build(),
            )
        } catch (e: Exception) {
            Log.w(TAG, "Failed to start in-app update flow: $e")
            false
        }
    }
}
