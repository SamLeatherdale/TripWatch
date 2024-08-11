package com.samleatherdale.tripwatch.phone.ui.activity.main

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.google.android.horologist.annotations.ExperimentalHorologistApi
import com.google.android.horologist.datalayer.phone.PhoneDataLayerAppHelper
import com.samleatherdale.tripwatch.common.model.MessagePayload
import com.samleatherdale.tripwatch.common.model.StopSelectType

@OptIn(ExperimentalHorologistApi::class)
@Composable
fun PhoneRouter(
    startDestination: String,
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
                route = PhoneRoute.ManageTrips.route,
                inclusive = false
            )
        ) {
            // TODO: Force a sync here so we have model data
            // If manage trips isn't on the back stack,
            // we can't go there directly as we won't have model data for it
            navController.navigate(route = PhoneRoute.LandingScreen.route)
        }
    }
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(PhoneRoute.LandingScreen.route) {
            LandingScreen(
                model = model,
                onConnect = onConnect,
                onRemoteInstall = onRemoteInstall,
                isInstalled = isInstalled
            )
        }
        composable(PhoneRoute.ManageTrips.route) {
            PhoneManageTripScreen(
                model = model,
                onEditStop = {
                    navController.navigate(it)
                },
                onImport = {
                    navController.navigate(PhoneRoute.ImportTripsStart.route)
                }
            )
        }
        composable(
            "${PhoneRoute.SelectStop.route}/{stopType}/{stopIdx}?tripId={tripId}",
            arguments = listOf(
                navArgument("stopType") { type = NavType.StringType },
                navArgument("stopIdx") { type = NavType.IntType },
                navArgument("tripId") {
                    type = NavType.StringType
                    nullable = true
                },
            )
        ) { backStackEntry ->
            val arguments = requireNotNull(backStackEntry.arguments)
            val tripId = arguments.getString("tripId")
            val stopType =
                StopSelectType.valueOf(requireNotNull(arguments.getString("stopType")))
            val stopIdx = requireNotNull(arguments.getInt("stopIdx"))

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
                            it.applyStopUpdate(stopType, stopIdx, stop),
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
        composable(PhoneRoute.ImportTripsStart.route) {
            PhoneTripImportStartScreen(
                onPickFileLocal = onPickFileLocal,
                onPickFileWeb = onPickFileWeb,
            )
        }
        composable(PhoneRoute.ImportTripsSelect.route) {
            PhoneTripImportSelectScreen(
                trips = model.tripViewImportTrips,
                importError = model.tripViewImportError,
                onImportTrips = {
                    model.importTrips(it)
                    goBackToManageTrips()
                },
                onBack = {
                    goBackToManageTrips()
                }
            )
        }
    }
}
