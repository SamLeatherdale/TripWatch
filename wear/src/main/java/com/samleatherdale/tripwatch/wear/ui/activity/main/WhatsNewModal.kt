package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.samleatherdale.tripwatch.common.util.WhatsNewItem
import com.samleatherdale.tripwatch.common.util.WhatsNewResItem
import com.samleatherdale.tripwatch.common.util.getLastViewedVersion
import com.samleatherdale.tripwatch.common.util.getNewVersionMessages
import com.samleatherdale.tripwatch.wear.BuildConfig
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.WearApp
import com.samleatherdale.tripwatch.wear.ui.components.ScalingLazyColumnWithRotary
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview
import com.samleatherdale.tripwatch.wear.ui.theme.success
import com.samleatherdale.tripwatch.wear.util.dataStore
import com.samleatherdale.tripwatch.wear.util.getLaunchedVersionCode
import com.samleatherdale.tripwatch.wear.util.setLaunchedVersionCode

@Composable
fun WhatsNewModal() {
    val show = remember { mutableStateOf(true) }
    val currentVersion = BuildConfig.VERSION_CODE
    val lastViewedVersion = remember { mutableIntStateOf(Int.MAX_VALUE) }

    LaunchedEffect(Unit) {
        lastViewedVersion.intValue =
            getLastViewedVersion(
                WearApp.getInstance().dataStore.getLaunchedVersionCode(),
                currentVersion,
                firstStoredVersion
            )
        WearApp.getInstance().dataStore.setLaunchedVersionCode(currentVersion)
    }

    val messages = getWearWhatsNewMessages(lastViewedVersion.intValue)
    if (!show.value || messages.isEmpty()) return
    WhatsNewDialog(messages = messages, onClose = { show.value = false })
}

@Composable
internal fun WhatsNewDialog(
    messages: Map<Int, List<WhatsNewItem>>,
    onClose: () -> Unit,
    state: ScalingLazyListState = rememberScalingLazyListState(initialCenterItemIndex = 0),
) {
    val items = messages.values.flatten()
    ScalingLazyColumnWithRotary(
        modifier = Modifier
            .zIndex(2f)
            .fillMaxSize()
            .background(MaterialTheme.colors.background)
            .padding(horizontal = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        state = state,
        snap = false,
    ) {
        item {
            Text(
                text = stringResource(R.string.whats_new_title),
                style = MaterialTheme.typography.title3,
                color = MaterialTheme.colors.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 2.dp),
            )
        }
        items(items.size) { index ->
            val item = items[index]
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF202124), RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.body2,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colors.onSurface,
                )
                item.subtitle?.let { sub ->
                    Text(
                        text = sub,
                        style = MaterialTheme.typography.caption2,
                        color = Color(0xFFBDC1C6),
                    )
                }
            }
        }
        item {
            Button(
                onClick = onClose,
                modifier = Modifier.padding(top = 6.dp),
                colors = ButtonDefaults.buttonColors(backgroundColor = MaterialTheme.colors.success),
            ) {
                Icon(imageVector = Icons.Filled.Check, contentDescription = stringResource(R.string.action_ok))
            }
        }
    }
}

@Composable
internal fun getWearWhatsNewMessages(lastViewedVersion: Int): Map<Int, List<WhatsNewItem>> =
    getNewVersionMessages(lastViewedVersion, wearWhatsNewContent())

private const val firstStoredVersion = 100

private val wearWhatsNewContentRes: Map<Int, List<WhatsNewResItem>> = mapOf(
    114 to listOf(
        WhatsNewResItem(
            titleRes = R.string.whats_new_114_phone_check_title,
            subtitleRes = R.string.whats_new_114_phone_check_subtitle,
        ),
    ),
    113 to listOf(
        WhatsNewResItem(
            titleRes = R.string.whats_new_113_mode_filters_title,
            subtitleRes = R.string.whats_new_113_mode_filters_subtitle,
        ),
        WhatsNewResItem(
            titleRes = R.string.whats_new_113_app_icon_title,
            subtitleRes = R.string.whats_new_113_app_icon_subtitle,
        ),
    ),
    110 to listOf(
        WhatsNewResItem(
            titleRes = R.string.whats_new_110_tiles_title,
            subtitleRes = R.string.whats_new_110_tiles_subtitle,
        ),
    ),
    109 to listOf(
        WhatsNewResItem(
            titleRes = R.string.whats_new_109_alarms_title,
            subtitleRes = R.string.whats_new_109_alarms_subtitle,
        ),
        WhatsNewResItem(
            titleRes = R.string.whats_new_109_os_title,
        ),
    ),
    105 to listOf(
        WhatsNewResItem(
            titleRes = R.string.whats_new_105_help_title,
            subtitleRes = R.string.whats_new_105_help_subtitle,
        ),
    ),
    100 to listOf(
        WhatsNewResItem(
            titleRes = R.string.whats_new_100_refresh_title,
            subtitleRes = R.string.whats_new_100_refresh_subtitle,
        ),
    ),
)

@Composable
private fun wearWhatsNewContent(): Map<Int, List<WhatsNewItem>> {
    return wearWhatsNewContentRes.mapValues { (_, items) ->
        items.map { item ->
            WhatsNewItem(
                title = stringResource(item.titleRes),
                subtitle = item.subtitleRes?.let { stringResource(it) },
            )
        }
    }
}

@WearPreview
@Composable
private fun WhatsNewUpgradeFrom108Preview() {
    AppTheme {
        WhatsNewDialog(
            messages = getWearWhatsNewMessages(108),
            onClose = {},
        )
    }
}
