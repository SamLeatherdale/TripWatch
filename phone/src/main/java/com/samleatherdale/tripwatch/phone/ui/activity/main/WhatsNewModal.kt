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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.common.util.WhatsNewItem
import com.samleatherdale.tripwatch.common.util.WhatsNewResItem
import com.samleatherdale.tripwatch.common.util.getLastViewedVersion
import com.samleatherdale.tripwatch.common.util.getNewVersionMessages
import com.samleatherdale.tripwatch.phone.BuildConfig
import com.samleatherdale.tripwatch.phone.PhoneApp
import com.samleatherdale.tripwatch.phone.R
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

    val messages = rememberPhoneWhatsNewMessages(lastViewedVersion.intValue)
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
                Text(stringResource(R.string.action_ok))
            }
        },
        title = { Text(stringResource(R.string.whats_new_title)) },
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

@Composable
internal fun rememberPhoneWhatsNewMessages(lastViewedVersion: Int): Map<Int, List<WhatsNewItem>> {
    val content = phoneWhatsNewContent()
    return getNewVersionMessages(lastViewedVersion, content)
}

private const val firstStoredVersion = 1080

private val contentRes: Map<Int, List<WhatsNewResItem>> = mapOf(
    1121 to listOf(
        WhatsNewResItem(
            titleRes = R.string.whats_new_1121_menu_title,
            subtitleRes = R.string.whats_new_1121_menu_subtitle,
        ),
        WhatsNewResItem(
            titleRes = R.string.whats_new_1121_saved_trips_title,
            subtitleRes = R.string.whats_new_1121_saved_trips_subtitle,
        ),
    ),
    1114 to listOf(
        WhatsNewResItem(
            titleRes = R.string.whats_new_1114_auto_connect_title,
            subtitleRes = R.string.whats_new_1114_auto_connect_subtitle,
        ),
        WhatsNewResItem(
            titleRes = R.string.whats_new_1114_phone_updates_title,
            subtitleRes = R.string.whats_new_1114_phone_updates_subtitle,
        ),
    ),
    1113 to listOf(
        WhatsNewResItem(
            titleRes = R.string.whats_new_1113_mode_filters_title,
            subtitleRes = R.string.whats_new_1113_mode_filters_subtitle,
        ),
        WhatsNewResItem(
            titleRes = R.string.whats_new_1113_import_title,
            subtitleRes = R.string.whats_new_1113_import_subtitle,
        ),
        WhatsNewResItem(
            titleRes = R.string.whats_new_1113_icon_title,
            subtitleRes = R.string.whats_new_1113_icon_subtitle,
        ),
    ),
    1112 to listOf(
        WhatsNewResItem(
            titleRes = R.string.whats_new_1112_android_title,
            subtitleRes = R.string.whats_new_1112_android_subtitle,
        ),
    ),
    1097 to listOf(
        WhatsNewResItem(
            titleRes = R.string.whats_new_1097_schedule_title,
        ),
    ),
    1080 to listOf(
        WhatsNewResItem(
            titleRes = R.string.whats_new_1080_import_title,
            subtitleRes = R.string.whats_new_1080_import_subtitle,
        ),
    ),
)

@Composable
private fun phoneWhatsNewContent(): Map<Int, List<WhatsNewItem>> {
    return contentRes.mapValues { (_, items) ->
        items.map { item ->
            WhatsNewItem(
                title = stringResource(item.titleRes),
                subtitle = item.subtitleRes?.let { stringResource(it) },
            )
        }
    }
}

@PhonePreview
@Composable
private fun WhatsNewUpgradeFrom1108Preview() {
    TripWatchTheme(darkTheme = true) {
        WhatsNewDialog(
            messages = rememberPhoneWhatsNewMessages(1108),
            onDismiss = {},
        )
    }
}
