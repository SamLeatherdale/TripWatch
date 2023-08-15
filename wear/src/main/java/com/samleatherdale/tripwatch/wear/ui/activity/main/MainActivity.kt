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
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.zIndex
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.navigation.NavHostController
import androidx.wear.ambient.AmbientLifecycleObserver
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
import com.samleatherdale.tripwatch.common.util.getPermissionStatus
import com.samleatherdale.tripwatch.common.util.getRelativeTimeString
import com.samleatherdale.tripwatch.common.util.getRunningRelativeText
import com.samleatherdale.tripwatch.wear.AlarmBroadcastReceiver
import com.samleatherdale.tripwatch.wear.BuildConfig
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.ui.activity.AmbientCallbackState
import com.samleatherdale.tripwatch.wear.ui.activity.settings.SettingsActivity
import com.samleatherdale.tripwatch.wear.ui.components.*
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.getChangeoverColor
import com.samleatherdale.tripwatch.wear.util.Preferences

class MainActivity : FragmentActivity() {
    private val ambientCallbackState = AmbientCallbackState(
        onEnterAmbient = {
            model.disableTimer()
        },
        onExitAmbient = {
            model.enableTimerAndFetch(force = false)
        },
    )
    private val ambientObserver = AmbientLifecycleObserver(this, ambientCallbackState)


    private lateinit var container: AppContainer
    private lateinit var navController: NavHostController
    private lateinit var model: TripViewModel

    companion object {
        const val TAG = "MainActivity"
        const val EXTRA_START_DESTINATION = "startDestination"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        this.installSplashScreen()
        super.onCreate(savedInstanceState)

        // Global app init
        AlarmBroadcastReceiver.createAlarmChannel(this)

        // Local activity init
        val singlePermissionRequest =
            registerForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { isGranted: Boolean ->
                model.permissionResult(isGranted)
            }

        lifecycle.addObserver(ambientObserver)
        container = DefaultAppContainer(BuildConfig.API_KEY)

        val preferences = Preferences()
        val checkPermission = { permission: String ->
            getPermissionStatus(
                this,
                permission
            )
        }
        model = TripViewModel(
            repo = container.apiRepository,
            preferences = preferences,
            ambientCallbackState = ambientCallbackState,
            singlePermissionRequest = singlePermissionRequest,
            checkPermission = checkPermission,
        )
        model.syncInit()
        setContent {
            navController = rememberSwipeDismissableNavController()
            AppTheme {
                WearApp(
                    startRoute = navigateFromIntent(intent),
                    model = model,
                    navHostController = navController
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        intent?.let { navigateFromIntent(it, true) }
    }

    private fun navigateFromIntent(intent: Intent, navigate: Boolean = false): String? {
        val start = intent.getStringExtra(EXTRA_START_DESTINATION)
        if (start != null) {
            if (navigate) {
                navController.navigate(route = start)
                // Manually force an ambient update
                ambientCallbackState.onUpdateAmbient()
            }
            return start
        }
        return null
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
}

data class LegInfo(
    var name: String,
    var transport: TripPlannerTransportation?,
    var icon: ImageVector
)

@OptIn(ExperimentalHorologistApi::class)
@Composable
fun WearApp(startRoute: String?, navHostController: NavHostController, model: TripViewModel) {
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
        } catch (e: IllegalArgumentException) {
            Log.e("No Back Stack", e.toString())
            navHostController.navigate(MainActivityRoute.Main.route)
        }
    }

    fun getFromContextArgs(arguments: Bundle?): MainActivityParams {
        val tripId = arguments?.getString("tripId")
        val legIdx = arguments?.getInt("legIdx", -1)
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
                    onViewLeg = { onViewLeg(trip, it) },
                    alarm = model.getPendingAlarm(trip.getId())?.takeIf { it.isActive },
                    onScheduleAlarm = {
                        navHostController.navigate(
                            route = "${MainActivityRoute.ScheduleAlarm.route}/${trip.getId()}"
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
                    model = model,
                    state = context.scrollableState,
                    leg = leg,
                    onViewStops = { onViewStops(trip, leg) },
                    onViewAlerts = { onViewAlerts(trip, leg) },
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
                    onViewStop = { onViewStop(trip, leg, it) }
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
                        model.setStop(stopType, stopIndex, selectedStop)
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
            route = "${MainActivityRoute.ScheduleAlarm.route}/{tripId}",
            columnStateFactory = columnStartCentered,
            arguments = listOf(
                MainActivityParams.tripId
            ),
        ) { context ->
            val params = getFromContextArgs(context.arguments)
            val trip = params.trip
            if (trip == null) {
                Log.v("ScheduleAlarmScreen", "Trip is null")
                goBack()
            } else {
                ScheduleAlarmScreen(
                    state = context.scrollableState,
                    alarm = model.getPendingAlarm(trip.getId()),
                    supportsExactAlarm = model.supportsExactAlarm(),
                    onChange = { model.saveAlarm(it) },
                    onSetTime = {
                        model.getNotificationPermission {
                            navHostController.navigate(
                                route = "${MainActivityRoute.SetAlarmTime.route}/${trip.getId()}"
                            )
                        }
                    },
                )
            }
        }

        composable(
            route = "${MainActivityRoute.SetAlarmTime.route}/{tripId}",
            arguments = listOf(
                MainActivityParams.tripId
            ),
        ) { context ->
            val params = getFromContextArgs(context.arguments)
            val trip = params.trip
            val alarm = trip?.getId()?.let { model.getPendingAlarm(it) }
            if (trip == null) {
                Log.v("SetAlarmTimeScreen", "Trip or alarm is null")
                goBack()
            } else {
                SetAlarmTimeScreen(
                    alarm = alarm ?: AlarmSettings().fromLastAlarm(model.lastAlarm),
                    trip = trip,
                    onChange = {
                        model.saveAlarm(it)
                        navHostController.popBackStack()
                    },
                )
            }
        }

        composable(
            route = "${MainActivityRoute.RingAlarm.route}/{tripId}",
            arguments = listOf(
                MainActivityParams.tripId
            ),
        ) { context ->
            val params = getFromContextArgs(context.arguments)
            val trip = params.trip
            // Fetch alarm even if it has already fired
            val alarm = model.alarms.firstOrNull { it.tripId == trip?.getId() }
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
                    StopName(name = formatStationName(model.origin.name))
                    Text(
                        text = stringResource(R.string.loading),
                        color = if (model.isAmbient()) Color.Unspecified else MaterialTheme.colors.secondary
                    )
                    StopName(name = formatStationName(model.destination.name))
                }
            } else {
                Column {
                    CenterRow {
                        Text(text = if (model.hasError()) "Failed to load trips" else "No trips found")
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
                    val isChangeoverImpossible = journey?.getChangeoverStatus()
                    CompactButton(
                        enabled = journey != null,
                        colors = iconButtonColors(
                            color = if (isChangeoverImpossible != null) {
                                getChangeoverColor(changeoverStatus = isChangeoverImpossible)
                            } else if (model.hasSelectedTrip() && currentJourney.source is JourneySource.Selected) {
                                Green500
                            } else MaterialTheme.colors.primary
                        ),
                        onClick = {
                            if (journey != null) {
                                navHostController.navigate(route = "${MainActivityRoute.TripDetails.route}/${journey.getId()}")
                            }
                        },
                    ) {
                        Icon(
                            imageVector = Route.takeUnless { isChangeoverImpossible != null }
                                ?: Transfer,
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
        model = MockTripViewModel(),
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

