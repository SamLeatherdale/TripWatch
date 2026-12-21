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
import com.samleatherdale.tripwatch.common.model.HandshakeCompatibility
import com.samleatherdale.tripwatch.common.model.isWatchVersionLikelyBehind
import com.samleatherdale.tripwatch.common.myiconpack.Download
import com.samleatherdale.tripwatch.common.myiconpack.Shop
import com.samleatherdale.tripwatch.common.myiconpack.Warning
import com.samleatherdale.tripwatch.common.myiconpack.Watch
import com.samleatherdale.tripwatch.common.myiconpack.WatchOff
import com.samleatherdale.tripwatch.common.theme.launcherBackgroundColor
import com.samleatherdale.tripwatch.phone.BuildConfig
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
    isInstalled: Boolean,
    isPhoneUpdateAvailable: Boolean = false,
    isPhoneUpdateDownloaded: Boolean = false,
    onUpdatePhone: () -> Unit = {},
    phoneVersionCode: Int = BuildConfig.VERSION_CODE,
) {
    TrackedScreen(name = "LandingScreen")

    val disconnected = model.wearableConnected is ConnectedState.Disconnected
    val isWatchOutOfDate = model.versionMismatch is HandshakeCompatibility.Incompatible.WatchOutOfDate
    val isPhoneOutOfDate = model.versionMismatch is HandshakeCompatibility.Incompatible.PhoneOutOfDate
    val isWatchLikelyBehind = isWatchVersionLikelyBehind(
        phoneVersionCode = phoneVersionCode,
        wearVersionCode = model.knownWearVersionCode,
    )
    val isStep1Active = !isInstalled || isWatchOutOfDate
    val step1NeedsInstallOrUpdate = !isInstalled || isWatchOutOfDate || isWatchLikelyBehind
    val step1Label = when {
        !isInstalled -> "Install app on watch"
        isWatchOutOfDate || isWatchLikelyBehind -> "Update app on watch"
        else -> "Open Play Store on watch"
    }
    val step1Icon = if (step1NeedsInstallOrUpdate) Download else Shop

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
            StepRow(
                text = "1",
                completed = isInstalled && !isWatchOutOfDate,
                warning = isInstalled && isWatchOutOfDate,
            ) {
                MaybeOutlinedButton(
                    isOutlined = !isStep1Active,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onRemoteInstall,
                ) {
                    Icon(
                        imageVector = step1Icon,
                        contentDescription = step1Label,
                        modifier = buttonIconModifier
                    )
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text(text = step1Label)
                }
            }
            StepRow(text = "2") {
                MaybeOutlinedButton(
                    isOutlined = !isInstalled || isWatchOutOfDate || isPhoneOutOfDate,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onConnect,
                ) {
                    if (model.syncsInProgress > 0) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 1.dp,
                            color = LocalContentColor.current,
                        )
                    } else {
                        Icon(
                            imageVector = if (disconnected) WatchOff else Watch,
                            contentDescription = "Connect",
                            modifier = buttonIconModifier
                        )
                    }

                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text(text = if (disconnected) "Reconnect to watch" else "Connect to watch")
                }
            }
            if (isPhoneOutOfDate) {
                Text(
                    text = "Update this phone app to connect to your watch.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }

        FooterSupportLinks(
            isPhoneUpdateAvailable = isPhoneUpdateAvailable || isPhoneOutOfDate,
            isPhoneUpdateDownloaded = isPhoneUpdateDownloaded,
            onUpdatePhone = onUpdatePhone,
        )
    }

    val mismatch = model.versionMismatch
    if (model.showMismatchDialog && mismatch != null) {
        VersionMismatchDialog(
            mismatch = mismatch,
            isPhoneUpdateDownloaded = isPhoneUpdateDownloaded,
            onUpdateWatch = {
                model.dismissMismatchDialog()
                onRemoteInstall()
            },
            onUpdatePhone = {
                model.dismissMismatchDialog()
                onUpdatePhone()
            },
            onDismiss = {
                model.dismissMismatchDialog()
            },
        )
    }
}

@Composable
private fun VersionMismatchDialog(
    mismatch: HandshakeCompatibility.Incompatible,
    isPhoneUpdateDownloaded: Boolean = false,
    onUpdateWatch: () -> Unit,
    onUpdatePhone: () -> Unit,
    onDismiss: () -> Unit,
) {
    val watchVersionLabel = mismatch.watchVersionName?.let { " ($it)" }.orEmpty()
    when (mismatch) {
        is HandshakeCompatibility.Incompatible.WatchOutOfDate -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text("Watch app out of date") },
                text = {
                    Text(
                        "The TripWatch app on your watch$watchVersionLabel is incompatible with this version of the phone app. Update the watch app to connect."
                    )
                },
                confirmButton = {
                    TextButton(onClick = onUpdateWatch) {
                        Text("Update watch app")
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text("Dismiss")
                    }
                },
            )
        }

        is HandshakeCompatibility.Incompatible.PhoneOutOfDate -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text("Phone app out of date") },
                text = {
                    Text(
                        "This phone app is incompatible with the TripWatch app on your watch$watchVersionLabel. Update the phone app to connect."
                    )
                },
                confirmButton = {
                    TextButton(onClick = onUpdatePhone) {
                        Text(if (isPhoneUpdateDownloaded) "Install update" else "Update phone app")
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text("Dismiss")
                    }
                },
            )
        }
    }
}

