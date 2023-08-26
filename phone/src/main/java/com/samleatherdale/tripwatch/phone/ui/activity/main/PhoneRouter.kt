package com.samleatherdale.tripwatch.phone.ui.activity.main

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import com.samleatherdale.tripwatch.common.model.MessagePayload
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme

@Composable
fun PhoneRouter(
    model: PhoneSettingsModelInterface,
    sendRequest: (path: String, byteArray: ByteArray) -> Unit,
    onRemoteInstall: () -> Unit,
    onLocalStore: () -> Unit,
) {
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
            )
        } else {
            LandingScreen(
                model = model,
                onConnect = ::onConnect,
                onRemoteInstall = onRemoteInstall,
                onLocalStore = onLocalStore
            )
        }
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun InitialPreview() {
    TripWatchTheme(darkTheme = true) {
        PhoneRouter(
            model = MockPhoneSettingsModel(),
            sendRequest = { _, _ -> },
            onRemoteInstall = {},
            onLocalStore = {}
        )
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun ConnectedPreview() {
    TripWatchTheme(darkTheme = true) {
        PhoneRouter(
            model = MockPhoneSettingsModel(wearableConnected = ConnectedState.Connected()),
            sendRequest = { _, _ -> },
            onRemoteInstall = {},
            onLocalStore = {}
        )
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun SyncingPreview() {
    TripWatchTheme(darkTheme = true) {
        PhoneRouter(
            model = MockPhoneSettingsModel(
                wearableConnected = ConnectedState.Connected(),
                syncsInProgress = 1
            ),
            sendRequest = { _, _ -> },
            onRemoteInstall = {},
            onLocalStore = {}
        )
    }
}

const val previewDevice = Devices.PIXEL_4