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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.google.android.horologist.compose.navscaffold.WearNavScaffold
import com.google.android.horologist.compose.navscaffold.scalingLazyColumnComposable
import com.samleatherdale.trainwatch.R
import com.samleatherdale.trainwatch.data.AppContainer
import com.samleatherdale.trainwatch.data.DefaultAppContainer
import com.samleatherdale.trainwatch.materialicons.CompareArrowsVert
import com.samleatherdale.trainwatch.materialicons.History
import com.samleatherdale.trainwatch.materialicons.LocationOff
import com.samleatherdale.trainwatch.model.GenericStopFinderLocation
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
            LaunchedEffect(Unit) {
                navController.addOnDestinationChangedListener { _: NavController, _: NavDestination, _: Bundle? ->
                    model.clearSearchedStops()
                }
            }
            SettingsScreen(
                preferences = preferences,
                navController = navController,
                model = model,
                onClose = {
                    finish()
                }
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
    onClose: () -> Unit
) {
    var inputOrigin by remember { mutableStateOf("") }
    var inputDestination by remember { mutableStateOf("") }

    TrainWatchTheme {
        Scaffold {
            WearNavScaffold(
                navController = navController,
                startDestination = SettingsScreenRoute.Landing.route,
                modifier = Modifier.background(MaterialTheme.colors.background)
            ) {
                scalingLazyColumnComposable(
                    route = SettingsScreenRoute.Landing.route,
                    scrollStateBuilder = { ScalingLazyListState() }
                ) {
                    LandingScreen(
                        model = model,
                        preferences = preferences,
                        navController = navController,
                        onClose = onClose,
                        state = it.scrollableState
                    )
                }
                scalingLazyColumnComposable(
                    route = SettingsScreenRoute.Origin.route,
                    scrollStateBuilder = { ScalingLazyListState() },
                ) {
                    StopSelectionScreen(
                        state = it.scrollableState,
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
                scalingLazyColumnComposable(
                    route = SettingsScreenRoute.Destination.route,
                    scrollStateBuilder = { ScalingLazyListState() },
                ) {
                    StopSelectionScreen(
                        state = it.scrollableState,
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
            }
        }
    }
}

@Composable
private fun LandingScreen(
    navController: NavHostController,
    state: ScalingLazyListState = rememberScalingLazyListState(),
    preferences: PreferencesInterface,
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
    val surfaceBg = chipColors(backgroundColor = MaterialTheme.colors.surface)

    ScalingLazyColumnWithRotary(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colors.background),
        verticalArrangement = Arrangement.spacedBy(4.dp, alignment = Alignment.CenterVertically),
        state = state
    ) {
        val modifier = Modifier.fillMaxWidth()
        item(key = "settings_close") {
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
        item(key = "settings_origin") {
            Chip(
                modifier = modifier,
                label = { Text(text = itemOrigin.name) },
                secondaryLabel = { Text(text = model.originStopName) },
                onClick = itemOrigin.clickHander,
                colors = surfaceBg,
                icon = {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = itemOrigin.name,
                        modifier = iconModifier
                    )
                },
            )
        }
        item(key = "settings_destination") {
            Chip(
                modifier = modifier,
                label = { Text(text = itemDestination.name) },
                secondaryLabel = { Text(text = model.destinationStopName) },
                onClick = itemDestination.clickHander,
                colors = surfaceBg,
                icon = {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = itemDestination.name,
                        modifier = iconModifier
                    )
                },
            )
        }
        item(key = "settings_reverse_trip") {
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
        item(key = "settings_trains_only") {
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
    state: ScalingLazyListState = rememberScalingLazyListState(),
    label: String,
    value: String,
    onValueChange: (value: String) -> Unit,
    onValueEnter: () -> Unit,
    onSelect: (stop: GenericStopFinderLocation) -> Unit,
    model: SettingsViewModelInterface
) {
    val stopFinderState = model.stopFinderState
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    val hasGps = model.checkGps()

    var staticListItemCount = 0
    val keyLabel = "stop_label"
    staticListItemCount++
    val keyTextInput = "stop_text_input"
    staticListItemCount++

    ScalingLazyColumnWithRotary(
        modifier = Modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colors.background),
        verticalArrangement = Arrangement.spacedBy(4.dp, alignment = Alignment.CenterVertically),
        state = state,
        focusRequester = focusRequester
    ) {
        item(key = keyLabel) {
            Text(text = "Search for $label")
        }
        item(key = keyTextInput) {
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
        if (hasGps) {
            val keyLocation = "stop_location"
            staticListItemCount++
            item(key = keyLocation) {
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
                    item(key = "stop_no_results_title") {
                        Text(text = "No results found.", textAlign = align)
                    }
                    item(key = "stop_no_results_subtitle") {
                        val flavourText = if (stopFinderState.response.initialLength == 0) {
                            "Check the spelling and try again."
                        } else {
                            "Try being more specific."
                        }
                        Text(text = flavourText, textAlign = align)
                    }
                } else {
                    items(stopFinderState.response.locations.size) {
                        StopItem(stop = stopFinderState.response.locations[it], onSelect = onSelect)
                    }
                }
            is StopFinderState.Initial -> {
                if (model.recentStops.isNotEmpty()) {
                    item(key = "stop_recents") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = History,
                                contentDescription = "Recent",
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .size(16.dp)
                            )
                            Text(text = "Recents", fontSize = 16.sp)
                        }
                    }
                }
                items(model.recentStops.size) {
                    StopItem(stop = model.recentStops[it], onSelect = onSelect)
                }
            }
            is StopFinderState.Loading ->
                item(key = "stop_results_loading") {
                    LoadingSpinner()
                }
            is StopFinderState.Error ->
                item(key = "stop_results_error") {
                    Text(
                        text = stopFinderState.e.message ?: stringResource(R.string.loading_failed),
                        color = MaterialTheme.colors.error
                    )
                }
        }
    }

    if (stopFinderState is StopFinderState.Success) {
        LaunchedEffect(stopFinderState.timestamp) {
            if (stopFinderState.response.locations.isNotEmpty()) {
                state.animateScrollToItem(staticListItemCount + 1, 0)
                focusRequester.requestFocus()
            }
        }
    }
}

@Composable
private fun StopItem(
    stop: GenericStopFinderLocation,
    onSelect: (stop: GenericStopFinderLocation) -> Unit
) {
    Chip(
        modifier = Modifier.fillMaxWidth(),
        colors = chipColors(backgroundColor = getStationColor(stop.transportModes)),
        onClick = { onSelect(stop) },
        label = { Text(text = stop.name) }
    )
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
            navController = navController,
            onClose = { }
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
            onSelect = { },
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
            onSelect = { },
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
            onSelect = { },
            onValueChange = { },
            onValueEnter = { },
            value = "Parra",
        )
    }

}