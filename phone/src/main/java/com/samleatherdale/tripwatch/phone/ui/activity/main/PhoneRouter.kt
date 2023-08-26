package com.samleatherdale.tripwatch.phone.ui.activity.main

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.horologist.annotations.ExperimentalHorologistApi
import com.google.android.horologist.datalayer.phone.PhoneDataLayerAppHelper
import com.samleatherdale.tripwatch.common.model.MessagePayload

@OptIn(ExperimentalHorologistApi::class)
@Composable
fun PhoneRouter(
    model: PhoneSettingsModelInterface,
    sendRequest: (path: String, byteArray: ByteArray) -> Unit,
    onRemoteInstall: () -> Unit,
    appHelper: PhoneDataLayerAppHelper,
) {
    val nodes by appHelper.connectedAndInstalledNodes.collectAsStateWithLifecycle(setOf())
    val isInstalled = nodes.isNotEmpty()
    fun onConnect() {
        sendRequest(
            MessagePayload.START_ACTIVITY_PATH,
            byteArrayOf()
        )
    }
    // A surface container using the 'background' color from the theme
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (model.wearableConnected is ConnectedState.Connected) {
            PhoneManageTripScreen(
                model = model,
                wearableName = nodes.firstOrNull()?.displayName ?: "Watch"
            )
        } else {
            LandingScreen(
                model = model,
                onConnect = ::onConnect,
                onRemoteInstall = onRemoteInstall,
                isInstalled = isInstalled
            )
        }
    }
}
