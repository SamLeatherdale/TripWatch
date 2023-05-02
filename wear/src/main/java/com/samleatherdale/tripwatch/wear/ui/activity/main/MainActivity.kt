/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter and
 * https://github.com/android/wear-os-samples/tree/main/ComposeAdvanced to find the most up to date
 * changes to the libraries and their usages.
 */

package com.samleatherdale.tripwatch.wear.ui.activity.main

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.wear.ambient.AmbientModeSupport
import androidx.wear.compose.material.*
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.google.android.horologist.annotations.ExperimentalHorologistApi
import com.google.android.horologist.compose.layout.ScalingLazyColumnDefaults
import com.google.android.horologist.compose.layout.ScalingLazyColumnState
import com.google.android.horologist.compose.navscaffold.WearNavScaffold
import com.google.android.horologist.compose.navscaffold.scrollable
import com.samleatherdale.tripwatch.common.data.AppContainer
import com.samleatherdale.tripwatch.common.data.DefaultAppContainer
import com.samleatherdale.tripwatch.common.icons.*
import com.samleatherdale.tripwatch.common.model.*
import com.samleatherdale.tripwatch.common.theme.Green500
import com.samleatherdale.tripwatch.common.util.formatStationName
import com.samleatherdale.tripwatch.common.util.getRelativeTimeString
import com.samleatherdale.tripwatch.common.util.getRunningRelativeText
import com.samleatherdale.tripwatch.wear.BuildConfig
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.ui.activity.AmbientCallbackState
import com.samleatherdale.tripwatch.wear.ui.activity.settings.SettingsActivity
import com.samleatherdale.tripwatch.wear.ui.components.*
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.util.Preferences

class MainActivity : FragmentActivity(), AmbientModeSupport.AmbientCallbackProvider {
    private val ambientCallbackState = AmbientCallbackState(
        onEnterAmbient = {
            model.disableTimer()
        },
        onExitAmbient = {
            model.enableTimerAndFetch(force = false)
        },
    )
    private lateinit var ambientController: AmbientModeSupport.AmbientController
    private lateinit var container: AppContainer
    private lateinit var navController: NavHostController
    private lateinit var model: TripViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        this.installSplashScreen()
        super.onCreate(savedInstanceState)
        ambientController = AmbientModeSupport.attach(this)
        container = DefaultAppContainer(BuildConfig.API_KEY)
        val preferences = Preferences()
        model = TripViewModel(container.apiRepository, preferences, ambientCallbackState)
        setContent {
            navController = rememberSwipeDismissableNavController()
            WearApp(
                model = model,
                navHostController = navController
            )
        }
    }

    override fun onResume() {
        super.onResume()
        Log.v(TAG, "onResume")
        val updated = model.refreshPreferences()
        model.enableTimerAndFetch(force = updated)
    }

    override fun onPause() {
        super.onPause()
        Log.v(TAG, "onPause")
        model.disableTimer()
    }

    override fun getAmbientCallback(): AmbientModeSupport.AmbientCallback = ambientCallbackState

    companion object {
        const val TAG = "MainActivity"
    }
}

data class LegInfo(
    var name: String,
    var transport: TripPlannerTransportation?,
    var icon: ImageVector
)

