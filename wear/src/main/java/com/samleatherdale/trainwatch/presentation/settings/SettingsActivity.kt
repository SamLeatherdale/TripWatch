/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter and
 * https://github.com/android/wear-os-samples/tree/main/ComposeAdvanced to find the most up to date
 * changes to the libraries and their usages.
 */

package com.samleatherdale.trainwatch.presentation.settings

import android.Manifest
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavHostController
import androidx.wear.compose.material.*
import androidx.wear.compose.material.ChipDefaults.chipColors
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.samleatherdale.trainwatch.R
import com.samleatherdale.trainwatch.data.AppContainer
import com.samleatherdale.trainwatch.data.DefaultAppContainer
import com.samleatherdale.trainwatch.materialicons.CompareArrowsVert
import com.samleatherdale.trainwatch.materialicons.LocationOff
import com.samleatherdale.trainwatch.model.getStopFinderResponseExample
import com.samleatherdale.trainwatch.presentation.*
import com.samleatherdale.trainwatch.presentation.components.ScalingLazyColumnWithRotary
import com.samleatherdale.trainwatch.presentation.theme.TrainWatchTheme
import com.samleatherdale.trainwatch.presentation.theme.getStationColor
import com.samleatherdale.trainwatch.presentation.viewmodel.*


class SettingsActivity : ComponentActivity() {
    private lateinit var preferences: Preferences
    private lateinit var navController: NavHostController
    private lateinit var container: AppContainer
    private lateinit var model: SettingsViewModel
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        container = DefaultAppContainer()
        preferences = Preferences(this)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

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
            permissionRequest = locationPermissionRequest,
            checkGps = checkGps,
            checkPermission = checkLocationPermission,
            openAppSettings = openAppSettings,
            locationProvider = fusedLocationClient
        )


        setContent {
            navController = rememberSwipeDismissableNavController()
            navController.addOnDestinationChangedListener { _: NavController, _: NavDestination, _: Bundle? ->
//                model.reset()
            }
            SettingsScreen(
                preferences = preferences,
                navController = navController,
                model = model
            )
        }
    }
}

val iconModifier = Modifier.size(24.dp)

@Composable
fun SettingsScreen(
    navController: NavHostController,
    preferences: Preferences,
    model: SettingsViewModel,
) {
    var inputOrigin by remember { mutableStateOf("") }
    var inputDestination by remember { mutableStateOf("") }

    TrainWatchTheme {
        Scaffold {
            SwipeDismissableNavHost(
                navController = navController,
                startDestination = SettingsScreenRoute.Landing.route,
                modifier = Modifier.background(MaterialTheme.colors.background)
            ) {
                composable(
                    route = SettingsScreenRoute.Landing.route
                ) {
                    LandingScreen(
                        model = model,
                        preferences = preferences,
                        navController = navController
                    )
                }
                composable(
                    route = SettingsScreenRoute.Origin.route
                ) {
                    StopSelectionScreen(
                        label = stringResource(R.string.label_origin),
                        value = inputOrigin,
                        onValueChange = { search ->
                            inputOrigin = search
                        },
                        onValueEnter = {
                            model.getStops(inputOrigin)
                        },
                        onSelect = { id, name ->
                            preferences.getEditor()
                                .putString(PrefKey.ORIGIN_ID.key, id)
                                .putString(PrefKey.ORIGIN_NAME.key, name)
                                .apply()
                            model.originStopId = id
                            model.originStopName = name
                            navController.popBackStack(
                                route = SettingsScreenRoute.Landing.route,
                                inclusive = false
                            )
                        },
                        model = model
                    )
                }
                composable(
                    route = SettingsScreenRoute.Destination.route
                ) {
                    StopSelectionScreen(
                        label = stringResource(R.string.label_destination),
                        value = inputDestination,
                        onValueChange = { search ->
                            inputDestination = search
                        },
                        onValueEnter = {
                            model.getStops(inputDestination)
                        },
                        onSelect = { id, name ->
                            preferences.getEditor()
                                .putString(PrefKey.DESTINATION_ID.key, id)
                                .putString(PrefKey.DESTINATION_NAME.key, name)
                                .apply()
                            model.destinationStopId = id
                            model.destinationStopName = name
                            navController.popBackStack(
                                route = SettingsScreenRoute.Landing.route,
                                inclusive = false
                            )
                        },
                        model = model
                    )
                }
            }
        }
    }
}

