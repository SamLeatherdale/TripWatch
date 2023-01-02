/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter and
 * https://github.com/android/wear-os-samples/tree/main/ComposeAdvanced to find the most up to date
 * changes to the libraries and their usages.
 */

package com.samleatherdale.trainwatch.presentation

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.*
import androidx.wear.compose.foundation.*
import androidx.wear.compose.material.*
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.google.android.horologist.compose.navscaffold.WearNavScaffold
import com.google.android.horologist.compose.navscaffold.scalingLazyColumnComposable
import com.samleatherdale.trainwatch.R
import com.samleatherdale.trainwatch.data.AppContainer
import com.samleatherdale.trainwatch.data.DefaultAppContainer
import com.samleatherdale.trainwatch.materialicons.*
import com.samleatherdale.trainwatch.model.*
import com.samleatherdale.trainwatch.presentation.components.TripDetailsScreen
import com.samleatherdale.trainwatch.presentation.settings.SettingsActivity
import com.samleatherdale.trainwatch.presentation.theme.*
import com.samleatherdale.trainwatch.presentation.viewmodel.MockTripViewModel
import com.samleatherdale.trainwatch.presentation.viewmodel.TripUiState
import com.samleatherdale.trainwatch.presentation.viewmodel.TripViewModel
import com.samleatherdale.trainwatch.presentation.viewmodel.TripViewModelInterface
import java.time.LocalDateTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

class MainActivity : ComponentActivity() {
    private lateinit var container: AppContainer
    private lateinit var navController: NavHostController
    private lateinit var tripViewModel: TripViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        container = DefaultAppContainer()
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

@Composable
fun WearApp(navHostController: NavHostController, model: TripViewModel) {
    fun onSelectTrip(trip: TripPlannerJourney?) {
        model.selectTrip(trip)
        navHostController.popBackStack(
            route = MainActivityRoute.Main.route,
            inclusive = false
        )
    }
    WearNavScaffold(
        navController = navHostController,
        startDestination = MainActivityRoute.Main.route
    ) {
        composable(route = MainActivityRoute.Main.route) {
            TripViewScreen(model = model, navHostController = navHostController)
        }
        scalingLazyColumnComposable(
            route = MainActivityRoute.TripList.route,
            scrollStateBuilder = { ScalingLazyListState() }
        ) { context ->
            TripListScreen(
                model = model,
                navHostController = navHostController,
                state = context.scrollableState,
                onSelectTrip = { onSelectTrip(it) }
            )
        }
        scalingLazyColumnComposable(
            route = "${MainActivityRoute.TripDetails.route}/{tripId}",
            arguments = listOf(navArgument("tripId") { type = NavType.StringType }),
            scrollStateBuilder = { ScalingLazyListState() }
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
                    navHostController = navHostController,
                    model = model,
                    trip = trip,
                    onSelectTrip = { onSelectTrip(it) },
                )
            }
        }
    }
}

sealed class MainActivityRoute(val route: String) {
    object Main : MainActivityRoute("main")
    object TripList : MainActivityRoute("tripList")
    object TripDetails : MainActivityRoute("tripDetails")
}

@Composable
fun TripViewScreen(model: TripViewModelInterface, navHostController: NavHostController) {
    AppTheme {
        if (model.lastRefresh != null) {
            RefreshTimer(lastRefresh = model.lastRefresh)
        }
        DetailsScreen(model = model, navHostController = navHostController)
    }
}

@Composable
fun Center(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        content()
    }
}

