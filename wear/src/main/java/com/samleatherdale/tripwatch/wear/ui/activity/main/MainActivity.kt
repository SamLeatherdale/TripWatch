/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter and
 * https://github.com/android/wear-os-samples/tree/main/ComposeAdvanced to find the most up to date
 * changes to the libraries and their usages.
 */

package com.samleatherdale.tripwatch.wear.ui.activity.main

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.*
import androidx.wear.compose.material.*
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.google.android.horologist.compose.layout.ScalingLazyColumnDefaults
import com.google.android.horologist.compose.layout.ScalingLazyColumnState
import com.google.android.horologist.compose.navscaffold.ExperimentalHorologistComposeLayoutApi
import com.google.android.horologist.compose.navscaffold.WearNavScaffold
import com.google.android.horologist.compose.navscaffold.scrollable
import com.samleatherdale.tripwatch.common.data.AppContainer
import com.samleatherdale.tripwatch.common.data.DefaultAppContainer
import com.samleatherdale.tripwatch.common.icons.CompareArrowsVert
import com.samleatherdale.tripwatch.common.icons.Directions
import com.samleatherdale.tripwatch.common.icons.ListGo
import com.samleatherdale.tripwatch.common.model.*
import com.samleatherdale.tripwatch.common.theme.Green500
import com.samleatherdale.tripwatch.common.theme.Red500
import com.samleatherdale.tripwatch.common.util.formatStationName
import com.samleatherdale.tripwatch.common.util.getPlatformName
import com.samleatherdale.tripwatch.wear.BuildConfig
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.ui.activity.settings.SettingsActivity
import com.samleatherdale.tripwatch.wear.ui.components.*
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.util.getRelativeTimeInfo
import com.samleatherdale.tripwatch.wear.util.Preferences
import java.time.ZonedDateTime

class MainActivity : ComponentActivity() {
    private lateinit var container: AppContainer
    private lateinit var navController: NavHostController
    private lateinit var tripViewModel: TripViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        container = DefaultAppContainer(BuildConfig.API_KEY)
        val preferences = Preferences(this)
        tripViewModel = TripViewModel(container.apiRepository, preferences)
        tripViewModel.enableTimerAndFetch()
        setContent {
            navController = rememberSwipeDismissableNavController()
            LaunchedEffect(Unit) {
                navController.addOnDestinationChangedListener { _: NavController, dest: NavDestination, _: Bundle? ->
                    tripViewModel.isTripList = dest.route == MainActivityRoute.TripList.route
                    tripViewModel.getTrips()
                }
            }
            WearApp(model = tripViewModel, navHostController = navController)
        }
    }

    override fun onResume() {
        super.onResume()
        tripViewModel.refreshPreferences()
        tripViewModel.enableTimerAndFetch()
    }

    override fun onPause() {
        super.onPause()
        tripViewModel.disableTimer()
    }
}

data class LegInfo(
    var name: String,
    var transport: TripPlannerTransportation?,
    var icon: ImageVector
)

