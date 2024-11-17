package com.samleatherdale.tripwatch.wear.ui.activity.settings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.samleatherdale.tripwatch.wear.BackgroundRefreshWorker
import com.samleatherdale.tripwatch.wear.WearApp
import com.samleatherdale.tripwatch.wear.ui.components.ScalingLazyColumnWithRotary
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen
import com.samleatherdale.tripwatch.wear.util.clearLaunchedVersionCode
import com.samleatherdale.tripwatch.wear.util.dataStore
import kotlinx.coroutines.launch

@Composable
fun DeveloperSettingsScreen(
    state: ScalingLazyListState,
    model: SettingsViewModelInterface,
) {
    val coroutineScope = rememberCoroutineScope()
    TrackedScreen(name = "DeveloperSettingsScreen")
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
        item(key = "developer_title") {
            Text(text = "Developer settings")
        }
        item(key = "clear_cache") {
            Chip(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    model.clearCachedTrips()
                    Toast.makeText(
                        WearApp.getInstance(),
                        "Cache cleared",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Clear cache"
                    )
                },
                label = {
                    Text(text = "Clear cache")
                }
            )
        }
        item(key = "test_background_refresh") {
            Chip(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    model.clearCachedTrips()
                    BackgroundRefreshWorker.testSchedule()
                    Toast.makeText(
                        WearApp.getInstance(),
                        "Background refresh scheduled",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Test refresh"
                    )
                },
                label = {
                    Text(text = "Test refresh")
                }
            )
        }
        item(key = "clear_app_version") {
            Chip(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    coroutineScope.launch {
                        WearApp.getInstance().dataStore.clearLaunchedVersionCode()
                    }
                },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Clear app version"
                    )
                },
                label = {
                    Text(text = "Clear app version")
                }
            )
        }
    }
}

@WearPreview
@Composable
private fun DeveloperSettingsPreview() {
    AppTheme {
        DeveloperSettingsScreen(
            state = rememberScalingLazyListState(),
            model = MockSettingsViewModel()
        )
    }
}