@Composable
private fun LandingScreen(
    navController: NavHostController,
    preferences: PreferencesInterface,
    model: SettingsViewModelInterface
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
    ScalingLazyColumnWithRotary(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colors.background),
        verticalArrangement = Arrangement.spacedBy(4.dp, alignment = Alignment.CenterVertically)
    ) {
        val modifier = Modifier.fillMaxWidth()
        item {
            Chip(
                modifier = modifier,
                label = { Text(text = itemOrigin.name) },
                secondaryLabel = { Text(text = model.originStopName) },
                onClick = itemOrigin.clickHander,
                colors = chipColors(backgroundColor = MaterialTheme.colors.surface),
                icon = {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = itemOrigin.name,
                        modifier = iconModifier
                    )
                },
            )
        }
        item {
            Chip(
                modifier = modifier,
                label = { Text(text = itemDestination.name) },
                secondaryLabel = { Text(text = model.destinationStopName) },
                onClick = itemDestination.clickHander,
                colors = chipColors(backgroundColor = MaterialTheme.colors.surface),
                icon = {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = itemDestination.name,
                        modifier = iconModifier
                    )
                },
            )
        }
        item {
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
        item {
            ToggleChip(
                modifier = modifier,
                checked = model.trainsOnly,
                onCheckedChange = {
                    model.trainsOnly = it
                    preferences.getEditor().putBoolean(PrefKey.TRAINS_ONLY.key, it).apply()
                },
                label = {
                    Text(text = "Trains only mode")
                },
                toggleControl = {
                    Icon(
                        imageVector = ToggleChipDefaults.switchIcon(
                            checked = model.trainsOnly
                        ),
                        contentDescription = if (model.trainsOnly) "On" else "Off"
                    )
                }
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun StopSelectionScreen(
    label: String,
    value: String,
    onValueChange: (value: String) -> Unit,
    onValueEnter: () -> Unit,
    onSelect: (id: String, name: String) -> Unit,
    model: SettingsViewModelInterface
) {
    val stopFinderState = model.stopFinderState
    val focusManager = LocalFocusManager.current
    ScalingLazyColumnWithRotary(
        modifier = Modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colors.background),
        verticalArrangement = Arrangement.spacedBy(4.dp, alignment = Alignment.CenterVertically)
    ) {
        item {
            Text(text = "Search for $label")
        }
        item {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = ImeAction.Search
                ),
                textStyle = TextStyle.Default.copy(
                    color = Color.White
                ),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        onValueEnter()
                        this.defaultKeyboardAction(ImeAction.Search)
                        focusManager.moveFocus(focusDirection = FocusDirection.Exit)
                    }
                ),
                singleLine = true
            ) { innerTextField ->
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 2.dp,
                                color = Color.White,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(4.dp),
                    ) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                        innerTextField()
                    }
                }
            }
        }
        if (model.checkGps()) {
            item {
                CompactChip(
                    modifier = Modifier.fillMaxWidth(),
                    colors = chipColors(backgroundColor = if (model.permissionDenied) MaterialTheme.colors.surface else MaterialTheme.colors.secondary),
                    label = { Text(text = if (model.permissionDenied) "Location access denied" else "Use current location") },
                    icon = {
                        Icon(
                            imageVector = if (model.permissionDenied) LocationOff else Icons.Default.LocationOn,
                            contentDescription = "Location",
                            modifier = iconModifier
                        )
                    },
                    onClick = {
                        model.initGetStopsByLocation()
                    }
                )
            }
        }

        when (stopFinderState) {
            is StopFinderState.Success ->
                if (stopFinderState.response.locations.isEmpty()) {
                    val align = TextAlign.Center
                    item {
                        Text(text = "No results found.", textAlign = align)
                    }
                    item {
                        val flavourText = if (stopFinderState.response.initialLength == 0) {
                            "Check the spelling and try again."
                        } else {
                            "Try being more specific."
                        }
                        Text(text = flavourText, textAlign = align)
                    }
                } else {
                    items(stopFinderState.response.locations.size) {
                        val item = stopFinderState.response.locations[it]
                        Chip(
                            modifier = Modifier.fillMaxWidth(),
                            colors = chipColors(backgroundColor = getStationColor(item.transportModes)),
                            onClick = { onSelect(item.id, item.name) },
                            label = { Text(text = item.name) }
                        )
                    }
                }

            is StopFinderState.Initial ->
                item {
                }
            is StopFinderState.Loading ->
                item {
                    LoadingSpinner()
                }
            is StopFinderState.Error ->
                item {
                    Text(
                        text = stopFinderState.e.message ?: stringResource(R.string.loading_failed),
                        color = MaterialTheme.colors.error
                    )
                }
        }
    }

}

@Composable
private fun menuNameAndCallback(
    navController: NavHostController,
    menuNameResource: Int,
    screen: SettingsScreenRoute
) = MenuItem(stringResource(menuNameResource)) { navController.navigate(screen.route) }

data class MenuItem(val name: String, val clickHander: () -> Unit)


@Preview(device = Devices.WEAR_OS_LARGE_ROUND, showSystemUi = true)
@Composable
fun LandingScreenPreview() {
    val navController = rememberSwipeDismissableNavController()
    TrainWatchTheme {
        LandingScreen(
            preferences = object : PreferencesInterface {
                override fun getValues(): PreferenceValues {
                    TODO("Not yet implemented")
                }

                override fun getEditor(): SharedPreferences.Editor {
                    TODO("Not yet implemented")
                }

            },
            model = MockSettingsViewModel(),
            navController = navController
        )
    }

}

@Preview(device = Devices.WEAR_OS_LARGE_ROUND, showSystemUi = true)
@Composable
fun StopSelectionPreviewEmpty() {
    TrainWatchTheme {
        StopSelectionScreen(
            model = MockSettingsViewModel(
                permissionDenied = true
            ),
            label = "Origin",
            onSelect = { _: String, _: String -> },
            onValueChange = { },
            onValueEnter = { },
            value = "",
        )
    }

}

@Preview(device = Devices.WEAR_OS_LARGE_ROUND, showSystemUi = true)
@Composable
fun StopSelectionPreviewLoading() {
    TrainWatchTheme {
        StopSelectionScreen(
            model = MockSettingsViewModel(
                StopFinderState.Loading
            ),
            label = "Origin",
            onSelect = { _: String, _: String -> },
            onValueChange = { },
            onValueEnter = { },
            value = "",
        )
    }
}

@Preview(device = Devices.WEAR_OS_LARGE_ROUND, showSystemUi = true)
@Composable
fun StopSelectionPreviewResults() {
    TrainWatchTheme {
        StopSelectionScreen(
            model = MockSettingsViewModel(
                StopFinderState.Success(
                    GenericStopFinderResponse(
                        getStopFinderResponseExample(), 20
                    )
                )
            ),
            label = "Origin",
            onSelect = { _: String, _: String -> },
            onValueChange = { },
            onValueEnter = { },
            value = "Parra",
        )
    }

}