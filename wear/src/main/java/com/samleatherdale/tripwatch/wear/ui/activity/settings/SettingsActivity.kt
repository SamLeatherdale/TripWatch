package com.samleatherdale.tripwatch.wear.ui.activity.settings

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavHostController
import androidx.wear.compose.foundation.lazy.AutoCenteringParams
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import androidx.wear.compose.material.ChipDefaults.chipColors
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.Wearable
import com.google.android.horologist.compose.navscaffold.ExperimentalHorologistComposeLayoutApi
import com.google.android.horologist.compose.navscaffold.WearNavScaffold
import com.google.android.horologist.compose.navscaffold.scrollable
import com.samleatherdale.tripwatch.common.data.AppContainer
import com.samleatherdale.tripwatch.common.data.DefaultAppContainer
import com.samleatherdale.tripwatch.common.icons.*
import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.model.MessagePayload
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.getIncludedModes
import com.samleatherdale.tripwatch.common.util.getPermissionStatus
import com.samleatherdale.tripwatch.wear.BuildConfig
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.ui.components.*
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.util.Preferences
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.cancellation.CancellationException


class SettingsActivity : ComponentActivity() {
    private lateinit var preferences: Preferences
    private lateinit var navController: NavHostController
    private lateinit var container: AppContainer
    private lateinit var model: SettingsViewModel
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var messageClient: MessageClient
    private val capabilityClient by lazy { Wearable.getCapabilityClient(this) }


    override fun onDestroy() {
        super.onDestroy()
        activityIsOpen = false
        messageClient.removeRpcService(model)
        Log.v(TAG, "onDestroy")
        sendMessage(MessagePayload.PATH_WEAR_CLOSE, byteArrayOf(), null)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activityIsOpen = true
        container = DefaultAppContainer(BuildConfig.API_KEY)
        preferences = Preferences()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        messageClient = Wearable.getMessageClient(this)

        val locationPermissionRequest = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            when {
                permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false) -> {
                    model.permissionResult(true)
                }
                permissions.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false) -> {
                    model.permissionResult(true)
                }
                else -> {
                    Toast.makeText(this, "Location permission denied!", Toast.LENGTH_SHORT).show()
                    model.permissionResult(false)
                }
            }
        }

        val checkGps = { packageManager.hasSystemFeature(PackageManager.FEATURE_LOCATION_GPS) }
        val checkLocationPermission = {
            getPermissionStatus(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        }
        val openAppSettings = {
            startActivity(Intent().apply {
                action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                data = Uri.fromParts("package", packageName, null)
            })
        }

        model = SettingsViewModel(
            container.apiRepository,
            preferences = preferences,
            locationPermissionRequest = locationPermissionRequest,
            checkGps = checkGps,
            checkLocationPermission = checkLocationPermission,
            openAppSettings = openAppSettings,
            sendMessage = ::sendMessage,
            locationProvider = fusedLocationClient
        )
        messageClient.addRpcService(model, "/")
        model.sendWearHello(null)


        setContent {
            navController = rememberSwipeDismissableNavController()
            LaunchedEffect(Unit) {
                navController.addOnDestinationChangedListener { _, _, _ ->
                    model.clearSearchedStops()
                }
            }
            SettingsScreen(
                navController = navController,
                model = model,
                onClose = {
                    finish()
                }
            )
        }
    }

    private fun sendMessage(path: String, byteArray: ByteArray, nodeId: String?) {
        lifecycleScope.launch {
            try {
                val nodeIds = if (nodeId != null) listOf(nodeId) else {
                    capabilityClient
                        .getCapability(
                            MessagePayload.CAPABILITY_MOBILE,
                            CapabilityClient.FILTER_REACHABLE
                        )
                        .await()
                        .nodes.map { node -> node.id }
                }
                Log.d(TAG, nodeIds.toString())

                if (nodeIds.isNotEmpty()) {
                    // Send a message to all nodes in parallel
                    nodeIds.map { id ->
                        async {
                            messageClient.sendMessage(id, path, byteArray)
                                .await()
                        }
                    }.awaitAll()

                    Log.d(TAG, "Watch hello requests sent successfully")
                }
            } catch (cancellationException: CancellationException) {
                throw cancellationException
            } catch (exception: Exception) {
                Log.d(TAG, "Starting activity failed: $exception")
            }
        }
    }

    companion object {
        @JvmStatic
        var activityIsOpen: Boolean = false
        const val TAG = "WearSettingsActivity"
    }
}

val iconModifier = Modifier.size(24.dp)

