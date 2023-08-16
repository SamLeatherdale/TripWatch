package com.samleatherdale.tripwatch.wear.ui.activity.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.wear.compose.foundation.lazy.AutoCenteringParams
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.samleatherdale.tripwatch.common.icons.Commute
import com.samleatherdale.tripwatch.common.icons.PinLocation
import com.samleatherdale.tripwatch.common.icons.Schedule
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.getIncludedModes
import com.samleatherdale.tripwatch.common.model.isScheduleActive
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.ui.components.AutoscrollText
import com.samleatherdale.tripwatch.wear.ui.components.ChevronLabel
import com.samleatherdale.tripwatch.wear.ui.components.ScalingLazyColumnWithRotary
import com.samleatherdale.tripwatch.wear.ui.components.TransportIcon
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme

private val iconModifier = Modifier.size(24.dp)

@Composable
fun MainSettingsScreen(
    navController: NavHostController,
    state: ScalingLazyListState,
    model: SettingsViewModelInterface,
    onClose: () -> Unit
) {
    val itemManageTrips = SettingsMenuItem.create(
        navController = navController,
        R.string.label_manage_trips,
        SettingsScreenRoute.ManageTrips,
        PinLocation
    )
    val itemModes = SettingsMenuItem.create(
        navController = navController,
        R.string.label_modes,
        SettingsScreenRoute.Modes,
        Commute
    )
    val itemScheduleTrip = SettingsMenuItem.create(
        navController = navController,
        R.string.label_schedule_trip,
        SettingsScreenRoute.ScheduleTrip,
        Schedule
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
        val route = navController.currentDestination?.route ?: ""
        item(key = "settingsClose") {
            Chip(
                modifier = menuItemModifier,
                label = { Text(text = "Back to home", maxLines = 1) },
                colors = surfaceBg,
                icon = {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Close",
                        modifier = iconModifier
                    )
                },
                onClick = onClose
            )
        }
        item(key = "settingsManageTrips") {
            Chip(
                modifier = menuItemModifier,
                onClick = itemManageTrips.clickHandler,
                label = {
                    ChevronLabel {
                        Text(text = itemManageTrips.name, maxLines = 1)
                    }
                },
                secondaryLabel = {
                    Text(text = stringResource(R.string.label_subtitle_manage_trips), maxLines = 1)
                },
                colors = surfaceBg,
                icon = {
                    Icon(
                        imageVector = itemManageTrips.icon,
                        contentDescription = itemManageTrips.name,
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
                    ChevronLabel {
                        Text(text = itemModes.name, maxLines = 1)
                    }
                },
                secondaryLabel = {
                    getIncludedModes(model.excludedModes).filterNot { it == TransportMode.SCHOOL_BUS }
                        .forEach {
                            TransportIcon(
                                mode = it
                            )
                        }
                },
                colors = surfaceBg,
                icon = {
                    Icon(
                        imageVector = itemModes.icon,
                        contentDescription = itemModes.name,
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
                    ChevronLabel {
                        Text(text = itemScheduleTrip.name, maxLines = 1)
                    }
                },
                secondaryLabel = if (scheduleIsActive) {
                    {
                        AutoscrollText(
                            route = route,
                            text = model.scheduledTrip!!.print(LocalContext.current)
                        )
                    }
                } else null,
                colors = if (scheduleIsActive) primaryBg else surfaceBg,
                icon = {
                    Icon(
                        imageVector = itemScheduleTrip.icon,
                        contentDescription = itemScheduleTrip.name,
                        modifier = iconModifier
                    )
                }
            )
        }
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun LandingScreenPreview() {
    val navController = rememberSwipeDismissableNavController()
    AppTheme {
        MainSettingsScreen(
            state = rememberScalingLazyListState(),
            model = MockSettingsViewModel(),
            navController = navController,
            onClose = { }
        )
    }
}