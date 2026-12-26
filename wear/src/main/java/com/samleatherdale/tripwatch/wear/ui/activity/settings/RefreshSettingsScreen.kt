package com.samleatherdale.tripwatch.wear.ui.activity.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.ui.components.ScalingLazyColumnWithRotary
import com.samleatherdale.tripwatch.wear.ui.components.ScrollPadding
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen

val refreshIntervals = mapOf(
    15 to R.string.refresh_interval_15,
    30 to R.string.refresh_interval_30,
    60 to R.string.refresh_interval_60,
)

@Composable
fun RefreshSettingsScreen(
    state: ScalingLazyListState,
    refreshInterval: Int?,
    onChange: (refreshInterval: Int?) -> Unit
) {
    TrackedScreen(name = "RefreshSettingsScreen")

    val chipModifier = Modifier.fillMaxWidth()
    val isActive = refreshInterval != null

    ScalingLazyColumnWithRotary(
        modifier = Modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colors.background),
        verticalArrangement = Arrangement.spacedBy(
            4.dp,
            alignment = Alignment.CenterVertically
        ),
        state = state
    ) {
        item(key = "settings_refresh_label") {
            Text(text = stringResource(R.string.label_background_refresh))
        }
        item(key = "settings_refresh_enabled") {
            ToggleChip(
                modifier = chipModifier,
                checked = isActive,
                onCheckedChange = { checked ->
                    onChange(refreshIntervals.keys.firstOrNull().takeIf { checked })
                },
                label = { Text(text = stringResource(R.string.refresh_enable)) },
                toggleControl = {
                    Icon(
                        imageVector = ToggleChipDefaults.switchIcon(
                            checked = isActive
                        ),
                        contentDescription = stringResource(
                            if (isActive) R.string.cd_on else R.string.cd_off
                        )
                    )
                }
            )
        }
        items(refreshIntervals.size, key = { "settings_refresh_interval_$it" }) {
            val interval = refreshIntervals.keys.elementAt(it)
            val labelRes = refreshIntervals[interval] ?: return@items
            val checked = refreshInterval == interval
            ToggleChip(
                modifier = Modifier.fillMaxWidth(),
                enabled = isActive,
                checked = checked,
                onCheckedChange = { onChange(interval) },
                label = {
                    Text(stringResource(labelRes))
                },
                toggleControl = {
                    Icon(
                        imageVector = ToggleChipDefaults.radioIcon(
                            checked = checked
                        ),
                        contentDescription = stringResource(
                            if (checked) R.string.cd_on else R.string.cd_off
                        )
                    )
                }
            )
        }
        item(key = "settings_refresh_description") {
            Column {
                Text(
                    textAlign = TextAlign.Center,
                    text = stringResource(R.string.refresh_description)
                )
            }
        }
        item(key = "settings_refresh_footer") {
            ScrollPadding()
        }
    }
}

@WearPreview
@Composable
private fun RefreshSettingsDisabledPreview() {
    AppTheme {
        RefreshSettingsScreen(
            onChange = {},
            state = rememberScalingLazyListState(),
            refreshInterval = null
        )
    }
}

@WearPreview
@Composable
private fun RefreshSettingsEnabledPreview() {
    AppTheme {
        RefreshSettingsScreen(
            onChange = {},
            state = rememberScalingLazyListState(),
            refreshInterval = refreshIntervals.keys.firstOrNull()
        )
    }
}