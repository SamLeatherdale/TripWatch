package com.samleatherdale.tripwatch.wear.ui.activity.main

import android.util.Log
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.zIndex
import androidx.navigation.NavHostController
import androidx.navigation.toRoute
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.TimeText
import com.google.android.horologist.compose.ambient.LocalAmbientState
import com.google.android.horologist.compose.layout.AppScaffold
import com.google.android.horologist.compose.layout.ScreenScaffold
import com.google.android.horologist.compose.nav.SwipeDismissableNavHost
import com.google.android.horologist.compose.nav.composable
import com.samleatherdale.tripwatch.common.model.AlarmSettings
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.wear.AlarmRingService
import com.samleatherdale.tripwatch.wear.WearApp
import com.samleatherdale.tripwatch.wear.ui.components.RefreshTimer
import com.samleatherdale.tripwatch.wear.ui.components.listStartCentered

@Composable
fun WearAppRouter(
    startRoute: MainActivityRoute?,
    navHostController: NavHostController,
    model: TripViewModel,
) {
    val ambientState = LocalAmbientState.current
    LaunchedEffect(Unit) {
        startRoute?.let { navHostController.navigate(route = it) }
        model.asyncInit()
    }
    @Composable
    fun RefreshSpinner() {
        if (ambientState.isAmbient) return
        RefreshTimer(
            lastRefresh = model.lastRefresh,
            elapsed = model.getElapsedSinceRefresh(),
            durationMillis = REFRESH_INTERVAL_MS,
            isLoading = model.isLoading,
            modifier = Modifier
                .fillMaxSize()
                .zIndex(1f)
        )
    }

    fun onSelectTrip(trip: TripPlannerJourney?) {
        model.selectTrip(trip)
        navHostController.popBackStack(
            route = MainActivityRoute.Main,
            inclusive = false
        )
    }

    fun goBack() {
        try {
            navHostController.popBackStack()
        } catch (e: IllegalArgumentException) {
            Log.e("No Back Stack", e.toString())
            navHostController.navigate(MainActivityRoute.Main)
        }
    }

    fun getFromContextArgs(
        tripId: String?,
        legIdx: Int? = null,
        stopId: String? = null
    ): MainActivityParams {
        val trip = if (!tripId.isNullOrEmpty()) model.getTripById(tripId) else null
        val leg = legIdx?.let { trip?.getLegByIndex(it) }
        val stop = leg?.let { it.stopSequence.firstOrNull { stop -> stop.id == stopId } }
        return MainActivityParams(
            tripId = tripId,
            trip = trip,
            legIdx = legIdx,
            leg = leg,
            stopId = stopId,
            stop = stop
        )
    }

    if (ambientState.isAmbient && (navHostController.currentDestination?.route?.let {
            !MainActivityRoute.showInAmbient(it)
        } != false) // Show if no route, or route does not show in ambient
    ) {
        Scaffold(
            timeText = { TimeText() }
        ) {
            MainTripViewScreen(
                model = model,
                navHostController = navHostController,
            )
        }
        return
    }

    AppScaffold {
        SwipeDismissableNavHost(
            navController = navHostController,
            startDestination = MainActivityRoute.Main,
        ) {
            composable<MainActivityRoute.Main> {
                ScreenScaffold {
                    RefreshSpinner()
                    MainTripViewScreen(
                        model = model,
                        navHostController = navHostController,
                    )
                }
            }
            composable<MainActivityRoute.TripList> {
                val scrollableState = listStartCentered()
                ScreenScaffold(scrollState = scrollableState) {
                    RefreshSpinner()
                    TripListScreen(
                        model = model,
                        state = scrollableState,
                        onSelectTrip = { onSelectTrip(it) },
                        onViewTrip = {
                            navHostController.navigate(
                                route = MainActivityRoute.TripDetails(
                                    tripId = it.getId()
                                )
                            )
                        }
                    )
                }

            }

            composable<MainActivityRoute.TripDetails> { context ->
                val tripDetails = context.toRoute<MainActivityRoute.TripDetails>()
                val params = getFromContextArgs(tripDetails.tripId)
                val trip = params.trip
                if (trip == null) {
                    goBack()
                } else {
                    val scrollableState = listStartCentered()
                    ScreenScaffold(scrollState = scrollableState) {
                        TripDetailsScreen(
                            model = model,
                            trip = trip,
                            onSelectTrip = { onSelectTrip(it) },
                            onViewLeg = {
                                navHostController.navigate(
                                    route = MainActivityRoute.LegDetails(
                                        tripId = trip.getId(),
                                        legIdx = it.legIndex
                                    )
                                )
                            },
                            alarm = model.getPendingAlarm(trip.getId(), null)
                                ?.takeIf { it.isActive },
                            onScheduleAlarm = {
                                navHostController.navigate(
                                    route = MainActivityRoute.ScheduleAlarm(
                                        tripId = trip.getId(),
                                        legIdx = null
                                    )
                                )
                            },
                            state = scrollableState
                        )
                    }
                }
            }

            composable<MainActivityRoute.LegDetails> { context ->
                val legDetails = context.toRoute<MainActivityRoute.LegDetails>()
                val params = getFromContextArgs(legDetails.tripId, legDetails.legIdx)
                val trip = params.trip
                val leg = params.leg
                if (trip == null || leg == null) {
                    Log.v("LegDetailsScreen", "Trip or leg is null")
                    goBack()
                } else {
                    val scrollableState = listStartCentered()
                    ScreenScaffold(scrollState = scrollableState) {
                        LegDetailsScreen(
                            state = scrollableState,
                            leg = leg,
                            onViewStops = {
                                navHostController.navigate(
                                    route = MainActivityRoute.StopList(
                                        tripId = trip.getId(),
                                        legIdx = leg.legIndex
                                    )
                                )
                            },
                            onViewAlerts = {
                                navHostController.navigate(
                                    route = MainActivityRoute.AlertList(
                                        tripId = trip.getId(),
                                        legIdx = leg.legIndex
                                    )
                                )
                            },
                            alarm = model.getPendingAlarm(trip.getId(), params.legIdx)
                                ?.takeIf { it.isActive },
                            onScheduleAlarm = {
                                navHostController.navigate(
                                    route = MainActivityRoute.ScheduleAlarm(
                                        tripId = trip.getId(),
                                        legIdx = leg.legIndex.toString()
                                    )
                                )
                            }
                        )
                    }
                }
            }

            composable<MainActivityRoute.StopList> { context ->
                val stopList = context.toRoute<MainActivityRoute.StopList>()
                val params = getFromContextArgs(stopList.tripId, stopList.legIdx)
                val trip = params.trip
                val leg = params.leg
                if (trip == null || leg == null) {
                    Log.v("StopListScreen", "Trip or leg is null")
                    goBack()
                } else {
                    val scrollableState = listStartCentered()
                    ScreenScaffold(scrollState = scrollableState) {
                        StopListScreen(
                            state = scrollableState,
                            model = model,
                            leg = leg,
                            onViewStop = {
                                navHostController.navigate(
                                    route = MainActivityRoute.StopDetails(
                                        tripId = trip.getId(),
                                        legIdx = leg.legIndex,
                                        stopId = it.id
                                    )
                                )
                            }
                        )
                    }
                }
            }

            composable<MainActivityRoute.StopDetails> { context ->
                val stopDetails = context.toRoute<MainActivityRoute.StopDetails>()
                val params =
                    getFromContextArgs(stopDetails.tripId, stopDetails.legIdx, stopDetails.stopId)
                val stop = params.stop
                if (stop == null) {
                    Log.v("StopDetailsScreen", "Stop is null")
                    goBack()
                } else {
                    val scrollableState = listStartCentered()
                    ScreenScaffold(scrollState = scrollableState) {
                        StopDetailsScreen(
                            state = scrollableState,
                            model = model,
                            stop = stop,
                            onSelect = { stopType, stopIndex, selectedStop ->
                                model.saveCurrentTrip(
                                    model.getFreshCurrentTrip().applyStopUpdate(
                                        stopType,
                                        stopIndex,
                                        selectedStop
                                    )
                                )
                                model.addRecentStops(listOf(selectedStop))
                                navHostController.popBackStack(
                                    route = MainActivityRoute.Main,
                                    inclusive = false
                                )
                            }
                        )
                    }
                }
            }

            composable<MainActivityRoute.AlertList> { context ->
                val alertList = context.toRoute<MainActivityRoute.AlertList>()
                val params = getFromContextArgs(alertList.tripId, alertList.legIdx)
                val trip = params.trip
                val leg = params.leg
                if (trip == null || leg == null) {
                    Log.v("AlertListScreen", "Trip or leg is null")
                    goBack()
                } else {
                    val scrollableState = listStartCentered()
                    ScreenScaffold(scrollState = scrollableState) {
                        AlertListScreen(
                            state = scrollableState,
                            leg = leg,
                            onViewAlert = {
                                navHostController.navigate(
                                    route = MainActivityRoute.AlertDetails(
                                        tripId = trip.getId(),
                                        legIdx = leg.legIndex,
                                        alertId = it.id
                                    )
                                )
                            }
                        )
                    }
                }
            }

            composable<MainActivityRoute.AlertDetails> { context ->
                val alertDetails = context.toRoute<MainActivityRoute.AlertDetails>()
                val params = getFromContextArgs(alertDetails.tripId, alertDetails.legIdx)
                val leg = params.leg
                val alert = leg?.getAlerts()?.firstOrNull { it.id == alertDetails.alertId }
                if (alert == null) {
                    Log.v("AlertDetailsScreen", "Alert is null")
                    goBack()
                } else {
                    val scrollableState = rememberScalingLazyListState(
                        initialCenterItemIndex = 0
                    )
                    ScreenScaffold(scrollState = scrollableState) {
                        AlertDetailsScreen(
                            state = scrollableState,
                            alert = alert
                        )
                    }

                }
            }

            composable<MainActivityRoute.ScheduleAlarm> { context ->
                val scheduleAlarm = context.toRoute<MainActivityRoute.ScheduleAlarm>()
                val params =
                    getFromContextArgs(scheduleAlarm.tripId, scheduleAlarm.legIdx?.toIntOrNull())
                val trip = params.trip
                if (trip == null) {
                    Log.v("ScheduleAlarmScreen", "Trip is null")
                    goBack()
                } else {
                    val scrollableState = listStartCentered()
                    ScreenScaffold(scrollState = scrollableState) {
                        ScheduleAlarmScreen(
                            state = scrollableState,
                            alarm = model.getPendingAlarm(trip.getId(), params.legIdx),
                            isLeg = params.legIdx != null,
                            supportsExactAlarm = WearApp.getInstance().supportsExactAlarm(),
                            onChange = { model.saveAlarm(it) },
                            onRequestPermission = { callback ->
                                model.getNotificationPermission {
                                    WearApp.getInstance().openAlarmSettings()
                                    callback()
                                }
                            },
                            onSetTime = {
                                navHostController.navigate(
                                    route = MainActivityRoute.SetAlarmTime(
                                        tripId = trip.getId(),
                                        legIdx = params.legIdx?.toString()
                                    )
                                )
                            },
                        )
                    }
                }
            }

            composable<MainActivityRoute.SetAlarmTime> { context ->
                val setAlarmTime = context.toRoute<MainActivityRoute.SetAlarmTime>()
                val params =
                    getFromContextArgs(setAlarmTime.tripId, setAlarmTime.legIdx?.toIntOrNull())
                val trip = params.trip
                val alarm = trip?.getId()?.let { model.getPendingAlarm(it, params.legIdx) }
                if (trip == null) {
                    Log.v("SetAlarmTimeScreen", "Trip or alarm is null")
                    goBack()
                } else {
                    ScreenScaffold {
                        SetAlarmTimeScreen(
                            alarm = alarm ?: AlarmSettings().fromLastAlarm(model.lastAlarm),
                            trip = trip,
                            leg = params.leg,
                            onChange = {
                                model.saveAlarm(it)
                                navHostController.popBackStack()
                            },
                        )
                    }
                }
            }

            composable<MainActivityRoute.RingAlarm> { entry ->
                val ringAlarm = entry.toRoute<MainActivityRoute.RingAlarm>()
                val appContext = LocalContext.current
                // Fetch alarm even if it has already fired
                val alarm = model.alarms.firstOrNull {
                    it.alarmId == ringAlarm.alarmId
                }
                if (alarm == null) {
                    Log.v("RingAlarmScreen", "Alarm is null")
                    goBack()
                } else {
                    ScreenScaffold {
                        RingAlarmScreen(
                            alarm = alarm,
                            onDismiss = {
                                AlarmRingService.stop(appContext)
                                navHostController.popBackStack()
                            },
                            isAmbient = ambientState.isAmbient
                        )
                    }
                }
            }
        }
    }
}