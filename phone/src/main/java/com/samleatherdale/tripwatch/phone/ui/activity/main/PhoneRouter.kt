package com.samleatherdale.tripwatch.phone.ui.activity.main

import android.util.Log
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.google.android.horologist.datalayer.phone.PhoneDataLayerAppHelper

@Composable
fun PhoneRouter(
    navController: NavHostController,
    model: PhoneSettingsModel,
    onRemoteInstall: () -> Unit,
    isPhoneUpdateAvailable: Boolean = false,
    isPhoneUpdateDownloaded: Boolean = false,
    onUpdatePhone: () -> Unit = {},
    onPickFileLocal: () -> Unit,
    onPickFileWeb: () -> Unit,
    appHelper: PhoneDataLayerAppHelper,
) {
    val nodes by appHelper.connectedAndInstalledNodes.collectAsStateWithLifecycle(setOf())
    val isInstalled = nodes.isNotEmpty()
    val onConnect = {
        model.tryConnect()
    }

    fun goBackToManageTrips() {
        if (!navController.popBackStack(
                route = PhoneRoute.ManageTrips,
                inclusive = false
            )
        ) {
            if (model.payload != null) {
                // We should have data here because we waited for the payload to load
                navController.navigate(PhoneRoute.ManageTrips)
            } else {
                // This should never happen, but if it does, we should go back to the landing screen
                navController.goBackToLandingScreen()
            }
        }
    }
    NavHost(
        navController = navController,
        startDestination = PhoneRoute.LandingScreen,
    ) {
        composable<PhoneRoute.LandingScreen> {
            LaunchedEffect(Unit) {
                val startDestination = model.startDestination
                if (startDestination != null) {
                    navController.navigate(startDestination)
                    // Prevent an infinite loop every time we return to the start destination
                    model.startDestination = null
                }
            }
            LaunchedEffect(isInstalled) {
                if (isInstalled && model.startDestination == null) {
                    model.tryAutoConnect()
                }
            }
            LandingScreen(
                model = model,
                onConnect = onConnect,
                onRemoteInstall = onRemoteInstall,
                isInstalled = isInstalled,
                isPhoneUpdateAvailable = isPhoneUpdateAvailable,
                isPhoneUpdateDownloaded = isPhoneUpdateDownloaded,
                onUpdatePhone = onUpdatePhone,
            )
        }
        composable<PhoneRoute.ManageTrips>(
            // Keep exitTransition so opening SelectStop animates smoothly; disable
            // popEnterTransition to match SelectStop's instant close workaround.
            popEnterTransition = { EnterTransition.None },
        ) {
            LaunchedEffect(Unit) {
                if (model.payload == null) {
                    model.tryConnect()
                }
            }
            PhoneManageTripScreen(
                model = model,
                onEditStop = {
                    navController.navigate(it)
                },
                onImport = {
                    navController.navigate(PhoneRoute.ImportTripsStart)
                }
            )
        }
        // Workaround for androidx.core.locationbutton:locationbutton-compose 1.0.0-alpha01:
        // RemoteLocationButton sets SurfaceView.setZOrderOnTop(true) and only calls
        // LocationButtonSession.close() in onDispose, which waits until NavHost's exit
        // transition finishes (~700 ms). Keep the enter animation but disable exit transitions
        // so the remote overlay does not linger over ManageTrips on close.
        composable<PhoneRoute.SelectStop>(
            exitTransition = { ExitTransition.None },
            popExitTransition = { ExitTransition.None },
        ) { backStackEntry ->
            val selectStop = backStackEntry.toRoute<PhoneRoute.SelectStop>()
            val tripId = selectStop.tripId
            val stopIdx = selectStop.stopIdx

            val payload = model.payload
            val trip = payload?.let {
                if (tripId != null) {
                    it.savedTrips.firstOrNull { trip -> trip.getId() == tripId }
                } else {
                    it.currentTrip
                }
            }

            if (trip == null) {
                Log.w("PhoneRouter", "Trip or stop was null, returning to manage trips")
                LaunchedEffect(Unit) {
                    goBackToManageTrips()
                }
            }

            trip?.let {
                PhoneStopSelectionScreen(
                    model = model,
                    stopType = it.getStopType(stopIdx),
                    stopIdx = stopIdx,
                    onChange = { stop ->
                        goBackToManageTrips()
                        model.updateTrip(
                            it.applyStopUpdate(selectStop.stopType, stopIdx, stop),
                            tripId
                        )
                    },
                    onClose = {
                        goBackToManageTrips()
                    },
                    recentStops = payload.recentStops,
                )
            }

        }
        composable<PhoneRoute.ImportTripsStart> {
            PhoneTripImportStartScreen(
                onPickFileLocal = onPickFileLocal,
                onPickFileWeb = onPickFileWeb,
            )
        }
        composable<PhoneRoute.ImportTripsSelect> {
            PhoneTripImportSelectScreen(
                trips = model.tripViewImportTrips,
                importError = model.tripViewImportErrorRes?.let { stringResource(it) },
                isResolvingStops = model.tripViewResolvingStops,
                existingTrips = model.payload?.savedTrips.orEmpty(),
                onImportTrips = {
                    model.importTrips(it, {
                        goBackToManageTrips()
                    })
                },
                onBack = {
                    goBackToManageTrips()
                }
            )
        }
    }
}

fun NavController.goBackToLandingScreen() {
    navigate(route = PhoneRoute.LandingScreen) {
        popUpTo(PhoneRoute.LandingScreen) {
            inclusive = true
        }
    }
}