@OptIn(ExperimentalHorologistApi::class)
@Composable
fun WearApp(navHostController: NavHostController, model: TripViewModel) {
    @Composable
    fun RefreshSpinner() {
        if (!model.isAmbient()) {
            AppTheme {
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
        }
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

    fun onViewTrip(trip: TripPlannerJourney) {
        navHostController.navigate(route = "${MainActivityRoute.TripDetails.route}/${trip.getId()}")
    }

    fun onViewLeg(trip: TripPlannerJourney, leg: TripPlannerLeg) {
        navHostController.navigate(route = "${MainActivityRoute.LegDetails.route}/${trip.getId()}/${leg.legIndex}")
    }

    fun onViewStops(trip: TripPlannerJourney, leg: TripPlannerLeg) {
        navHostController.navigate(route = "${MainActivityRoute.StopList.route}/${trip.getId()}/${leg.legIndex}")
    }

    fun onViewStop(trip: TripPlannerJourney, leg: TripPlannerLeg, stop: TripPlannerStop) {
        navHostController.navigate(route = "${MainActivityRoute.StopDetails.route}/${trip.getId()}/${leg.legIndex}/${stop.id}")
    }

    fun onViewAlerts(trip: TripPlannerJourney, leg: TripPlannerLeg) {
        navHostController.navigate(route = "${MainActivityRoute.AlertList.route}/${trip.getId()}/${leg.legIndex}")
    }

    fun onViewAlert(trip: TripPlannerJourney, leg: TripPlannerLeg, alert: TripPlannerAlert) {
        navHostController.navigate(route = "${MainActivityRoute.AlertDetails.route}/${trip.getId()}/${leg.legIndex}/${alert.id}")
    }

    fun goBack() {
        try {
            navHostController.popBackStack()
        } catch (e: java.lang.IllegalArgumentException) {
            Log.e("No Back Stack", e.toString())
            navHostController.navigate(MainActivityRoute.Main.route)
        }
    }

    if (model.isAmbient()) {
        Scaffold(
            timeText = { TimeText() }
        ) {
            TripViewScreen(model = model, navHostController = navHostController)
        }
        return
    }

    WearNavScaffold(
        navController = navHostController,
        startDestination = MainActivityRoute.Main.route
    ) {
        composable(route = MainActivityRoute.Main.route) {
            RefreshSpinner()
            TripViewScreen(model = model, navHostController = navHostController)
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
                onViewTrip = { onViewTrip(it) }
            )
        }

        scrollable(
            route = "${MainActivityRoute.TripDetails.route}/{tripId}",
            columnStateFactory = columnStartCentered,
            arguments = listOf(
                navArgument("tripId") { type = NavType.StringType }
            ),
        ) { context ->
            val tripId = context.arguments?.getString("tripId", "")
            val trip = if (!tripId.isNullOrEmpty()) model.getTripById(tripId) else null
            if (trip == null) {
                goBack()
            } else {
                TripDetailsScreen(
                    state = context.scrollableState,
                    model = model,
                    trip = trip,
                    onSelectTrip = { onSelectTrip(it) },
                    onStartTrip = { onStartTrip(it) },
                    onViewLeg = { onViewLeg(trip, it) }
                )
            }
        }

        scrollable(
            route = "${MainActivityRoute.LegDetails.route}/{tripId}/{legIdx}",
            columnStateFactory = columnStartCentered,
            arguments = listOf(
                navArgument("tripId") { type = NavType.StringType },
                navArgument("legIdx") { type = NavType.IntType }
            ),
        ) { context ->
            val tripId = context.arguments?.getString("tripId", "")
            val legIdx = context.arguments?.getInt("legIdx", -1)
            val trip = if (!tripId.isNullOrEmpty()) model.getTripById(tripId) else null
            val leg = legIdx?.let { trip?.getLegByIndex(legIdx) }
            if (trip == null || leg == null) {
                goBack()
            } else {
                LegDetailsScreen(
                    state = context.scrollableState,
                    leg = leg,
                    onViewStops = { onViewStops(trip, leg) },
                    onViewAlerts = { onViewAlerts(trip, leg) }
                )
            }
        }

        scrollable(
            route = "${MainActivityRoute.StopList.route}/{tripId}/{legIdx}",
            columnStateFactory = columnStartCentered,
            arguments = listOf(
                navArgument("tripId") { type = NavType.StringType },
                navArgument("legIdx") { type = NavType.IntType }
            ),
        ) { context ->
            val tripId = context.arguments?.getString("tripId", "")
            val legIdx = context.arguments?.getInt("legIdx", -1)
            val trip = if (!tripId.isNullOrEmpty()) model.getTripById(tripId) else null
            val leg = legIdx?.let { trip?.getLegByIndex(legIdx) }
            if (trip == null || leg == null) {
                goBack()
            } else {
                StopListScreen(
                    state = context.scrollableState,
                    model = model,
                    leg = leg,
                    onViewStop = { onViewStop(trip, leg, it) }
                )
            }
        }

        scrollable(
            route = "${MainActivityRoute.StopDetails.route}/{tripId}/{legIdx}/{stopId}",
            columnStateFactory = columnStartCentered,
            arguments = listOf(
                navArgument("tripId") { type = NavType.StringType },
                navArgument("legIdx") { type = NavType.IntType },
                navArgument("stopId") { type = NavType.StringType },
            ),
        ) { context ->
            val tripId = context.arguments?.getString("tripId", "")
            val legIdx = context.arguments?.getInt("legIdx", -1)
            val stopId = context.arguments?.getString("stopId", "")
            val trip = if (!tripId.isNullOrEmpty()) model.getTripById(tripId) else null
            val leg = legIdx?.let { trip?.getLegByIndex(it) }
            val stop = leg?.let { it.stopSequence.firstOrNull { stop -> stop.id == stopId } }
            if (stop == null) {
                goBack()
            } else {
                StopDetailsScreen(
                    state = context.scrollableState,
                    model = model,
                    stop = stop,
                    onSelect = { origin, location ->
                        if (origin) {
                            model.setOrigin(location)
                        } else {
                            model.setDestination(location)
                        }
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
            arguments = listOf(
                navArgument("tripId") { type = NavType.StringType },
                navArgument("legIdx") { type = NavType.IntType }
            ),
        ) { context ->
            val tripId = context.arguments?.getString("tripId", "")
            val legIdx = context.arguments?.getInt("legIdx", -1)
            val trip = if (!tripId.isNullOrEmpty()) model.getTripById(tripId) else null
            val leg = legIdx?.let { trip?.getLegByIndex(it) }
            if (trip == null || leg == null) {
                goBack()
            } else {
                AlertListScreen(
                    state = context.scrollableState,
                    leg = leg,
                    onViewAlert = { onViewAlert(trip, leg, it) }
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
                navArgument("tripId") { type = NavType.StringType },
                navArgument("legIdx") { type = NavType.IntType },
                navArgument("alertId") { type = NavType.StringType }
            ),
        ) { context ->
            val tripId = context.arguments?.getString("tripId", null)
            val legIdx = context.arguments?.getInt("legIdx", -1)
            val alertId = context.arguments?.getString("alertId", null)
            val trip = if (!tripId.isNullOrEmpty()) model.getTripById(tripId) else null
            val leg = legIdx?.let { trip?.getLegByIndex(legIdx) }
            val alert = leg?.getAlerts()?.firstOrNull { it.id == alertId }
            if (alert == null) {
                goBack()
            } else {
                AlertDetailsScreen(
                    state = context.scrollableState,
                    alert = alert
                )
            }
        }
    }
}

@Composable
fun TripViewScreen(model: TripViewModelInterface, navHostController: NavHostController) {
    AppTheme {
        DetailsScreen(model = model, navHostController = navHostController)
    }
}

@Composable
fun DetailsScreen(
    model: TripViewModelInterface,
    navHostController: NavHostController
) {
    val context = LocalContext.current
    val iconModifier = Modifier.size(24.dp)
    val buttonRowHeight = 36.dp

    @Composable
    fun iconButtonColors(color: Color? = null) =
        ButtonDefaults.primaryButtonColors(backgroundColor = color ?: MaterialTheme.colors.primary)

    val uiState = model.tripListState
    val currentJourney = model.getCurrentTrip()
    val journey = currentJourney.journey
    val journeyDetails: JourneyDetails? = journey?.let { model.getJourneyDetails(it) }
    val tripListIcon = when (currentJourney.source) {
        JourneySource.NoneSelected -> {
            ListGo
        }

        JourneySource.Selected -> {
            ListCheck
        }

        JourneySource.NotFound -> {
            ListCross
        }
    }

    if (journey != null && currentJourney.source is JourneySource.NotFound && model.shouldShowBoardModal) {
        Dialog(onDismissRequest = { model.selectTrip(null) }) {
            StartNavigationDialog(
                journey = journey,
                onClose = {
                    if (it) {
                        model.toggleIsNavigation(true)
                    } else {
                        model.selectTrip(null)
                    }
                }
            )
        }

        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colors.background)
            .padding(top = 8.dp, bottom = 12.dp)
            .burnInTranslation(ambientState = model.getAmbientState()),
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier.fillMaxHeight(if (LocalConfiguration.current.screenHeightDp >= 200) .8f else .9f),
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(buttonRowHeight),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (model.isAmbient()) {
                    if (uiState is TripUiState.Success) {
                        Text(
                            text = "Last updated ${getRelativeTimeString(uiState.fetchTime)}",
                            fontSize = MaterialTheme.typography.caption2.fontSize
                        )
                    }
                } else {
                    RefreshButton(
                        retryAction = { model.getTrips() },
                        isError = model.hasError(),
                        isLoading = model.isLoading
                    )
                    CompactButton(
                        onClick = { model.reverseTrip() },
                        colors = iconButtonColors(),
                    ) {
                        Icon(
                            imageVector = CompareArrowsVert,
                            contentDescription = "Reverse",
                            modifier = iconModifier
                        )
                    }
                    CompactButton(
                        onClick = {
                            context.startActivity(Intent(context, SettingsActivity::class.java))
                        },
                        colors = iconButtonColors()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            modifier = iconModifier
                        )
                    }

                }
            }
            if (journey != null && journeyDetails != null) {
                Column {
                    MainTripDetails(
                        model = model,
                        journey = journey,
                        journeyDetails = journeyDetails
                    )
                }
            } else if (model.isLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StopName(name = formatStationName(model.originName))
                    Text(
                        text = stringResource(R.string.loading),
                        color = if (model.isAmbient()) Color.Unspecified else MaterialTheme.colors.secondary
                    )
                    StopName(name = formatStationName(model.destinationName))
                }
            } else {
                Column {
                    CenterRow {
                        Text(text = if (model.error == null) "No trips found" else "Failed to load trips")
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(buttonRowHeight),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (model.isAmbient()) {
                    if (journeyDetails != null) {
                        Text(
                            text = getRunningRelativeText(
                                journeyDetails.timeEst,
                                journeyDetails.timePlan
                            ),
                            fontSize = MaterialTheme.typography.caption2.fontSize
                        )
                    }

                } else {
                    CompactButton(
                        onClick = { navHostController.navigate(MainActivityRoute.TripList.route) },
                        colors = iconButtonColors()
                    ) {
                        Icon(
                            imageVector = tripListIcon,
                            contentDescription = "Trip list",
                            modifier = iconModifier
                        )
                    }
                    CompactButton(
                        enabled = journey != null,
                        colors = iconButtonColors(
                            color = if (model.hasSelectedTrip() && currentJourney.source is JourneySource.Selected) Green500 else MaterialTheme.colors.primary
                        ),
                        onClick = {
                            if (journey != null) {
                                navHostController.navigate(route = "${MainActivityRoute.TripDetails.route}/${journey.getId()}")
                            }
                        },
                    ) {
                        Icon(
                            imageVector = Route,
                            contentDescription = "Route",
                            modifier = iconModifier
                        )
                    }
                    CompactButton(
                        enabled = journey != null,
                        onClick = {
                            model.toggleIsNavigation()
                        },
                        colors = iconButtonColors(
                            color = if (model.isNavigation) Green500 else MaterialTheme.colors.primary
                        ),
                    ) {
                        Icon(
                            imageVector = Directions,
                            contentDescription = "Navigation",
                            modifier = iconModifier
                        )
                    }
                }
            }
        }
    }


    if (journey != null && journeyDetails != null) {
        BottomTimeText(
            depart = journeyDetails.tripDurationStart,
            arrive = journey.getArrivalEst()
        )
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun DefaultPreview() {
    TripViewScreen(
        model = MockTripViewModel(
            tripListState = TripUiState.Success(getTripPlannerResponseExample())
        ),
        navHostController = rememberSwipeDismissableNavController()
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun AmbientPreview() {
    TripViewScreen(
        model = MockTripViewModel(
            tripListState = TripUiState.Success(getTripPlannerResponseExample()),
            mockIsAmbient = true
        ),
        navHostController = rememberSwipeDismissableNavController()
    )
}


@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun EmptyPreview() {
    TripViewScreen(
        model = MockTripViewModel(
            tripListState = TripUiState.Success(listOf())
        ),
        navHostController = rememberSwipeDismissableNavController()
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun EmptyWithSelectedPreview() {
    TripViewScreen(
        model = MockTripViewModel(
            tripListState = TripUiState.Success(listOf()),
            savedTrip = MockSavedTripPlannerJourney()
        ),
        navHostController = rememberSwipeDismissableNavController()
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun NoSelectedTrip() {
    TripViewScreen(
        model = MockTripViewModel(
            tripListState = TripUiState.Success(getTripPlannerResponseLateExample()),
            savedTrip = null,
            isNavigation = true,
        ),
        navHostController = rememberSwipeDismissableNavController()
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun LoadingPreview() {
    TripViewScreen(
        model = MockTripViewModel(
            tripListState = TripUiState.Initial
        ),
        navHostController = rememberSwipeDismissableNavController()
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun LoadingErrorPreview() {
    TripViewScreen(
        model = MockTripViewModel(
            tripListState = TripUiState.Initial,
            isLoading = false,
            error = Exception("Test")
        ),
        navHostController = rememberSwipeDismissableNavController()
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun ErrorPreview() {
    TripViewScreen(
        model = MockTripViewModel(
            tripListState = TripUiState.Success(getTripPlannerResponseExample()),
            error = Exception("Test")
        ),
        navHostController = rememberSwipeDismissableNavController()
    )
}

