/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter and
 * https://github.com/android/wear-os-samples/tree/main/ComposeAdvanced to find the most up to date
 * changes to the libraries and their usages.
 */

package com.samleatherdale.trainwatch.presentation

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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.wear.compose.foundation.ArcPaddingValues
import androidx.wear.compose.foundation.CurvedRow
import androidx.wear.compose.material.*
import com.samleatherdale.trainwatch.R
import com.samleatherdale.trainwatch.data.AppContainer
import com.samleatherdale.trainwatch.data.DefaultAppContainer
import com.samleatherdale.trainwatch.materialicons.ArriveLocation
import com.samleatherdale.trainwatch.materialicons.CompareArrowsVert
import com.samleatherdale.trainwatch.materialicons.TripTime
import com.samleatherdale.trainwatch.model.TripPlannerResponse
import com.samleatherdale.trainwatch.model.getTripPlannerResponseEarlyExample
import com.samleatherdale.trainwatch.model.getTripPlannerResponseExample
import com.samleatherdale.trainwatch.model.getTripPlannerResponseLateExample
import com.samleatherdale.trainwatch.presentation.theme.*
import java.time.*
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

class MainActivity : ComponentActivity() {
    lateinit var container: AppContainer
    lateinit var tripViewModel: TripViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        container = DefaultAppContainer()
        tripViewModel = TripViewModel(container.apiRepository)
        setContent {
            TrainWatchTheme {
                WearApp(tripViewModel)
            }
        }
    }
}

@Composable
fun WearApp(tripViewModel: TripViewModel, modifier: Modifier = Modifier) {
    val uiState = tripViewModel.tripUiState
    val retryAction = tripViewModel::getTrips
    val reverseAction = tripViewModel::reverseTrip

    MainScreenWrapper(lastRefresh = tripViewModel.lastRefresh) {
        when (uiState) {
            is TripUiState.Loading -> LoadingScreen(modifier)
            is TripUiState.Success -> DetailsScreen(
                response = uiState.response,
                isLoading = tripViewModel.isLoading,
                retryAction = retryAction,
                reverseAction = reverseAction
            )
            is TripUiState.Error -> ErrorScreen(retryAction, modifier)
        }
    }
}

@OptIn(ExperimentalWearMaterialApi::class)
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
    val iconModifier = Modifier
        .rotate(180f)
        .size(14.dp)
    CurvedRow(
        anchor = 90f
    ) {
        // Because we're upside down, list in reverse order
        CurvedText(
            text = getRelativeTimeString(arrive, depart, false),
            clockwise = false,
            fontSize = 12.sp,
            contentArcPadding = ArcPaddingValues(outer = 4.dp)
        )
        Icon(
            imageVector = TripTime,
            contentDescription = "Trip time",
            modifier = iconModifier
        )
        CurvedText(
            text =
            DateTimeFormatter.ofLocalizedTime(
                FormatStyle.SHORT
            ).format(arrive),
            clockwise = false,
            fontSize = 12.sp,
            contentArcPadding = ArcPaddingValues(outer = 4.dp, end = 12.dp)
        )
        Icon(
            imageVector = ArriveLocation, contentDescription = "Arrive", modifier = iconModifier
        )
    }
}

@Composable
fun DetailsScreen(
    response: TripPlannerResponse,
    isLoading: Boolean,
    retryAction: () -> Unit,
    reverseAction: () -> Unit,
) {
    val next = response.journeys.first()
    val firstLeg = next.legs.first()
    val lastLeg = next.legs.last()

    val fromName = firstLeg.origin.disassembledName
    val toName = lastLeg.destination.disassembledName
    val departureEstStr = firstLeg.origin.departureTimeEstimated
    val departurePlannedStr = firstLeg.origin.departureTimePlanned
    val arrivalStr = lastLeg.destination.arrivalTimeEstimated

    val departureEst = parseApiDateTime(departureEstStr)
    val departurePlanned = parseApiDateTime(departurePlannedStr)
    val arrival = parseApiDateTime(arrivalStr)

    Center {
        StopName(name = fromName, line = firstLeg.transportation.disassembledName)
        DepartTime(departureEst = departureEst, departurePlanned = departurePlanned)
        StopName(name = toName, line = lastLeg.transportation.disassembledName)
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
        }
    }

    BottomTimeText(
        depart = departureEst,
        arrive = arrival
    )
}

@Composable
fun StopName(name: String, line: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = formatStationName(name)
        )
        Box(
            modifier = Modifier
                .padding(start = 8.dp)
                .background(
                    color = trainLineColors[line] ?: Color.Transparent,
                    shape = CircleShape
                )
                .border(
                    width = 1.dp, color = Color.White, shape = CircleShape
                )
                .padding(4.dp)
        ) {
            Text(
                text = line,
                fontSize = 10.sp
            )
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
fun LoadingScreen(modifier: Modifier = Modifier) {
    Center {
        CircularProgressIndicator(
            indicatorColor = MaterialTheme.colors.secondary,
            trackColor = MaterialTheme.colors.onBackground.copy(alpha = 0.1f),
            strokeWidth = 4.dp
        )
        Text(text = stringResource(R.string.loading))
    }
}

/**
 * The home screen displaying error message with re-attempt button.
 */
@Composable
fun ErrorScreen(retryAction: () -> Unit, modifier: Modifier = Modifier) {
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
fun LoadingPreview() {
    MainScreenWrapper(lastRefresh = LocalDateTime.now()) {
        LoadingScreen(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colors.background),
        )
    }

}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun ErrorPreview() {
    MainScreenWrapper(lastRefresh = LocalDateTime.now()) {
        ErrorScreen(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colors.background),
            retryAction = { }
        )
    }
}


