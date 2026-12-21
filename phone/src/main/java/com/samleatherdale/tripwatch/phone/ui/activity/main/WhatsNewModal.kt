package com.samleatherdale.tripwatch.phone.ui.activity.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.common.util.WhatsNewItem
import com.samleatherdale.tripwatch.common.util.getLastViewedVersion
import com.samleatherdale.tripwatch.common.util.getNewVersionMessages
import com.samleatherdale.tripwatch.phone.BuildConfig
import com.samleatherdale.tripwatch.phone.PhoneApp
import com.samleatherdale.tripwatch.phone.ui.theme.PhonePreview
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme
import com.samleatherdale.tripwatch.phone.util.dataStore
import com.samleatherdale.tripwatch.phone.util.getLaunchedVersionCode
import com.samleatherdale.tripwatch.phone.util.setLaunchedVersionCode

@Composable
fun WhatsNewModal() {
    val show = remember { mutableStateOf(true) }
    val currentVersion = BuildConfig.VERSION_CODE
    val lastViewedVersion = remember { mutableIntStateOf(Int.MAX_VALUE) }

    LaunchedEffect(Unit) {
        lastViewedVersion.intValue = getLastViewedVersion(
            PhoneApp.getInstance().dataStore.getLaunchedVersionCode(),
            currentVersion,
            firstStoredVersion
        )
        PhoneApp.getInstance().dataStore.setLaunchedVersionCode(currentVersion)
    }

    val messages = getNewVersionMessages(lastViewedVersion.intValue, content)
    if (!show.value || messages.isEmpty()) return
    WhatsNewDialog(messages = messages, onDismiss = { show.value = false })
}

@Composable
internal fun WhatsNewDialog(
    messages: Map<Int, List<WhatsNewItem>>,
    onDismiss: () -> Unit,
) {
    val items = messages.values.flatten()
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("OK")
            }
        },
        title = { Text("What's New") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Surface(
                            modifier = Modifier
                                .padding(top = 7.dp)
                                .size(6.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            content = {},
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            item.subtitle?.let { sub ->
                                Text(
                                    text = sub,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    )
}

internal fun getPhoneWhatsNewMessages(lastViewedVersion: Int): Map<Int, List<WhatsNewItem>> =
    getNewVersionMessages(lastViewedVersion, content)

private const val firstStoredVersion = 1080
private val content: Map<Int, List<WhatsNewItem>> = mapOf(
    1114 to listOf(
        WhatsNewItem(
            title = "Automatic watch connection",
            subtitle = "The phone app connects on launch and asks you to update if versions don't match.",
        ),
        WhatsNewItem(
            title = "In-app phone updates",
            subtitle = "When a newer version is available, use Update on the landing screen.",
        ),
    ),
    1113 to listOf(
        WhatsNewItem(
            title = "Per-stop mode filters",
            subtitle = "Set modes per stop in trip setup and stop search, replacing the global filter.",
        ),
        WhatsNewItem(
            title = "Improved TripView import",
            subtitle = "Better aggregate stop matching, search, and selection.",
        ),
        WhatsNewItem(
            title = "New app icon",
            subtitle = "Fresh color and themed monochrome launcher icons.",
        ),
    ),
    1112 to listOf(
        WhatsNewItem(
            title = "Android 17 support",
            subtitle = "Includes the one-tap location button in stop search.",
        ),
    ),
    1097 to listOf(
        WhatsNewItem(
            title = "Schedule trips from your phone",
        ),
    ),
    1080 to listOf(
        WhatsNewItem(
            title = "TripView import",
            subtitle = "Find it under 'Import trips' once a watch is connected.",
        ),
    ),
)

@PhonePreview
@Composable
private fun WhatsNewUpgradeFrom1108Preview() {
    TripWatchTheme(darkTheme = true) {
        WhatsNewDialog(
            messages = getPhoneWhatsNewMessages(1108),
            onDismiss = {},
        )
    }
}
