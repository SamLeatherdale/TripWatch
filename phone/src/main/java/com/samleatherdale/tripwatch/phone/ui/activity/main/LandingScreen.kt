package com.samleatherdale.tripwatch.phone.ui.activity.main

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.common.R as CommonR
import com.samleatherdale.tripwatch.common.myiconpack.Download
import com.samleatherdale.tripwatch.common.myiconpack.Watch
import com.samleatherdale.tripwatch.common.myiconpack.WatchOff
import com.samleatherdale.tripwatch.common.theme.launcherBackgroundColor
import com.samleatherdale.tripwatch.phone.ui.TrackedScreen
import com.samleatherdale.tripwatch.phone.ui.components.CenterRow
import com.samleatherdale.tripwatch.phone.ui.components.FooterSupportLinks
import com.samleatherdale.tripwatch.phone.ui.components.MaybeOutlinedButton
import com.samleatherdale.tripwatch.phone.ui.components.screenPadding
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme
import com.samleatherdale.tripwatch.phone.ui.theme.previewDevice

private val buttonIconModifier = Modifier.size(24.dp)

@Composable
fun LandingScreen(
    model: PhoneSettingsModelInterface,
    onConnect: () -> Unit,
    onRemoteInstall: () -> Unit,
    isInstalled: Boolean
) {
    TrackedScreen(name = "LandingScreen")

    val disconnected = model.wearableConnected is ConnectedState.Disconnected
    val isStep1Active = !isInstalled

    Column(
        modifier = screenPadding.fillMaxHeight(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(launcherBackgroundColor)
                ) {
                    Image(
                        painter = painterResource(id = CommonR.drawable.ic_launcher_foreground),
                        contentDescription = "App icon",
                        modifier = Modifier
                            .fillMaxSize()
                            .scale(1.5f)
                    )
                }
            }

            Text(text = "Welcome to the TripWatch companion app.")
            Text(text = "This app allows you to control your watch app, such as managing trips, right from your phone.")
            Text(text = "Get started by opening the TripWatch app on your WearOS watch, and then open the settings menu.")
            StepRow(text = "1", completed = isInstalled) {
                MaybeOutlinedButton(
                    isOutlined = !isStep1Active,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onRemoteInstall,
                ) {
                    Icon(
                        imageVector = Download,
                        contentDescription = "Install app",
                        modifier = buttonIconModifier
                    )
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text(text = "${if (isInstalled) "Update" else "Install"} app on watch")
                }
            }
            StepRow(text = "2") {
                MaybeOutlinedButton(
                    isOutlined = !isInstalled,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onConnect,
                ) {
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
            }
        }

        FooterSupportLinks()
    }
}

@Composable
private fun StepRow(
    text: String,
    completed: Boolean = false,
    content: @Composable () -> Unit,
) {
    CenterRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
    ) {
        CenterRow(
            modifier = Modifier
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.onSurface,
                    CircleShape
                )
                .size(ButtonDefaults.MinHeight)
        ) {
            if (completed) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Check ",
                    tint = MaterialTheme.colorScheme.primary
                )
            } else {
                Text(text = text)
            }
        }
        content()
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun NotInstalledPreview() {
    TripWatchTheme(darkTheme = true) {
        LandingScreen(
            model = MockPhoneSettingsModel(),
            onConnect = {},
            onRemoteInstall = {},
            isInstalled = false
        )
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun InstalledPreview() {
    TripWatchTheme(darkTheme = true) {
        LandingScreen(
            model = MockPhoneSettingsModel(),
            onConnect = {},
            onRemoteInstall = {},
            isInstalled = true
        )
    }
}