@OptIn(ExperimentalHorologistComposeLayoutApi::class)
@Composable
fun SettingsScreen(
    navController: NavHostController,
    model: SettingsViewModel,
    onClose: () -> Unit
) {
    var inputOrigin by remember { mutableStateOf("") }
    var inputDestination by remember { mutableStateOf("") }

    AppTheme {
        WearNavScaffold(
            navController = navController,
            startDestination = SettingsScreenRoute.Landing.route,
            modifier = Modifier.background(MaterialTheme.colors.background),
        ) {
            scrollable(
                route = SettingsScreenRoute.Landing.route,
                columnStateFactory = columnStartCentered
            ) {
                LandingScreen(
                    model = model,
                    navController = navController,
                    onClose = onClose,
                    state = it.scrollableState
                )
            }

            scrollable(
                route = SettingsScreenRoute.Origin.route,
                columnStateFactory = columnStartCentered
            ) { context ->
                StopSelectionScreen(
                    state = context.scrollableState,
                    label = stringResource(R.string.label_origin),
                    value = inputOrigin,
                    onValueChange = { search ->
                        inputOrigin = search
                    },
                    onValueEnter = {
                        model.getStops(inputOrigin)
                    },
                    onSelect = {
                        model.selectOrigin(it)
                        navController.popBackStack(
                            route = SettingsScreenRoute.Landing.route,
                            inclusive = false
                        )
                    },
                    model = model
                )
            }

            scrollable(
                route = SettingsScreenRoute.Destination.route,
                columnStateFactory = columnStartCentered
            ) { context ->
                StopSelectionScreen(
                    state = context.scrollableState,
                    label = stringResource(R.string.label_destination),
                    value = inputDestination,
                    onValueChange = { search ->
                        inputDestination = search
                    },
                    onValueEnter = {
                        model.getStops(inputDestination)
                    },
                    onSelect = {
                        model.selectDestination(it)
                        navController.popBackStack(
                            route = SettingsScreenRoute.Landing.route,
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
                route = SettingsScreenRoute.ScheduleTrip.route,
                columnStateFactory = columnStartCentered
            ) {
                DateTimeScreen(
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

@Composable
private fun LandingScreen(
    isPreview: Boolean = false,
    navController: NavHostController,
    state: ScalingLazyListState,
    model: SettingsViewModelInterface,
    onClose: () -> Unit
) {
    val itemOrigin = menuNameAndCallback(
        navController = navController,
        R.string.label_origin,
        SettingsScreenRoute.Origin,
    )
    val itemDestination = menuNameAndCallback(
        navController = navController,
        R.string.label_destination,
        SettingsScreenRoute.Destination,
    )
    val itemModes = menuNameAndCallback(
        navController = navController,
        R.string.label_modes,
        SettingsScreenRoute.Modes,
    )
    val itemScheduleTrip = menuNameAndCallback(
        navController = navController,
        R.string.label_schedule_trip,
        SettingsScreenRoute.ScheduleTrip,
    )
    val surfaceBg = chipColors(backgroundColor = MaterialTheme.colors.surface)

    ScalingLazyColumnWithRotary(
        isPreview = isPreview,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colors.background),
        verticalArrangement = Arrangement.spacedBy(4.dp, alignment = Alignment.CenterVertically),
        state = state,
        autoCentering = AutoCenteringParams(0)
    ) {
        val modifier = Modifier.fillMaxWidth()
        val route = navController.currentDestination?.route ?: ""
        item(key = "settingsClose") {
            Chip(
                modifier = modifier,
                label = { Text(text = "Back to home") },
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
        item(key = "settingsOrigin") {
            Chip(
                modifier = modifier,
                label = { Text(text = itemOrigin.name) },
                secondaryLabel = {
                    AutoscrollText(
                        text = GenericStopFinderLocation.shortName(model.originStopName),
                        route = route
                    )
                },
                onClick = itemOrigin.clickHandler,
                colors = surfaceBg,
                icon = {
                    Icon(
                        imageVector = LineStart,
                        contentDescription = itemOrigin.name,
                        modifier = iconModifier
                    )
                },
            )
        }
        item(key = "settingsDestination") {
            Chip(
                modifier = modifier,
                label = { Text(text = itemDestination.name) },
                secondaryLabel = {
                    AutoscrollText(
                        text = GenericStopFinderLocation.shortName(model.destinationStopName),
                        route = route
                    )
                },
                onClick = itemDestination.clickHandler,
                colors = surfaceBg,
                icon = {
                    Icon(
                        imageVector = LineEnd,
                        contentDescription = itemDestination.name,
                        modifier = iconModifier
                    )
                },
            )
        }
        item(key = "settingsReverseTrip") {
            Chip(
                modifier = modifier,
                label = { Text(text = "Reverse trip") },
                icon = {
                    Icon(
                        imageVector = CompareArrowsVert,
                        contentDescription = "Reverse trip",
                        modifier = iconModifier
                    )
                },
                onClick = {
                    model.reverseTrip()
                }
            )
        }
        item(key = "settingsTransitModes") {
            Chip(
                modifier = modifier,
                onClick = itemModes.clickHandler,
                label = {
                    Text(text = itemModes.name)
                },
                secondaryLabel = {
                    getIncludedModes(model.excludedModes).filterNot { it == TransportMode.SCHOOL_BUS }
                        .forEach {
                            TransportIcon(
                                mode = it
                            )
                        }
                },
                icon = {
                    Icon(
                        imageVector = Commute,
                        contentDescription = itemModes.name,
                        modifier = iconModifier
                    )
                }
            )
        }
        item(key = "settingsScheduleTrip") {
            Chip(
                modifier = modifier,
                onClick = itemScheduleTrip.clickHandler,
                label = {
                    Text(text = itemScheduleTrip.name)
                },
                secondaryLabel = if (model.scheduledTrip?.isActive == true) {
                    {
                        AutoscrollText(
                            route = route,
                            text = model.scheduledTrip!!.print(LocalContext.current)
                        )
                    }
                } else null,
                icon = {
                    Icon(
                        imageVector = Schedule,
                        contentDescription = itemScheduleTrip.name,
                        modifier = iconModifier
                    )
                }
            )
        }
    }
}

@Composable
private fun menuNameAndCallback(
    navController: NavHostController,
    menuNameResource: Int,
    screen: SettingsScreenRoute
) = MenuItem(stringResource(menuNameResource)) { navController.navigate(screen.route) }

data class MenuItem(val name: String, val clickHandler: () -> Unit)


@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun LandingScreenPreview() {
    val navController = rememberSwipeDismissableNavController()
    AppTheme {
        LandingScreen(
            isPreview = true,
            state = rememberScalingLazyListState(),
            model = MockSettingsViewModel(),
            navController = navController,
            onClose = { }
        )
    }
}

