package com.samleatherdale.tripwatch.wear.ui.activity.main

import android.os.Bundle
import android.util.Log
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.navigation.NavHostController
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.navigation.composable
import com.google.android.horologist.annotations.ExperimentalHorologistApi
import com.google.android.horologist.compose.layout.ScalingLazyColumnDefaults
import com.google.android.horologist.compose.layout.ScalingLazyColumnState
import com.google.android.horologist.compose.navscaffold.WearNavScaffold
import com.google.android.horologist.compose.navscaffold.scrollable
import com.samleatherdale.tripwatch.common.model.AlarmSettings
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.wear.ui.components.RefreshTimer
import com.samleatherdale.tripwatch.wear.ui.components.columnStartCentered

@OptIn(ExperimentalHorologistApi::class)
@Composable
fun WearAppRouter(startRoute: String?, navHostController: NavHostController, model: TripViewModel) {
    LaunchedEffect(Unit) {
        startRoute?.let { navHostController.navigate(route = it) }
        model.asyncInit()
    }
    @Composable
    fun RefreshSpinner() {
        if (model.isAmbient()) return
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
            route = MainActivityRoute.Main.route,
            inclusive = false
        )
    }

    fun onStartTrip(trip: TripPlannerJourney?) {
        model.toggleIsNavigation(trip != null, trip)
        navHostController.popBackStack(
            route = MainActivityRoute.Main.route,
            inclusive = false
        )
    }

    fun goBack() {
        try {
            navHostController.popBackStack()
        } catch (e: IllegalArgumentException) {
            Log.e("No Back Stack", e.toString())
            navHostController.navigate(MainActivityRoute.Main.route)
        }
    }

    fun getFromContextArgs(arguments: Bundle?): MainActivityParams {
        val tripId = arguments?.getString("tripId")
        val legIdx = arguments?.getString("legIdx", null)?.toIntOrNull()
        val stopId = arguments?.getString("stopId", "")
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

    if (model.isAmbient() &&
        !MainActivityRoute.showInAmbient(navHostController.currentDestination?.route)
    ) {
        Scaffold(
            timeText = { TimeText() }
        ) {
            MainTripViewScreen(model = model, navHostController = navHostController)
        }
        return
    }

    WearNavScaffold(
        navController = navHostController,
        startDestination = MainActivityRoute.Main.route,
        timeText = { modifier ->
            val timeModifier = modifier.takeIf {
                LocalContext.current.resources.configuration.isScreenRound
            } ?: modifier.padding(top = 4.dp)
            TimeText(modifier = timeModifier)
        }
    ) {
        composable(route = MainActivityRoute.Main.route) {
            RefreshSpinner()
            MainTripViewScreen(model = model, navHostController = navHostController)
        }
        scrollable(
            route = MainActivityRoute.TripList.route,
            columnStateFactory = columnStartCentered
        ) { context ->
            RefreshSpinner()
            TripListScreen(
                model = model,
                state = context.scrollableState,
                onSelectTrip = { onSelectTrip(it) },
                onViewTrip = {
                    navHostController.navigate(route = MainActivityRoute.TripDetails.buildRoute(it.getId()))
                }
            )
        }

        scrollable(
            route = "${MainActivityRoute.TripDetails.route}/{tripId}",
            columnStateFactory = columnStartCentered,
            arguments = listOf(MainActivityParams.tripId),
        ) { context ->
            val params = getFromContextArgs(context.arguments)
            val trip = params.trip
            if (trip == null) {
                goBack()
            } else {
                TripDetailsScreen(
                    state = context.scrollableState,
                    model = model,
                    trip = trip,
                    onSelectTrip = { onSelectTrip(it) },
                    onStartTrip = { onStartTrip(it) },
                    onViewLeg = {
                        navHostController.navigate(
                            route = MainActivityRoute.LegDetails.buildRoute(
                                trip.getId(),
                                it.legIndex
                            )
                        )
                    },
                    alarm = model.getPendingAlarm(trip.getId(), null)?.takeIf { it.isActive },
                    onScheduleAlarm = {
                        navHostController.navigate(
                            route = MainActivityRoute.ScheduleAlarm.buildRoute(trip.getId(), null)
                        )
                    }
                )
            }
        }

        scrollable(
            route = "${MainActivityRoute.LegDetails.route}/{tripId}/{legIdx}",
            columnStateFactory = columnStartCentered,
            arguments = listOf(MainActivityParams.tripId, MainActivityParams.legIdx),
        ) { context ->
            val params = getFromContextArgs(context.arguments)
            val trip = params.trip
            val leg = params.leg
            if (trip == null || leg == null) {
                Log.v("LegDetailsScreen", "Trip or leg is null")
                goBack()
            } else {
                LegDetailsScreen(
                    state = context.scrollableState,
                    leg = leg,
                    onViewStops = {
                        navHostController.navigate(
                            route = MainActivityRoute.StopList.buildRoute(
                                trip.getId(),
                                leg.legIndex
                            )
                        )
                    },
                    onViewAlerts = {
                        navHostController.navigate(
                            route = MainActivityRoute.AlertList.buildRoute(
                                trip.getId(),
                                leg.legIndex
                            )
                        )
                    },
                    alarm = model.getPendingAlarm(trip.getId(), params.legIdx)
                        ?.takeIf { it.isActive },
                    onScheduleAlarm = {
                        navHostController.navigate(
                            route = MainActivityRoute.ScheduleAlarm.buildRoute(
                                trip.getId(),
                                leg.legIndex
                            )
                        )
                    }
                )
            }
        }

        scrollable(
            route = "${MainActivityRoute.StopList.route}/{tripId}/{legIdx}",
            columnStateFactory = columnStartCentered,
            arguments = listOf(MainActivityParams.tripId, MainActivityParams.legIdx),
        ) { context ->
            val params = getFromContextArgs(context.arguments)
            val trip = params.trip
            val leg = params.leg
            if (trip == null || leg == null) {
                Log.v("StopListScreen", "Trip or leg is null")
                goBack()
            } else {
                StopListScreen(
                    state = context.scrollableState,
                    model = model,
                    leg = leg,
                    onViewStop = {
                        navHostController.navigate(
                            route = MainActivityRoute.StopDetails.buildRoute(
                                trip.getId(),
                                leg.legIndex,
                                it.id
                            )
                        )
                    }
                )
            }
        }

        scrollable(
            route = "${MainActivityRoute.StopDetails.route}/{tripId}/{legIdx}/{stopId}",
            columnStateFactory = columnStartCentered,
            arguments = listOf(
                MainActivityParams.tripId,
                MainActivityParams.legIdx,
                MainActivityParams.stopId
            ),
        ) { context ->
            val params = getFromContextArgs(context.arguments)
            val stop = params.stop
            if (stop == null) {
                Log.v("StopDetailsScreen", "Stop is null")
                goBack()
            } else {
                StopDetailsScreen(
                    state = context.scrollableState,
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
                            route = MainActivityRoute.Main.route,
                            inclusive = false
                        )
                    }
                )
            }
        }

        scrollable(
            route = "${MainActivityRoute.AlertList.route}/{tripId}/{legIdx}",
            columnStateFactory = columnStartCentered,
            arguments = listOf(MainActivityParams.tripId, MainActivityParams.legIdx),
        ) { context ->
            val params = getFromContextArgs(context.arguments)
            val trip = params.trip
            val leg = params.leg
            if (trip == null || leg == null) {
                Log.v("AlertListScreen", "Trip or leg is null")
                goBack()
            } else {
                AlertListScreen(
                    state = context.scrollableState,
                    leg = leg,
                    onViewAlert = {
                        navHostController.navigate(
                            route = MainActivityRoute.AlertDetails.buildRoute(
                                trip.getId(),
                                leg.legIndex,
                                it.id
                            )
                        )
                    }
                )
            }
        }

        scrollable(
            route = "${MainActivityRoute.AlertDetails.route}/{tripId}/{legIdx}/{alertId}",
            columnStateFactory = ScalingLazyColumnDefaults.scalingLazyColumnDefaults(
                rotaryMode = ScalingLazyColumnState.RotaryMode.Scroll,
                initialCenterIndex = 0
            ),
            arguments = listOf(
                MainActivityParams.tripId,
                MainActivityParams.legIdx,
                MainActivityParams.alertId
            ),
        ) { context ->
            val params = getFromContextArgs(context.arguments)
            val leg = params.leg
            val alertId = context.arguments?.getString("alertId")
            val alert = leg?.getAlerts()?.firstOrNull { it.id == alertId }
            if (alert == null) {
                Log.v("AlertDetailsScreen", "Alert is null")
                goBack()
            } else {
                AlertDetailsScreen(
                    state = context.scrollableState,
                    alert = alert
                )
            }
        }

        scrollable(
            route = "${MainActivityRoute.ScheduleAlarm.route}/{tripId}?legIdx={legIdx}",
            columnStateFactory = columnStartCentered,
            arguments = listOf(MainActivityParams.tripId, MainActivityParams.legIdxOptional),
        ) { context ->
            val params = getFromContextArgs(context.arguments)
            val trip = params.trip
            if (trip == null) {
                Log.v("ScheduleAlarmScreen", "Trip is null")
                goBack()
            } else {
                ScheduleAlarmScreen(
                    state = context.scrollableState,
                    alarm = model.getPendingAlarm(trip.getId(), params.legIdx),
                    isLeg = params.legIdx != null,
                    supportsExactAlarm = model.supportsExactAlarm(),
                    onChange = { model.saveAlarm(it) },
                    onSetTime = {
                        model.getNotificationPermission {
                            navHostController.navigate(
                                route = MainActivityRoute.SetAlarmTime.buildRoute(
                                    trip.getId(),
                                    params.legIdx
                                )
                            )
                        }
                    },
                )
            }
        }

        composable(
            route = "${MainActivityRoute.SetAlarmTime.route}/{tripId}?legIdx={legIdx}",
            arguments = listOf(MainActivityParams.tripId, MainActivityParams.legIdxOptional),
        ) { context ->
            val params = getFromContextArgs(context.arguments)
            val trip = params.trip
            val alarm = trip?.getId()?.let { model.getPendingAlarm(it, params.legIdx) }
            if (trip == null) {
                Log.v("SetAlarmTimeScreen", "Trip or alarm is null")
                goBack()
            } else {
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

        composable(
            route = "${MainActivityRoute.RingAlarm.route}/{alarmId}",
            arguments = listOf(MainActivityParams.alarmId),
        ) { context ->
            val alarmId = context.arguments?.getString("alarmId")
            // Fetch alarm even if it has already fired
            val alarm = model.alarms.firstOrNull {
                it.alarmId == alarmId
            }
            if (alarm == null) {
                Log.v("RingAlarmScreen", "Alarm is null")
                goBack()
            } else {
                RingAlarmScreen(
                    alarm = alarm,
                    onDismiss = {
                        navHostController.popBackStack()
                    },
                    isAmbient = model.isAmbient()
                )
            }
        }
    }
}