@Composable
fun BottomTimeText(depart: ZonedDateTime, arrive: ZonedDateTime) {
    val iconModifier = Modifier.size(14.dp)
    CurvedLayout(
        anchor = 90f,
        angularDirection = CurvedDirection.Angular.CounterClockwise,
        modifier = Modifier.padding(bottom = 4.dp)
    ) {
        curvedRow {
            curvedComposable(
                modifier = CurvedModifier.padding(
                    outer = 0.dp,
                    inner = 0.dp,
                    before = 0.dp,
                    after = 4.dp
                )
            ) {
                Icon(
                    imageVector = TripTime,
                    contentDescription = "Trip time",
                    modifier = iconModifier
                )
            }
            curvedText(
                text = getRelativeTimeString(arrive, depart, false),
                fontSize = 12.sp,
            )
            curvedComposable {
                Icon(
                    imageVector = ArriveLocation,
                    contentDescription = "Arrive",
                    modifier = iconModifier
                )
            }
            curvedText(
                text = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).format(arrive),
                fontSize = 12.sp,
            )
        }
    }

}

@Composable
fun DetailsScreen(
    model: TripViewModelInterface,
    navHostController: NavHostController
) {
    val context = LocalContext.current
    val retryAction = { model.getTrips() }
    val refreshIcon = if (model.isError != null) CloudOff else Icons.Default.Refresh
    val refreshBg = if (model.isError != null) ColorVeryLate.bg else MaterialTheme.colors.primary
    val iconModifier = Modifier.size(24.dp)

    @Composable
    fun iconButtonColors(color: Color? = null) =
        ButtonDefaults.primaryButtonColors(backgroundColor = color ?: MaterialTheme.colors.primary)

    val uiState = if (model.isNavigation) model.tripTrackState else model.tripListState
    var tripDurationStart: ZonedDateTime? = null
    var arrival: ZonedDateTime? = null
    var tripListIcon = ListGo

    Column(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(-1f),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = 25.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            CompactButton(
                onClick = retryAction,
                enabled = !model.isLoading,
                colors = iconButtonColors(
                    color = refreshBg
                )
            ) {
                Icon(
                    imageVector = refreshIcon,
                    contentDescription = "Refresh",
                    modifier = iconModifier
                )
            }
            CompactButton(
                onClick = { model.reverseTrip() },
                enabled = !model.isLoading,
                colors = iconButtonColors()
            ) {
                Icon(
                    imageVector = CompareArrowsVert,
                    contentDescription = "Reverse",
                    modifier = iconModifier
                )
            }
        }
    }

    when (uiState) {
        is TripUiState.Initial -> LoadingScreen()
        is TripUiState.Success ->
            if (uiState.journeys.isNotEmpty()) {
                var journey = uiState.journeys.first()

                // First, check which trip we're taking
                val savedTrip = model.savedTrip
                if (savedTrip != null) {
                    val selectedTrip = uiState.journeys.find {
                        it.getId() == savedTrip.realtimeId
                    }
                    if (selectedTrip == null) {
                        tripListIcon = ListCross
                    } else {
                        tripListIcon = ListCheck
                        journey = selectedTrip
                    }
                }

                // Default to trip overview mode
                val currentLeg = journey.legs.first()
                val lastLeg = journey.legs.last()
                var onFinalLeg = false

                val fromInfo = LegInfo(
                    name = journey.getFromName(),
                    transport = currentLeg.transportation,
                    icon = LineStart
                )
                val toInfo = LegInfo(
                    name = journey.getToName(),
                    transport = if (journey.legs.size > 1) lastLeg.transportation else null,
                    icon = LineEnd
                )
                var timeEst = journey.getDepartureEst()
                var timePlan = journey.getDeparturePlanned()

                tripDurationStart = journey.getDepartureEst()
                arrival = journey.getArrivalEst()

                // If navigation is on, use turn by turn navigation mode
                if (model.isNavigation) {
                    val currentLegInfo =
                        journey.getLiveLegInfo(model.testOverrideNavTime ?: ZonedDateTime.now())
                    val nextLeg = currentLegInfo.next
                    val futureLeg = currentLegInfo.future

                    tripDurationStart = ZonedDateTime.now()
                    fromInfo.name = nextLeg.origin.resolveName()
                    fromInfo.transport = nextLeg.transportation
                    toInfo.name = nextLeg.destination.resolveName()
                    toInfo.transport = futureLeg?.transportation
                    timeEst = parseApiDateTime(nextLeg.origin.departureTimeEstimated)
                    timePlan = parseApiDateTime(nextLeg.origin.departureTimePlanned)

                    if (!currentLegInfo.isFirst) {
                        fromInfo.icon = Change
                    }
                    if (!currentLegInfo.isLast) {
                        toInfo.icon = Change
                    }
                    if (currentLegInfo.onFinalLeg) {
                        onFinalLeg = true
                        timeEst = parseApiDateTime(nextLeg.destination.arrivalTimeEstimated)
                        timePlan = parseApiDateTime(nextLeg.destination.arrivalTimePlanned)
                    }
                }

                Center {
                    StopInfo(info = fromInfo, isNavigation = model.isNavigation)
                    NextEventTime(
                        isError = model.isError != null,
                        isArrival = onFinalLeg,
                        departureEst = timeEst,
                        departurePlanned = timePlan
                    )
                    StopInfo(info = toInfo, isNavigation = model.isNavigation)
                }
            } else {
                EmptyScreen()
            }
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(-1f),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-25).dp),
            horizontalArrangement = Arrangement.Center
        ) {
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
            if (model.savedTrip != null) {
                CompactButton(
                    colors = iconButtonColors(color = if (model.isNavigation) Green500 else MaterialTheme.colors.primary),
                    onClick = {
                        model.toggleIsNavigation()
                    },
                ) {
                    Icon(
                        imageVector = Directions,
                        contentDescription = "Navigation",
                        modifier = iconModifier
                    )
                }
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

    if (tripDurationStart != null && arrival != null) {
        BottomTimeText(
            depart = tripDurationStart,
            arrive = arrival
        )
    }
}

@Composable
fun EmptyScreen() {
    Center {
        Text(text = "No trips found 🤷")
    }
}

@Composable
fun StopInfo(info: LegInfo, isNavigation: Boolean) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
    ) {
        val mWidth = maxWidth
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
                        .padding(end = 8.dp)
                        .size(18.dp),
                    tint = Color.Gray
                )
            }
            Text(
                modifier = Modifier.widthIn(max = mWidth - 80.dp),
                text = formatStationName(info.name),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val transport = info.transport
            if (transport != null && transport.resolveName().isNotEmpty()) {
                Box(modifier = Modifier.padding(start = 8.dp)) {
                    LineIcon(transport = transport)
                }
            }
        }
    }
}

