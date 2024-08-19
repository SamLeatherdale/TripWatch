package com.samleatherdale.tripwatch.wear.ui.activity.settings

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import com.google.android.horologist.compose.layout.AppScaffold
import com.google.android.horologist.compose.layout.ScreenScaffold
import com.samleatherdale.tripwatch.common.model.StopSelectType
import com.samleatherdale.tripwatch.common.model.TripStopType
import com.samleatherdale.tripwatch.wear.ui.components.listStartCentered
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme

@Composable
fun SettingsRouter(
    navController: NavHostController,
    model: SettingsViewModel,
    onClose: () -> Unit
) {
    AppTheme {
        AppScaffold {
            SwipeDismissableNavHost(
                navController = navController,
                startDestination = model.startRoute,
            ) {
                composable(
                    route = SettingsScreenRoute.Landing.route,
                ) {
                    val scrollableState = listStartCentered()
                    ScreenScaffold(scrollState = scrollableState) {
                        MainSettingsScreen(
                            model = model,
                            navController = navController,
                            onClose = onClose,
                            state = scrollableState
                        )
                    }
                }

                composable(
                    route = SettingsScreenRoute.ManageTrips.route,
                ) {
                    val scrollableState = listStartCentered()
                    ScreenScaffold(scrollState = scrollableState) {
                        ManageTripsScreen(
                            model = model,
                            navController = navController,
                            state = scrollableState
                        )
                    }
                }

                composable(
                    route = "${SettingsScreenRoute.SelectStop.route}/{selectType}/{stopIdx}/{stopType}",
                ) { context ->
                    val selectTypeStr = context.arguments?.getString("selectType")
                    val stopTypeStr = context.arguments?.getString("stopType")
                    val stopIdx = context.arguments?.getString("stopIdx", "0")?.toIntOrNull() ?: 0
                    val selectType = StopSelectType.valueOf(selectTypeStr ?: "")
                    val stopType = TripStopType.valueOf(stopTypeStr ?: "")
                    val scrollableState = listStartCentered()
                    ScreenScaffold(scrollState = scrollableState) {
                        StopSelectionScreen(
                            state = scrollableState,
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
                }

                composable(
                    route = SettingsScreenRoute.Modes.route,
                ) {
                    val scrollableState = listStartCentered()
                    ScreenScaffold(scrollState = scrollableState) {
                        ModeSelectionScreen(
                            state = scrollableState,
                            excludedModes = model.excludedModes,
                            onChange = { mode, on ->
                                model.setTripMode(mode, on)
                            }
                        )
                    }
                }

                composable(
                    route = SettingsScreenRoute.Fare.route,
                ) {
                    val scrollableState = listStartCentered()
                    ScreenScaffold(scrollState = scrollableState) {
                        FareSelectionScreen(
                            state = scrollableState,
                            fare = model.fareType,
                            onChange = { fare ->
                                model.setFare(fare)
                            }
                        )
                    }
                }

                composable(
                    route = SettingsScreenRoute.ScheduleTrip.route,
                ) {
                    val scrollableState = listStartCentered()
                    ScreenScaffold(scrollState = scrollableState) {
                        ScheduleTripScreen(
                            navController = navController,
                            state = scrollableState,
                            scheduledTrip = model.scheduledTrip,
                            onChange = {
                                model.setScheduledTripSettings(it)
                            }
                        )
                    }
                }


                composable(
                    route = SettingsScreenRoute.ScheduleDate.route,
                ) {
                    ScreenScaffold {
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
                }

                composable(
                    route = SettingsScreenRoute.ScheduleTime.route,
                ) {
                    ScreenScaffold {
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
    }
}