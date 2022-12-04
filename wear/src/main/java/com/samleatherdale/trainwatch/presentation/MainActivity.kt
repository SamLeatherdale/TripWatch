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
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.*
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
import androidx.wear.compose.foundation.*
import androidx.wear.compose.material.*
import com.samleatherdale.trainwatch.R
import com.samleatherdale.trainwatch.data.AppContainer
import com.samleatherdale.trainwatch.data.DefaultAppContainer
import com.samleatherdale.trainwatch.materialicons.ArriveLocation
import com.samleatherdale.trainwatch.materialicons.CompareArrowsVert
import com.samleatherdale.trainwatch.materialicons.TripTime
import com.samleatherdale.trainwatch.model.*
import com.samleatherdale.trainwatch.presentation.settings.SettingsActivity
import com.samleatherdale.trainwatch.presentation.theme.*
import com.samleatherdale.trainwatch.presentation.viewmodel.TripUiState
import com.samleatherdale.trainwatch.presentation.viewmodel.TripViewModel
import java.time.*
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

class MainActivity : ComponentActivity() {
    private lateinit var container: AppContainer
    private lateinit var tripViewModel: TripViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        container = DefaultAppContainer()
        val preferences = Preferences(this)
        tripViewModel = TripViewModel(container.apiRepository, preferences)
        setContent {
            TrainWatchTheme {
                WearApp(tripViewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        tripViewModel.getTrips()
    }

    override fun onPause() {
        super.onPause()
        tripViewModel.stopTimer()
    }
}

@Composable
fun WearApp(tripViewModel: TripViewModel) {
    val uiState = tripViewModel.tripUiState
    val retryAction = { tripViewModel.getTrips() }
    val reverseAction = tripViewModel::reverseTrip

    MainScreenWrapper(lastRefresh = tripViewModel.lastRefresh) {
        when (uiState) {
            is TripUiState.Loading -> LoadingScreen()
            is TripUiState.Success -> DetailsScreen(
                response = uiState.response,
                isLoading = tripViewModel.isLoading,
                retryAction = retryAction,
                reverseAction = reverseAction
            )
            is TripUiState.Error -> ErrorScreen(retryAction)
        }
    }
}

@Composable
fun MainScreenWrapper(lastRefresh: LocalDateTime?, content: @Composable () -> Unit) {
    RefreshTimer(lastRefresh)
    BoxWithConstraints(
        modifier = Modifier.zIndex(-1f)
    ) {
        TimeText()
    }
    content()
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
                text =
                DateTimeFormatter.ofLocalizedTime(
                    FormatStyle.SHORT
                ).format(arrive),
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
    response: TripPlannerResponse,
    isLoading: Boolean,
    retryAction: () -> Unit,
    reverseAction: () -> Unit,
) {
    val context = LocalContext.current
    var departureEst: ZonedDateTime? = null
    var arrival: ZonedDateTime? = null

    if (response.journeys.isNotEmpty()) {
        val next = response.journeys.first()
        val firstLeg = next.legs.first()
        val lastLeg = next.legs.last()

        val fromName = firstLeg.origin.resolveName()
        val toName = lastLeg.destination.resolveName()
        val departureEstStr = firstLeg.origin.departureTimeEstimated
        val departurePlannedStr = firstLeg.origin.departureTimePlanned
        val arrivalStr = lastLeg.destination.arrivalTimeEstimated

        departureEst = parseApiDateTime(departureEstStr)
        val departurePlanned = parseApiDateTime(departurePlannedStr)
        arrival = parseApiDateTime(arrivalStr)

        Center {
            StopName(name = fromName, transport = firstLeg.transportation)
            DepartTime(departureEst = departureEst, departurePlanned = departurePlanned)
            StopName(name = toName, transport = lastLeg.transportation)
        }
    } else {
        Center {
            Text(text = "No trips found 🤷")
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
            CompactButton(onClick = retryAction, enabled = !isLoading) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = "Refresh")
            }
            CompactButton(onClick = reverseAction) {
                Icon(imageVector = CompareArrowsVert, contentDescription = "Reverse")
            }
            CompactButton(onClick = {
                context.startActivity(Intent(context, SettingsActivity::class.java))
            }) {
                Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings")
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
fun StopName(name: String, transport: TripPlannerTransportation) {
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
            if (transport.resolveName().isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .padding(start = 8.dp)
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

        }
    }
}

@Composable
fun DepartTime(departureEst: ZonedDateTime, departurePlanned: ZonedDateTime) {
    val formatter = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
    val formattedDepartureTime = formatter.format(departureEst)
    val minutesLate = getMinsLate(planned = departurePlanned, estimated = departureEst)
    val minsLateColor = when {
        minutesLate > 0 -> ColorLate
        minutesLate < 0 -> ColorEarly
        else -> ColorOnTime
    }

    Text(
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
        color = minsLateColor,
        text = "$formattedDepartureTime / ${getRelativeTimeString(departureEst)}",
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
fun ErrorScreen(retryAction: () -> Unit) {
    Center {
        Text(text = stringResource(R.string.loading_failed), color = MaterialTheme.colors.error)
        Button(onClick = retryAction) {
            Text(stringResource(R.string.retry))
        }
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun DefaultPreview() {
    MainScreenWrapper(lastRefresh = LocalDateTime.now()) {
        DetailsScreen(
            response = getTripPlannerResponseExample(),
            isLoading = false,
            retryAction = { },
            reverseAction = { })
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun LatePreview() {
    MainScreenWrapper(lastRefresh = LocalDateTime.now()) {
        DetailsScreen(
            response = getTripPlannerResponseLateExample(),
            isLoading = true,
            retryAction = { },
            reverseAction = { })
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun EarlyPreview() {
    MainScreenWrapper(lastRefresh = LocalDateTime.now()) {
        DetailsScreen(
            response = getTripPlannerResponseEarlyExample(),
            isLoading = true,
            retryAction = { },
            reverseAction = { })
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun EmptyPreview() {
    MainScreenWrapper(lastRefresh = LocalDateTime.now()) {
        DetailsScreen(
            response = TripPlannerResponse(
                version = "",
                systemMessages = listOf(),
                journeys = listOf()
            ),
            isLoading = false,
            retryAction = { },
            reverseAction = { })
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun LoadingPreview() {
    MainScreenWrapper(lastRefresh = LocalDateTime.now()) {
        LoadingScreen()
    }

}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun ErrorPreview() {
    MainScreenWrapper(lastRefresh = LocalDateTime.now()) {
        ErrorScreen(
            retryAction = { }
        )
    }
}


