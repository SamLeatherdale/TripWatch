/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter and
 * https://github.com/android/wear-os-samples/tree/main/ComposeAdvanced to find the most up to date
 * changes to the libraries and their usages.
 */

package com.samleatherdale.trainwatch.presentation

import android.content.Intent
import android.os.Bundle
import android.util.Log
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
import androidx.navigation.NavHostController
import androidx.wear.compose.foundation.*
import androidx.wear.compose.material.*
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.samleatherdale.trainwatch.R
import com.samleatherdale.trainwatch.data.AppContainer
import com.samleatherdale.trainwatch.data.DefaultAppContainer
import com.samleatherdale.trainwatch.materialicons.*
import com.samleatherdale.trainwatch.model.TripPlannerTransportation
import com.samleatherdale.trainwatch.model.getTripPlannerResponseEarlyExample
import com.samleatherdale.trainwatch.model.getTripPlannerResponseExample
import com.samleatherdale.trainwatch.model.getTripPlannerResponseLateExample
import com.samleatherdale.trainwatch.presentation.settings.SettingsActivity
import com.samleatherdale.trainwatch.presentation.theme.ColorVeryLate
import com.samleatherdale.trainwatch.presentation.theme.TrainWatchTheme
import com.samleatherdale.trainwatch.presentation.theme.getLineColor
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
            WearApp(tripViewModel = tripViewModel, navHostController = navController)
        }
    }

    override fun onResume() {
        super.onResume()
        tripViewModel.enableTimerAndFetch()
    }

    override fun onPause() {
        super.onPause()
        tripViewModel.disableTimer()
    }
}

@Composable
fun WearApp(navHostController: NavHostController, tripViewModel: TripViewModelInterface) {
    SwipeDismissableNavHost(
        navController = navHostController,
        startDestination = MainActivityRoute.Main.route
    ) {
        composable(route = MainActivityRoute.Main.route) {
            TripViewScreen(tripViewModel = tripViewModel, navHostController = navHostController)
        }
        composable(route = MainActivityRoute.TripList.route) {
            TripListScreen(tripViewModel = tripViewModel, navHostController = navHostController)
        }
    }
}

sealed class MainActivityRoute(val route: String) {
    object Main : MainActivityRoute("main")
    object TripList : MainActivityRoute("tripList")
}

@Composable
fun TripViewScreen(tripViewModel: TripViewModelInterface, navHostController: NavHostController) {
    TrainWatchTheme {
        Scaffold(
            timeText = { TimeText() }
        ) {
            if (tripViewModel.lastRefresh != null) {
                RefreshTimer(lastRefresh = tripViewModel.lastRefresh)
            }
            DetailsScreen(tripViewModel = tripViewModel, navHostController = navHostController)
        }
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
        }
    }

}

@Composable
fun DetailsScreen(
    tripViewModel: TripViewModelInterface,
    navHostController: NavHostController
) {
    val context = LocalContext.current
    val retryAction = { tripViewModel.getTrips() }
    val refreshIcon =
        if (tripViewModel.isError != null) CloudOff else Icons.Default.Refresh
    val refreshBg =
        if (tripViewModel.isError != null) ColorVeryLate.bg else MaterialTheme.colors.primary
    val iconModifier = Modifier.size(24.dp)
    val uiState = tripViewModel.tripUiState
    var departureEst: ZonedDateTime? = null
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
                enabled = !tripViewModel.isLoading,
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = refreshBg
                )
            ) {
                Icon(
                    imageVector = refreshIcon,
                    contentDescription = "Refresh",
                    modifier = iconModifier
                )
            }
            CompactButton(
                onClick = { tripViewModel.reverseTrip() },
                enabled = !tripViewModel.isLoading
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
                if (tripViewModel.selectedTrip != null) {
                    val selectedTrip = uiState.journeys.find {
                        it.getId() == tripViewModel.selectedTrip
                    }
                    if (selectedTrip != null) {
                        journey = selectedTrip
                        tripListIcon = ListCheck
                    } else {
                        tripListIcon = ListCross
                    }
                }
                val firstLeg = journey.legs.first()
                val lastLeg = journey.legs.last()
                val lastLegTransport = if (journey.legs.size > 1) lastLeg.transportation else null

                departureEst = journey.getDepartureEst()
                arrival = journey.getArrivalEst()

                Center {
                    StopName(name = journey.getFromName(), transport = firstLeg.transportation)
                    DepartTime(
                        isError = tripViewModel.isError != null,
                        departureEst = departureEst,
                        departurePlanned = journey.getDeparturePlanned()
                    )
                    StopName(name = journey.getToName(), transport = lastLegTransport)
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
            ) {
                Icon(
                    imageVector = tripListIcon,
                    contentDescription = "Trip list",
                    modifier = iconModifier
                )
            }
            CompactButton(onClick = {
                context.startActivity(Intent(context, SettingsActivity::class.java))
            }) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    modifier = iconModifier
                )
            }
        }
    }

    if (departureEst != null && arrival != null) {
        BottomTimeText(
            depart = departureEst,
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
fun StopName(name: String, transport: TripPlannerTransportation?) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
    ) {
        val mWidth = maxWidth
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                modifier = Modifier.widthIn(max = mWidth - 60.dp),
                text = formatStationName(name),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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
        )
    }
}

@Composable
fun DepartTime(departureEst: ZonedDateTime, departurePlanned: ZonedDateTime, isError: Boolean) {
    val info = getDepartTimeInfo(departureEst, departurePlanned)
    Text(
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
        color = if (isError) Color.Unspecified else info.color.fg,
        text = "${info.absTime} / ${info.relTime}",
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
        tripViewModel = MockTripViewModel(
            tripUiState = TripUiState.Success(getTripPlannerResponseExample())
        ),
        navHostController = rememberSwipeDismissableNavController()
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun EarlyPreview() {
    TripViewScreen(
        tripViewModel = MockTripViewModel(
            tripUiState = TripUiState.Success(getTripPlannerResponseEarlyExample()),
            selectedTrip = "122V.959.133.12.A.8.74118085"
        ),
        navHostController = rememberSwipeDismissableNavController()
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun LatePreview() {
    TripViewScreen(
        tripViewModel = MockTripViewModel(
            tripUiState = TripUiState.Success(getTripPlannerResponseLateExample()),
            selectedTrip = "test"
        ),
        navHostController = rememberSwipeDismissableNavController()
    )
}


@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun EmptyPreview() {
    TripViewScreen(
        tripViewModel = MockTripViewModel(
            tripUiState = TripUiState.Success(listOf())
        ),
        navHostController = rememberSwipeDismissableNavController()
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun LoadingPreview() {
    TripViewScreen(
        tripViewModel = MockTripViewModel(
            tripUiState = TripUiState.Initial
        ),
        navHostController = rememberSwipeDismissableNavController()
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun ErrorPreview() {
    TripViewScreen(
        tripViewModel = MockTripViewModel(
            tripUiState = TripUiState.Success(getTripPlannerResponseExample()),
            isError = Exception("Test")
        ),
        navHostController = rememberSwipeDismissableNavController()
    )
}


