package com.samleatherdale.tripwatch.wear.ui.activity.main

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.wear.compose.material.*
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.samleatherdale.tripwatch.common.icons.*
import com.samleatherdale.tripwatch.common.model.MockSavedTripPlannerJourney
import com.samleatherdale.tripwatch.common.model.SavedTrip
import com.samleatherdale.tripwatch.common.model.getTripPlannerResponseExample
import com.samleatherdale.tripwatch.common.model.getTripPlannerResponseLateExample
import com.samleatherdale.tripwatch.common.model.mocks.stopParramatta
import com.samleatherdale.tripwatch.common.theme.Green500
import com.samleatherdale.tripwatch.common.util.formatStationName
import com.samleatherdale.tripwatch.common.util.getRelativeTimeString
import com.samleatherdale.tripwatch.common.util.getRunningRelativeText
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.ui.activity.settings.SettingsActivity
import com.samleatherdale.tripwatch.wear.ui.components.BottomTimeText
import com.samleatherdale.tripwatch.wear.ui.components.CenterRow
import com.samleatherdale.tripwatch.wear.ui.components.RefreshButton
import com.samleatherdale.tripwatch.wear.ui.components.burnInTranslation
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.getChangeoverColor
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen

@Composable
fun MainTripViewScreen(
    model: TripViewModelInterface,
    navHostController: NavHostController
) {
    TrackedScreen(name = "MainTripViewScreen".takeUnless {
        model.isAmbient()
    } ?: "MainTripViewScreenAmbient")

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
                    StopName(name = formatStationName(model.currentTrip.origin.name))
                    Text(
                        text = stringResource(R.string.loading),
                        color = if (model.isAmbient()) Color.Unspecified else MaterialTheme.colors.secondary
                    )
                    StopName(name = model.currentTrip.destination?.shortName() ?: "All departures")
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
                                navHostController.navigate(
                                    route = MainActivityRoute.TripDetails.buildRoute(
                                        journey.getId()
                                    )
                                )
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
                        enabled = journey?.isDepartureOnly == false,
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
    AppTheme {
        MainTripViewScreen(
            model = MockTripViewModel(),
            navHostController = rememberSwipeDismissableNavController()
        )
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun AmbientPreview() {
    AppTheme {
        MainTripViewScreen(
            model = MockTripViewModel(
                mockIsAmbient = true
            ),
            navHostController = rememberSwipeDismissableNavController()
        )
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun EmptyPreview() {
    AppTheme {
        MainTripViewScreen(
            model = MockTripViewModel(
                tripListState = TripUiState.Success(listOf())
            ),
            navHostController = rememberSwipeDismissableNavController()
        )
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun EmptyWithSelectedPreview() {
    AppTheme {
        MainTripViewScreen(
            model = MockTripViewModel(
                tripListState = TripUiState.Success(listOf()),
                savedTrip = MockSavedTripPlannerJourney()
            ),
            navHostController = rememberSwipeDismissableNavController()
        )
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun NoSelectedTrip() {
    AppTheme {
        MainTripViewScreen(
            model = MockTripViewModel(
                tripListState = TripUiState.Success(getTripPlannerResponseLateExample()),
                savedTrip = null,
                isNavigation = true,
            ),
            navHostController = rememberSwipeDismissableNavController()
        )
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun LoadingPreview() {
    AppTheme {
        MainTripViewScreen(
            model = MockTripViewModel(
                tripListState = TripUiState.Initial,
                isLoading = true
            ),
            navHostController = rememberSwipeDismissableNavController()
        )
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun LoadingErrorPreview() {
    AppTheme {
        MainTripViewScreen(
            model = MockTripViewModel(
                tripListState = TripUiState.Initial,
                isLoading = false,
                error = Exception("Test")
            ),
            navHostController = rememberSwipeDismissableNavController()
        )
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun ErrorPreview() {
    AppTheme {
        MainTripViewScreen(
            model = MockTripViewModel(
                tripListState = TripUiState.Success(getTripPlannerResponseExample()),
                currentTrip = SavedTrip(
                    stops = listOf(stopParramatta)
                ),
                error = Exception("Test")
            ),
            navHostController = rememberSwipeDismissableNavController()
        )
    }
}