package com.samleatherdale.tripwatch.phone.ui.activity.main

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.google.android.horologist.datalayer.phone.PhoneDataLayerAppHelper
import com.samleatherdale.tripwatch.common.model.MessagePayload

@Composable
fun PhoneRouter(
    navController: NavHostController,
    model: PhoneSettingsModel,
    sendRequest: (path: String, byteArray: ByteArray) -> Unit,
    onRemoteInstall: () -> Unit,
    onPickFileLocal: () -> Unit,
    onPickFileWeb: () -> Unit,
    appHelper: PhoneDataLayerAppHelper,
) {
    val nodes by appHelper.connectedAndInstalledNodes.collectAsStateWithLifecycle(setOf())
    val isInstalled = nodes.isNotEmpty()
    val onConnect = {
        sendRequest(
            MessagePayload.START_ACTIVITY_PATH,
            byteArrayOf()
        )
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
            LandingScreen(
                model = model,
                onConnect = onConnect,
                onRemoteInstall = onRemoteInstall,
                isInstalled = isInstalled
            )
        }
        composable<PhoneRoute.ManageTrips> {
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
        composable<PhoneRoute.SelectStop> { backStackEntry ->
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
                goBackToManageTrips()
            }

            trip?.let {
                PhoneStopSelectionScreen(
                    model = model,
                    placeholder = it.getStopLabel(stopIdx),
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
                    recentStops = payload.recentStops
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
                importError = model.tripViewImportError,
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