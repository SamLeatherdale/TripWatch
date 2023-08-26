package com.samleatherdale.tripwatch.phone.ui.activity.main

import android.util.Log
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.android.horologist.annotations.ExperimentalHorologistApi
import com.google.android.horologist.datalayer.phone.PhoneDataLayerAppHelper
import com.samleatherdale.tripwatch.common.model.MessagePayload
import com.samleatherdale.tripwatch.common.model.StopSelectType

@OptIn(ExperimentalHorologistApi::class)
@Composable
fun PhoneRouter(
    model: PhoneSettingsModelInterface,
    sendRequest: (path: String, byteArray: ByteArray) -> Unit,
    onRemoteInstall: () -> Unit,
    appHelper: PhoneDataLayerAppHelper,
) {
    val navController = rememberNavController()
    val nodes by appHelper.connectedAndInstalledNodes.collectAsStateWithLifecycle(setOf())
    val isInstalled = nodes.isNotEmpty()
    val onConnect = {
        sendRequest(
            MessagePayload.START_ACTIVITY_PATH,
            byteArrayOf()
        )
    }
    // A surface container using the 'background' color from the theme
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (model.wearableConnected !is ConnectedState.Connected) {
            LandingScreen(
                model = model,
                onConnect = onConnect,
                onRemoteInstall = onRemoteInstall,
                isInstalled = isInstalled
            )
        } else {
            NavHost(
                navController = navController,
                startDestination = PhoneRoute.ManageTrips.route
            ) {
                composable(PhoneRoute.ManageTrips.route) {
                    PhoneManageTripScreen(
                        model = model,
                        wearableName = nodes.firstOrNull()?.displayName ?: "Watch",
                        onEditStop = {
                            navController.navigate(it)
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
                    val goBack = {
                        navController.popBackStack(
                            route = PhoneRoute.ManageTrips.route,
                            inclusive = false
                        )
                    }
                    val arguments = requireNotNull(backStackEntry.arguments)
                    val tripId = arguments.getString("tripId")
                    val stopType =
                        StopSelectType.valueOf(requireNotNull(arguments.getString("stopType")))
                    val stopIdx = requireNotNull(arguments.getInt("stopIdx"))
                    val trip = if (tripId != null) {
                        model.payload.savedTrips.firstOrNull { trip -> trip.getId() == tripId }
                    } else {
                        model.payload.currentTrip
                    }
                    val stop = trip?.let {
                        when (stopType) {
                            StopSelectType.ORIGIN -> it.origin
                            StopSelectType.DESTINATION -> it.destination
                            StopSelectType.EDIT_STOP -> it.stops[stopIdx]
                            else -> null
                        }
                    }

                    if (trip == null || stop == null) {
                        Log.w("PhoneRouter", "Trip or stop was null, returning to manage trips")
                        goBack()
                    }

                    PhoneStopSelectionScreen(
                        model = model,
                        placeholder = stopType.getLabel(stopIdx),
                        onChange = {
                            goBack()
                            model.updateTrip(trip!!.applyStopUpdate(stopType, stopIdx, it), tripId)
                        },
                        onClose = {
                            goBack()
                        },
                        recentStops = model.payload.recentStops
                    )
                }
            }
        }
    }
}
