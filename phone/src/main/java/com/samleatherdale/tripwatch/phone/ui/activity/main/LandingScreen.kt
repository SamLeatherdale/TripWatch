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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.samleatherdale.tripwatch.phone.R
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
    appIcon: @Composable () -> Unit = {
        Image(
            painter = painterResource(id = CommonR.drawable.ic_launcher_foreground),
            contentDescription = stringResource(R.string.cd_app_icon),
            modifier = Modifier
                .fillMaxSize()
                .scale(1.5f)
        )
    },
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
        !isInstalled -> stringResource(R.string.landing_install_watch)
        isWatchOutOfDate || isWatchLikelyBehind -> stringResource(R.string.landing_update_watch)
        else -> stringResource(R.string.landing_open_play_store_watch)
    }
    val step1Icon = if (step1NeedsInstallOrUpdate) Download else Shop

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .then(screenPadding),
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
                    appIcon()
                }
            }

            Text(text = stringResource(R.string.landing_welcome_title))
            Text(text = stringResource(R.string.landing_welcome_body))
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
                            contentDescription = stringResource(R.string.cd_connect),
                            modifier = buttonIconModifier
                        )
                    }

                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text(
                        text = stringResource(
                            if (disconnected) R.string.landing_reconnect_watch
                            else R.string.landing_connect_watch
                        )
                    )
                }
            }
            if (isPhoneOutOfDate) {
                Text(
                    text = stringResource(R.string.landing_phone_out_of_date_hint),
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
    val watchVersionName = mismatch.watchVersionName
    when (mismatch) {
        is HandshakeCompatibility.Incompatible.WatchOutOfDate -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(stringResource(R.string.landing_watch_out_of_date_title)) },
                text = {
                    Text(
                        if (watchVersionName != null) {
                            stringResource(
                                R.string.landing_watch_out_of_date_body_version,
                                watchVersionName
                            )
                        } else {
                            stringResource(R.string.landing_watch_out_of_date_body)
                        }
                    )
                },
                confirmButton = {
                    TextButton(onClick = onUpdateWatch) {
                        Text(stringResource(R.string.landing_update_watch_app))
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.action_dismiss))
                    }
                },
            )
        }

        is HandshakeCompatibility.Incompatible.PhoneOutOfDate -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(stringResource(R.string.landing_phone_out_of_date_title)) },
                text = {
                    Text(
                        if (watchVersionName != null) {
                            stringResource(
                                R.string.landing_phone_out_of_date_body_version,
                                watchVersionName
                            )
                        } else {
                            stringResource(R.string.landing_phone_out_of_date_body)
                        }
                    )
                },
                confirmButton = {
                    TextButton(onClick = onUpdatePhone) {
                        Text(
                            stringResource(
                                if (isPhoneUpdateDownloaded) R.string.action_install_update
                                else R.string.landing_update_phone_app
                            )
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.action_dismiss))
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
                        contentDescription = stringResource(R.string.cd_update_required),
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }

                completed -> {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = stringResource(R.string.cd_complete),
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
