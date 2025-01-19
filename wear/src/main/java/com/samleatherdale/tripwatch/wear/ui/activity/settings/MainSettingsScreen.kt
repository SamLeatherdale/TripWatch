package com.samleatherdale.tripwatch.wear.ui.activity.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.wear.compose.foundation.lazy.AutoCenteringParams
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import androidx.wear.remote.interactions.RemoteActivityHelper
import com.samleatherdale.tripwatch.common.model.getIncludedModes
import com.samleatherdale.tripwatch.common.model.isScheduleActive
import com.samleatherdale.tripwatch.common.myiconpack.*
import com.samleatherdale.tripwatch.wear.BuildConfig
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.ui.components.AutoscrollText
import com.samleatherdale.tripwatch.wear.ui.components.ScalingLazyColumnWithRotary
import com.samleatherdale.tripwatch.wear.ui.components.TransportIcon
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview
import com.samleatherdale.tripwatch.wear.util.recordException
import kotlinx.coroutines.guava.asDeferred
import kotlinx.coroutines.launch

private val iconModifier = Modifier.size(24.dp)

@Composable
fun MainSettingsScreen(
    navController: NavHostController,
    state: ScalingLazyListState,
    model: SettingsViewModelInterface,
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val itemManageTrips = SettingsMenuItem.create(
        navController = navController,
        R.string.label_manage_trips,
        SettingsScreenRoute.ManageTrips,
        PinLocation
    )
    val itemScheduleTrip = SettingsMenuItem.create(
        navController = navController,
        R.string.label_schedule_trip,
        SettingsScreenRoute.ScheduleTrip,
        Schedule
    )
    val itemModes = SettingsMenuItem.create(
        navController = navController,
        R.string.label_modes,
        SettingsScreenRoute.Modes,
        Commute
    )
    val itemRefresh = SettingsMenuItem.create(
        navController = navController,
        R.string.label_background_refresh,
        SettingsScreenRoute.Refresh,
        Icons.Default.Refresh
    )
    val itemFares = SettingsMenuItem.create(
        navController = navController,
        R.string.label_fares,
        SettingsScreenRoute.Fare,
        CreditCard
    )
    val itemHelp = SettingsMenuItem.create(
        R.string.label_help,
        Help,
    ) {
        coroutineScope.launch {
            launchHelp(context)
        }
    }
    val itemDeveloper = SettingsMenuItem.create(
        navController = navController,
        R.string.label_developer,
        SettingsScreenRoute.DeveloperSettings,
        Icons.Default.Build
    )
    val surfaceBg = ChipDefaults.chipColors(backgroundColor = MaterialTheme.colors.surface)
    val primaryBg = ChipDefaults.chipColors(backgroundColor = MaterialTheme.colors.primary)

    ScalingLazyColumnWithRotary(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colors.background),
        verticalArrangement = Arrangement.spacedBy(4.dp, alignment = Alignment.CenterVertically),
        state = state,
        autoCentering = AutoCenteringParams(0)
    ) {
        val menuItemModifier = Modifier.fillMaxWidth()
        item(key = "settingsTitle") {
            Text(
                text = stringResource(R.string.title_activity_settings),
                textAlign = TextAlign.Center
            )
        }
        item(key = "settingsManageTrips") {
            Chip(
                modifier = menuItemModifier,
                onClick = itemManageTrips.clickHandler,
                label = {
                    Text(text = itemManageTrips.name, maxLines = 1)
                },
                colors = primaryBg,
                icon = {
                    Icon(
                        imageVector = itemManageTrips.icon,
                        contentDescription = itemManageTrips.name,
                        modifier = iconModifier
                    )
                }
            )
        }
        item(key = "settingsScheduleTrip") {
            val scheduleIsActive = model.scheduledTrip.isScheduleActive()
            Chip(
                modifier = menuItemModifier,
                onClick = itemScheduleTrip.clickHandler,
                label = {
                    Text(text = itemScheduleTrip.name, maxLines = 1)
                },
                secondaryLabel = if (scheduleIsActive) {
                    {
                        AutoscrollText(
                            text = model.scheduledTrip!!.print(LocalContext.current)
                        )
                    }
                } else null,
                colors = primaryBg,
                icon = {
                    Icon(
                        imageVector = itemScheduleTrip.icon,
                        contentDescription = itemScheduleTrip.name,
                        modifier = iconModifier
                    )
                }
            )
        }
        item(key = "settingsTransitModes") {
            Chip(
                modifier = menuItemModifier,
                onClick = itemModes.clickHandler,
                label = {
                    Text(text = itemModes.name, maxLines = 1)
                },
                secondaryLabel = {
                    getIncludedModes(model.excludedModes).take(6)
                        .forEach {
                            TransportIcon(
                                mode = it
                            )
                        }
                },
                colors = primaryBg,
                icon = {
                    Icon(
                        imageVector = itemModes.icon,
                        contentDescription = itemModes.name,
                        modifier = iconModifier
                    )
                }
            )
        }
        item(key = "settingsRefresh") {
            Chip(
                modifier = menuItemModifier,
                onClick = itemRefresh.clickHandler,
                label = {
                    Text(text = itemRefresh.name, maxLines = 1)
                },
                secondaryLabel = {
                    model.refreshInterval?.let {
                        refreshIntervals[it]
                    }?.let {
                        Text(text = it, maxLines = 1)
                    }
                },
                colors = primaryBg,
                icon = {
                    Icon(
                        imageVector = itemRefresh.icon,
                        contentDescription = itemRefresh.name,
                        modifier = iconModifier
                    )
                }
            )
        }
        item(key = "settingsFares") {
            Chip(
                modifier = menuItemModifier,
                onClick = itemFares.clickHandler,
                label = {
                    Text(text = itemFares.name, maxLines = 1)
                },
                secondaryLabel = {
                    Text(text = model.fareType.label, maxLines = 1)
                },
                colors = primaryBg,
                icon = {
                    Icon(
                        imageVector = itemFares.icon,
                        contentDescription = itemFares.name,
                        modifier = iconModifier
                    )
                }
            )
        }
        item(key = "settingsHelp") {
            Chip(
                modifier = menuItemModifier,
                onClick = itemHelp.clickHandler,
                label = {
                    Text(text = itemHelp.name, maxLines = 1)
                },
                colors = primaryBg,
                icon = {
                    Icon(
                        imageVector = itemHelp.icon,
                        contentDescription = itemHelp.name,
                        modifier = iconModifier
                    )
                }
            )
        }
        if (BuildConfig.DEBUG) {
            item(key = "settingsDeveloper") {
                Chip(
                    modifier = menuItemModifier,
                    onClick = itemDeveloper.clickHandler,
                    label = {
                        Text(text = itemDeveloper.name, maxLines = 1)
                    },
                    colors = primaryBg,
                    icon = {
                        Icon(
                            imageVector = itemDeveloper.icon,
                            contentDescription = itemDeveloper.name,
                            modifier = iconModifier
                        )
                    }
                )
            }
        }
        item(key = "appVersionInfo") {
            Chip(
                modifier = menuItemModifier,
                icon = {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Info",
                        modifier = iconModifier
                    )
                },
                label = {
                    Text("About")
                },
                secondaryLabel = {
                    Text(
                        text = listOfNotNull(
                            "v${BuildConfig.VERSION_NAME}",
                            "(Debug)".takeIf { BuildConfig.DEBUG }
                        )
                            .joinToString(" "),
                        maxLines = 1
                    )
                },
                colors = surfaceBg,
                onClick = { }
            )
        }
    }
}

