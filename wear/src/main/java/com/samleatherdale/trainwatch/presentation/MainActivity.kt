/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter and
 * https://github.com/android/wear-os-samples/tree/main/ComposeAdvanced to find the most up to date
 * changes to the libraries and their usages.
 */

package com.samleatherdale.trainwatch.presentation

import android.os.Bundle
import android.text.format.DateFormat
import android.text.format.DateUtils
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.wear.compose.foundation.CurvedRow
import androidx.wear.compose.material.*
import com.samleatherdale.trainwatch.R
import com.samleatherdale.trainwatch.data.AppContainer
import com.samleatherdale.trainwatch.data.DefaultAppContainer
import com.samleatherdale.trainwatch.materialicons.CompareArrows
import com.samleatherdale.trainwatch.model.TripPlannerResponse
import com.samleatherdale.trainwatch.model.getTripPlannerResponseExample
import com.samleatherdale.trainwatch.presentation.theme.TrainWatchTheme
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
                uiState.response,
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
    TimeFlavourText(
        time = lastRefresh,
    )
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
fun TimeFlavourText(time: LocalDateTime?) {
    CurvedRow(
        anchor = 90f
    ) {
        CurvedText(
            text = if (time !== null) "Refreshed at ${
                DateTimeFormatter.ofLocalizedTime(
                    FormatStyle.SHORT
                ).format(time)
            }" else "",
            clockwise = false,
            fontSize = 12.sp
        )
    }
}

@Composable
fun DetailsScreen(
    response: TripPlannerResponse,
    retryAction: () -> Unit,
    reverseAction: () -> Unit
) {
    val next = response.journeys.first()
    val firstLeg = next.legs.first()

    val fromName = firstLeg.origin.disassembledName
    val toName = next.legs.last().destination.disassembledName
    val departureTime = firstLeg.origin.departureTimeEstimated

    val departure = LocalDateTime.parse(departureTime.substringBefore('Z'))
        .atZone(ZoneOffset.UTC)
        .withZoneSameInstant(ZoneId.of("Australia/Sydney"))

    Center {
        StopName(name = formatStationName(fromName))
        DepartTime(departure = departure)
        StopName(name = formatStationName(toName))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .offset(y = 20.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        CompactButton(onClick = retryAction) {
            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Refresh")
        }
        CompactButton(onClick = reverseAction) {
            Icon(imageVector = CompareArrows, contentDescription = "Reverse")
        }
    }
}

fun formatStationName(name: String) = name
    .replace(" Station", "")
    .replace("Platform ", "P")

@Composable
fun StopName(name: String) {
    Text(
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
        text = name
    )
}

@Composable
fun DepartTime(departure: ZonedDateTime) {
    val is24Hour = DateFormat.is24HourFormat(LocalContext.current)
    val formatter = if (is24Hour) Formatter24Hour else Formatter12Hour
    val formattedDepartureTime = formatter.format(departure)

    Text(
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
        color = MaterialTheme.colors.primary,
        text = formattedDepartureTime,
        fontSize = 18.sp
    )
    Text(
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
        color = MaterialTheme.colors.primary,
        text = getRelativeTimeString(departure),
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