@OptIn(ExperimentalHorologistComposeLayoutApi::class)
@Composable
fun WearApp(navHostController: NavHostController, model: TripViewModel) {
    fun onSelectTrip(trip: TripPlannerJourney?) {
        model.selectTrip(trip)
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
        navHostController.navigate(route = "${MainActivityRoute.StopDetails.route}/${trip.getId()}/${leg.legIndex}")
    }

    fun onViewAlerts(trip: TripPlannerJourney, leg: TripPlannerLeg) {
        navHostController.navigate(route = "${MainActivityRoute.AlertList.route}/${trip.getId()}/${leg.legIndex}")
    }

    fun onViewAlert(trip: TripPlannerJourney, leg: TripPlannerLeg, alert: TripPlannerAlert) {
        navHostController.navigate(route = "${MainActivityRoute.AlertDetails.route}/${trip.getId()}/${leg.legIndex}/${alert.id}")
    }

    WearNavScaffold(
        navController = navHostController,
        startDestination = MainActivityRoute.Main.route
    ) {
        composable(route = MainActivityRoute.Main.route) {
            TripViewScreen(model = model, navHostController = navHostController)
        }
        scrollable(
            route = MainActivityRoute.TripList.route,
            columnStateFactory = columnStartCentered
        ) { context ->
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
                navHostController.popBackStack(
                    route = MainActivityRoute.TripList.route,
                    inclusive = false
                )
            } else {
                TripDetailsScreen(
                    state = context.scrollableState,
                    model = model,
                    trip = trip,
                    onSelectTrip = { onSelectTrip(it) },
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
                navHostController.popBackStack(
                    route = "${MainActivityRoute.TripDetails.route}/${tripId}",
                    inclusive = false
                )
            } else {
                LegDetailsScreen(
                    state = context.scrollableState,
                    model = model,
                    leg = leg,
                    onViewStops = { onViewStops(trip, leg) },
                    onViewAlerts = { onViewAlerts(trip, leg) }
                )
            }
        }

        scrollable(
            route = "${MainActivityRoute.StopDetails.route}/{tripId}/{legIdx}",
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
            if (leg == null) {
                navHostController.popBackStack(
                    route = "${MainActivityRoute.TripDetails.route}/${tripId}",
                    inclusive = false
                )
            } else {
                StopDetailsScreen(
                    state = context.scrollableState,
                    model = model,
                    leg = leg,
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
            val leg = legIdx?.let { trip?.getLegByIndex(legIdx) }
            if (trip == null || leg == null) {
                navHostController.popBackStack(
                    route = "${MainActivityRoute.TripDetails.route}/${tripId}",
                    inclusive = false
                )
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
                navHostController.popBackStack(
                    route = "${MainActivityRoute.TripDetails.route}/${tripId}",
                    inclusive = false
                )
            } else {
                AlertDetailsScreen(
                    state = context.scrollableState,
                    alert = alert
                )
            }
        }
    }
}

sealed class MainActivityRoute(val route: String) {
    object Main : MainActivityRoute("main")
    object TripList : MainActivityRoute("tripList")
    object TripDetails : MainActivityRoute("tripDetails")
    object LegDetails : MainActivityRoute("legDetails")
    object StopDetails : MainActivityRoute("stopDetails")
    object AlertList : MainActivityRoute("alertList")
    object AlertDetails : MainActivityRoute("alertDetails")
}

@Composable
fun TripViewScreen(model: TripViewModelInterface, navHostController: NavHostController) {
    AppTheme {
        RefreshTimer(
            lastRefresh = model.lastRefresh,
            isLoading = model.isLoading,
            modifier = Modifier
                .fillMaxSize()
                .zIndex(-1f)
        )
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

    val uiState = if (model.isNavigation) model.tripTrackState else model.tripListState
    var tripUiElements: TripUiElements? = null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 8.dp, bottom = 12.dp),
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
                RefreshButton(
                    retryAction = { model.getTrips() },
                    isError = model.isError != null,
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
            }

            when (uiState) {
                is TripUiState.Initial -> Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StopName(name = formatStationName(model.originName))
                    Text(
                        text = stringResource(R.string.loading),
                        color = MaterialTheme.colors.secondary
                    )
                    StopName(name = formatStationName(model.destinationName))
                }
                is TripUiState.Success -> Column {
                    tripUiElements = mainTripDetails(model = model, uiState = uiState)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(buttonRowHeight),
                horizontalArrangement = Arrangement.Center
            ) {
                CompactButton(
                    onClick = { navHostController.navigate(MainActivityRoute.TripList.route) },
                    colors = iconButtonColors()
                ) {
                    Icon(
                        imageVector = tripUiElements?.tripListIcon ?: ListGo,
                        contentDescription = "Trip list",
                        modifier = iconModifier
                    )
                }
                CompactButton(
                    colors = iconButtonColors(
                        color = if (model.isNavigation) {
                            if (tripUiElements?.journey != null) Green500 else Red500
                        } else MaterialTheme.colors.primary
                    ),
                    onClick = {
                        if (model.isNavigation && tripUiElements?.journey != null) {
                            navHostController.navigate(route = "${MainActivityRoute.TripDetails.route}/${tripUiElements!!.journey!!.getId()}")
                        } else {
                            model.toggleIsNavigation()
                        }
                    },
                ) {
                    Icon(
                        imageVector = Directions,
                        contentDescription = "Navigation",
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
    }


    if (tripUiElements?.journey != null && tripUiElements?.tripDurationStart != null) {
        BottomTimeText(
            depart = tripUiElements!!.tripDurationStart!!,
            arrive = tripUiElements!!.journey!!.getArrivalEst()
        )
    }
}

@Composable
fun StopInfo(info: LegInfo, isNavigation: Boolean) {
    val platform = getPlatformName(info.name)
    val name = formatStationName(info.name, platform.isNotEmpty())
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
    ) {
        val maximumWidth = maxWidth
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isNavigation) {
                Icon(
                    imageVector = info.icon,
                    contentDescription = info.icon.name,
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .size(18.dp),
                    tint = Color.Gray
                )
            }
            StopName(
                name = name,
                modifier = Modifier.widthIn(max = maximumWidth - 80.dp)
            )
            if (platform.isNotEmpty()) {
                Box(modifier = Modifier.padding(start = 4.dp)) {
                    TransportIcon(
                        color = MaterialTheme.colors.background,
                        text = platform,
                        shape = RectangleShape,
                    )
                }
            }
            val transport = info.transport
            if (transport != null && transport.resolveName().isNotEmpty()) {
                Box(modifier = Modifier.padding(start = 4.dp)) {
                    TransportIcon(transport = transport)
                }
            }
        }
    }
}

@Composable
fun StopName(name: String, modifier: Modifier = Modifier) {
    Text(
        modifier = modifier,
        text = name,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
fun NextEventTime(
    departureEst: ZonedDateTime,
    departurePlanned: ZonedDateTime,
    isError: Boolean,
    isArrival: Boolean = false
) {
    val info = getRelativeTimeInfo(departureEst, departurePlanned)
    val text = if (isArrival) {
        val arrivalText = if (info.isUpcoming) "arriving" else "arrived"
        "$arrivalText ${info.relTime}"
    } else {
        "${info.relTime} / ${info.absTime}"
    }
    Text(
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
        color = if (isError || (isArrival && !info.isUpcoming)) Color.Unspecified else info.color.fg,
        text = text,
        fontSize = if (LocalConfiguration.current.screenHeightDp >= 200) 18.sp else 16.sp
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun DefaultPreview() {
    TripViewScreen(
        model = MockTripViewModel(
            tripListState = TripUiState.Success(getTripPlannerResponseExample())
        ),
        navHostController = rememberSwipeDismissableNavController()
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun EarlyPreview() {
    TripViewScreen(
        model = MockTripViewModel(
            tripListState = TripUiState.Success(getTripPlannerResponseEarlyExample()),
            savedTrip = MockSavedTripPlannerJourney("122V.959.133.12.A.8.74118085")
        ),
        navHostController = rememberSwipeDismissableNavController()
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun LatePreview() {
    TripViewScreen(
        model = MockTripViewModel(
            tripListState = TripUiState.Success(getTripPlannerResponseLateExample()),
            savedTrip = MockSavedTripPlannerJourney("test")
        ),
        navHostController = rememberSwipeDismissableNavController()
    )
}


@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun EmptyPreview() {
    TripViewScreen(
        model = MockTripViewModel(
            tripListState = TripUiState.Success(listOf())
        ),
        navHostController = rememberSwipeDismissableNavController()
    )
}

@Preview(device = Devices.WEAR_OS_LARGE_ROUND, showSystemUi = true)
@Composable
fun NoSelectedTrip() {
    TripViewScreen(
        model = MockTripViewModel(
            tripListState = TripUiState.Success(getTripPlannerResponseLateExample()),
            savedTrip = MockSavedTripPlannerJourney(
                realtimeId = ""
            ),
            isNavigation = true,
        ),
        navHostController = rememberSwipeDismissableNavController()
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun LoadingPreview() {
    TripViewScreen(
        model = MockTripViewModel(
            tripListState = TripUiState.Initial
        ),
        navHostController = rememberSwipeDismissableNavController()
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun ErrorPreview() {
    TripViewScreen(
        model = MockTripViewModel(
            tripListState = TripUiState.Success(getTripPlannerResponseExample()),
            isError = Exception("Test")
        ),
        navHostController = rememberSwipeDismissableNavController()
    )
}