@Composable
private fun StepRow(
    text: String,
    completed: Boolean = false,
    warning: Boolean = false,
    content: @Composable () -> Unit,
) {
    CenterRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
    ) {
        CenterRow(
            modifier = Modifier
                .border(
                    1.dp,
                    if (warning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                    CircleShape
                )
                .size(ButtonDefaults.MinHeight)
        ) {
            when {
                warning -> {
                    Icon(
                        imageVector = Warning,
                        contentDescription = "Update required",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }

                completed -> {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Complete",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                else -> {
                    Text(text = text)
                }
            }
        }
        content()
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
fun NotInstalledPreview() {
    TripWatchTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            LandingScreen(
                model = MockPhoneSettingsModel(),
                onConnect = {},
                onRemoteInstall = {},
                isInstalled = false
            )
        }
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
fun InstalledPreview() {
    TripWatchTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            LandingScreen(
                model = MockPhoneSettingsModel(),
                onConnect = {},
                onRemoteInstall = {},
                isInstalled = true
            )
        }
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
fun WatchUpdateHintPreview() {
    TripWatchTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            LandingScreen(
                model = MockPhoneSettingsModel(
                    knownWearVersionCode = 113,
                ),
                onConnect = {},
                onRemoteInstall = {},
                isInstalled = true,
                phoneVersionCode = 1114,
            )
        }
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
fun WatchOutOfDatePreview() {
    TripWatchTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            LandingScreen(
                model = MockPhoneSettingsModel(
                    versionMismatch = HandshakeCompatibility.Incompatible.WatchOutOfDate(
                        watchProtocolVersion = null,
                        watchVersionName = "1.30.1",
                    ),
                    showMismatchDialog = true,
                ),
                onConnect = {},
                onRemoteInstall = {},
                isInstalled = true,
            )
        }
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
fun WatchOutOfDateDismissedPreview() {
    TripWatchTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            LandingScreen(
                model = MockPhoneSettingsModel(
                    versionMismatch = HandshakeCompatibility.Incompatible.WatchOutOfDate(
                        watchProtocolVersion = null,
                        watchVersionName = "1.30.1",
                    ),
                    showMismatchDialog = false,
                ),
                onConnect = {},
                onRemoteInstall = {},
                isInstalled = true,
            )
        }
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
fun PhoneOutOfDatePreview() {
    TripWatchTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            LandingScreen(
                model = MockPhoneSettingsModel(
                    versionMismatch = HandshakeCompatibility.Incompatible.PhoneOutOfDate(
                        requiredPhoneProtocolVersion = 3,
                        watchVersionName = "2026.12.1",
                    ),
                    showMismatchDialog = true,
                ),
                onConnect = {},
                onRemoteInstall = {},
                isInstalled = true,
            )
        }
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
fun PhoneOutOfDateDismissedPreview() {
    TripWatchTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            LandingScreen(
                model = MockPhoneSettingsModel(
                    versionMismatch = HandshakeCompatibility.Incompatible.PhoneOutOfDate(
                        requiredPhoneProtocolVersion = 3,
                        watchVersionName = "2026.12.1",
                    ),
                    showMismatchDialog = false,
                ),
                onConnect = {},
                onRemoteInstall = {},
                isInstalled = true,
            )
        }
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
fun ConnectingOutlinedPreview() {
    TripWatchTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            LandingScreen(
                model = MockPhoneSettingsModel(
                    versionMismatch = HandshakeCompatibility.Incompatible.WatchOutOfDate(
                        watchProtocolVersion = null,
                        watchVersionName = "1.30.1",
                    ),
                    syncsInProgress = 1,
                ),
                onConnect = {},
                onRemoteInstall = {},
                isInstalled = true,
            )
        }
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
fun ConnectingFilledPreview() {
    TripWatchTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            LandingScreen(
                model = MockPhoneSettingsModel(
                    syncsInProgress = 1,
                ),
                onConnect = {},
                onRemoteInstall = {},
                isInstalled = true,
            )
        }
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
fun PhoneUpdateAvailablePreview() {
    TripWatchTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            LandingScreen(
                model = MockPhoneSettingsModel(),
                onConnect = {},
                onRemoteInstall = {},
                isInstalled = true,
                isPhoneUpdateAvailable = true,
            )
        }
    }
}