class RemoteUnavailableException(
    val status: Int
) : RuntimeException("Remote activity unavailable")

suspend fun launchHelp(context: Context) {
    val url = "https://samleatherdale.com/tripwatch/help"
    val helper = RemoteActivityHelper(context)
    val intent = Intent(Intent.ACTION_VIEW).apply {
        data = Uri.parse(url)
        addCategory(Intent.CATEGORY_BROWSABLE)
    }

    try {
        helper.availabilityStatus.collect {
            if (it == RemoteActivityHelper.STATUS_UNAVAILABLE || it == RemoteActivityHelper.STATUS_TEMPORARILY_UNAVAILABLE) {
                throw RemoteUnavailableException(it)
            } else {
                helper.startRemoteActivity(intent).asDeferred().await()
                Toast.makeText(context, "Opening help on phone", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    } catch (e: Throwable) {
        Log.e("MainSettingsScreen", "Failed to start remote activity", e)
        if (e !is RemoteUnavailableException) {
            recordException(e)
        }
        // Try to start the activity locally
        try {
            context.startActivity(intent)
        } catch (e: Throwable) {
            recordException(e)
            Log.e("MainSettingsScreen", "Failed to start local activity", e)
            Toast.makeText(context, "Unable to open help on phone or watch", Toast.LENGTH_SHORT)
                .show()
        }
    }
}

@WearPreview
@Composable
private fun LandingScreenPreview() {
    val navController = rememberSwipeDismissableNavController()
    AppTheme {
        MainSettingsScreen(
            state = rememberScalingLazyListState(),
            model = MockSettingsViewModel(),
            navController = navController,
        )
    }
}
