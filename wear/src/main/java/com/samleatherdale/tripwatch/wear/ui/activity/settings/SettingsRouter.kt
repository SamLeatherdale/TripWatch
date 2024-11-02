package com.samleatherdale.tripwatch.wear.ui.activity.settings

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.toRoute
import com.google.android.horologist.compose.layout.AppScaffold
import com.google.android.horologist.compose.layout.ScreenScaffold
import com.google.android.horologist.compose.nav.SwipeDismissableNavHost
import com.google.android.horologist.compose.nav.composable
import com.samleatherdale.tripwatch.wear.BackgroundRefreshWorker
import com.samleatherdale.tripwatch.wear.ui.components.listStartCentered
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme

@Composable
fun SettingsRouter(
    navController: NavHostController,
    model: SettingsViewModel,
    startRoute: SettingsScreenRoute,
) {
    AppTheme {
        AppScaffold {
            SwipeDismissableNavHost(
                navController = navController,
                startDestination = startRoute,
            ) {
                composable<SettingsScreenRoute.Landing> {
                    val scrollableState = listStartCentered()
                    ScreenScaffold(scrollState = scrollableState) {
                        MainSettingsScreen(
                            model = model,
                            navController = navController,
                            state = scrollableState
                        )
                    }
                }

                composable<SettingsScreenRoute.ManageTrips> {
                    val scrollableState = listStartCentered()
                    ScreenScaffold(scrollState = scrollableState) {
                        ManageTripsScreen(
                            model = model,
                            navController = navController,
                            state = scrollableState
                        )
                    }
                }

                composable<SettingsScreenRoute.SelectStop> { context ->
                    val selectStop = context.toRoute<SettingsScreenRoute.SelectStop>()
                    val stopIdx = selectStop.stopIdx
                    val scrollableState = listStartCentered()
                    ScreenScaffold(scrollState = scrollableState) {
                        StopSelectionScreen(
                            state = scrollableState,
                            label = selectStop.stopType.getLabel(stopIdx),
                            onValueEnter = {
                                model.getStops(it)
                            },
                            onSelect = {
                                model.selectStop(selectStop.selectType, stopIdx, it)
                                navController.popBackStack(
                                    route = SettingsScreenRoute.ManageTrips,
                                    inclusive = false
                                )
                            },
                            model = model
                        )
                    }
                }

                composable<SettingsScreenRoute.ScheduleTrip> {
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

                composable<SettingsScreenRoute.ScheduleDate> {
                    ScreenScaffold {
                        ScheduleDateScreen(
                            onChange = {
                                model.setScheduleDate(it)
                                navController.popBackStack(
                                    route = SettingsScreenRoute.ScheduleTrip,
                                    inclusive = false
                                )
                            },
                            date = model.scheduledTrip?.date
                        )
                    }
                }

                composable<SettingsScreenRoute.ScheduleTime> {
                    ScreenScaffold {
                        ScheduleTimeScreen(
                            onChange = {
                                model.setScheduledTime(it)
                                navController.popBackStack(
                                    route = SettingsScreenRoute.ScheduleTrip,
                                    inclusive = false
                                )
                            },
                            time = model.scheduledTrip?.time
                        )
                    }
                }

                composable<SettingsScreenRoute.Modes> {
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

                composable<SettingsScreenRoute.Refresh> {
                    val scrollableState = listStartCentered()
                    ScreenScaffold(scrollState = scrollableState) {
                        RefreshSettingsScreen(
                            state = scrollableState,
                            refreshInterval = model.refreshInterval,
                            onChange = {
                                model.setRefresh(it)
                                BackgroundRefreshWorker.scheduleOrCancel(it)
                            }
                        )
                    }
                }

                composable<SettingsScreenRoute.Fare> {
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

                composable<SettingsScreenRoute.DeveloperSettings> {
                    val scrollableState = listStartCentered()
                    ScreenScaffold(scrollState = scrollableState) {
                        DeveloperSettingsScreen(
                            state = scrollableState,
                            model = model
                        )
                    }
                }
            }
        }
    }
}