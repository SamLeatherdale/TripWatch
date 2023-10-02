package com.samleatherdale.tripwatch.wear.ui.activity.settings

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.navigation.composable
import com.google.android.horologist.annotations.ExperimentalHorologistApi
import com.google.android.horologist.compose.navscaffold.WearNavScaffold
import com.google.android.horologist.compose.navscaffold.scrollable
import com.samleatherdale.tripwatch.common.model.StopSelectType
import com.samleatherdale.tripwatch.common.model.TripStopType
import com.samleatherdale.tripwatch.wear.ui.components.columnStartCentered
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme

@OptIn(ExperimentalHorologistApi::class)
@Composable
fun SettingsRouter(
    navController: NavHostController,
    model: SettingsViewModel,
    onClose: () -> Unit
) {
    AppTheme {
        WearNavScaffold(
            navController = navController,
            startDestination = model.startRoute,
            modifier = Modifier.background(MaterialTheme.colors.background),
        ) {
            scrollable(
                route = SettingsScreenRoute.Landing.route,
                columnStateFactory = columnStartCentered
            ) {
                MainSettingsScreen(
                    model = model,
                    navController = navController,
                    onClose = onClose,
                    state = it.scrollableState
                )
            }

            scrollable(
                route = SettingsScreenRoute.ManageTrips.route,
                columnStateFactory = columnStartCentered
            ) {
                ManageTripsScreen(
                    model = model,
                    navController = navController,
                    state = it.scrollableState
                )
            }

            scrollable(
                route = "${SettingsScreenRoute.SelectStop.route}/{selectType}/{stopIdx}/{stopType}",
                columnStateFactory = columnStartCentered
            ) { context ->
                val selectTypeStr = context.arguments?.getString("selectType")
                val stopTypeStr = context.arguments?.getString("stopType")
                val stopIdx = context.arguments?.getString("stopIdx", "0")?.toIntOrNull() ?: 0
                val selectType = StopSelectType.valueOf(selectTypeStr ?: "")
                val stopType = TripStopType.valueOf(stopTypeStr ?: "")
                StopSelectionScreen(
                    state = context.scrollableState,
                    label = stopType.getLabel(stopIdx),
                    onValueEnter = {
                        model.getStops(it)
                    },
                    onSelect = {
                        model.selectStop(selectType, stopIdx, it)
                        navController.popBackStack(
                            route = SettingsScreenRoute.ManageTrips.route,
                            inclusive = false
                        )
                    },
                    model = model
                )
            }

            scrollable(
                route = SettingsScreenRoute.Modes.route,
                columnStateFactory = columnStartCentered
            ) {
                ModeSelectionScreen(
                    state = it.scrollableState,
                    excludedModes = model.excludedModes,
                    onChange = { mode, on ->
                        model.setTripMode(mode, on)
                    }
                )
            }

            scrollable(
                route = SettingsScreenRoute.Fare.route,
                columnStateFactory = columnStartCentered
            ) {
                FareSelectionScreen(
                    state = it.scrollableState,
                    fare = model.fareType,
                    onChange = { fare ->
                        model.setFare(fare)
                    }
                )
            }

            scrollable(
                route = SettingsScreenRoute.ScheduleTrip.route,
                columnStateFactory = columnStartCentered
            ) {
                ScheduleTripScreen(
                    navController = navController,
                    state = it.scrollableState,
                    scheduledTrip = model.scheduledTrip,
                    onChange = {
                        model.setScheduledTripSettings(it)
                    }
                )
            }


            composable(
                route = SettingsScreenRoute.ScheduleDate.route,
            ) {
                ScheduleDateScreen(
                    onChange = {
                        model.setScheduleDate(it)
                        navController.popBackStack(
                            route = SettingsScreenRoute.ScheduleTrip.route,
                            inclusive = false
                        )
                    },
                    date = model.scheduledTrip?.date
                )
            }

            composable(
                route = SettingsScreenRoute.ScheduleTime.route,
            ) {
                ScheduleTimeScreen(
                    onChange = {
                        model.setScheduledTime(it)
                        navController.popBackStack(
                            route = SettingsScreenRoute.ScheduleTrip.route,
                            inclusive = false
                        )
                    },
                    time = model.scheduledTrip?.time
                )
            }
        }
    }
}