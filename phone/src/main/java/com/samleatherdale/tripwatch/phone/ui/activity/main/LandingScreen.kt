package com.samleatherdale.tripwatch.phone.ui.activity.main

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.common.icons.*
import com.samleatherdale.tripwatch.common.theme.Orange850

private val buttonIconModifier = Modifier.size(24.dp)

@Composable
fun LandingScreen(
    model: PhoneSettingsModelInterface,
    onConnect: () -> Unit,
    onRemoteInstall: () -> Unit,
    onLocalStore: () -> Unit,
) {
    val disconnected = model.wearableConnected is ConnectedState.Disconnected
    Column(
        modifier = Modifier.padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = AppIcon,
                contentDescription = "App icon",
                tint = Orange850,
                modifier = Modifier.size(72.dp)
            )
        }

        Text(text = "Welcome to the TripWatch companion app.")
        Text(text = "This app allows you to remotely control settings of your watch app, such as searching for your origin and destination, right from your phone.")
        Text(text = "Get started by opening the TripWatch app on your WearOS watch, and then open the settings menu.")
        Button(modifier = Modifier.fillMaxWidth(), onClick = onConnect) {
            if (model.syncsInProgress > 0) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 1.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Icon(
                    imageVector = if (disconnected) WatchOff else Watch,
                    contentDescription = "Reverse",
                    modifier = buttonIconModifier
                )
            }

            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text(text = if (disconnected) "Reconnect to watch" else "Connect to watch")
        }
        OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = onRemoteInstall) {
            Icon(
                imageVector = Download,
                contentDescription = "Install app",
                modifier = buttonIconModifier
            )
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text(text = "Install app on watch")
        }
        OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = onLocalStore) {
            Icon(
                imageVector = Shop,
                contentDescription = "Open Play Store",
                modifier = buttonIconModifier
            )
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text(text = "Open app in Play Store")
        }
    }
}