@Composable
fun LineIcon(transport: TripPlannerTransportation) {
    Box(
        modifier = Modifier
            .background(
                color = getLineColor(transport),
                shape = CircleShape
            )
            .border(
                width = 1.dp, color = Color.White, shape = CircleShape
            )
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Text(
            text = transport.resolveName(),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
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
        fontSize = 18.sp
    )
}

@Composable
fun RefreshTimer(lastRefresh: LocalDateTime?) {
    val animatedPercentage = remember(lastRefresh) { Animatable(initialValue = 0f) }
    LaunchedEffect(lastRefresh) {
        animatedPercentage.snapTo(targetValue = 0f)
        animatedPercentage.animateTo(
            targetValue = 1f, animationSpec = tween(
                durationMillis = 30000,
                easing = LinearEasing
            )
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .zIndex(-2f)
            .background(MaterialTheme.colors.background)
    ) {
        CircularProgressIndicator(
            progress = animatedPercentage.value,
            modifier = Modifier.fillMaxSize(),
            strokeWidth = 4.dp
        )
    }
}

/**
 * The home screen displaying the loading message.
 */
@Composable
fun LoadingScreen() {
    Center {
        LoadingSpinner()
        Text(text = stringResource(R.string.loading))
    }
}

/**
 * The home screen displaying error message with re-attempt button.
 */
@Composable
fun ErrorScreen() {
    Center {
        Text(text = stringResource(R.string.loading_failed), color = MaterialTheme.colors.error)
    }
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


