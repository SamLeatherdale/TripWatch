package com.samleatherdale.trainwatch.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.wear.compose.material.*
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.samleatherdale.trainwatch.materialicons.ArriveLocation
import com.samleatherdale.trainwatch.materialicons.PlatformSign
import com.samleatherdale.trainwatch.materialicons.TransferWithinAStation
import com.samleatherdale.trainwatch.materialicons.TripTime
import com.samleatherdale.trainwatch.model.TripPlannerJourney
import com.samleatherdale.trainwatch.model.getTripPlannerResponseExample
import com.samleatherdale.trainwatch.presentation.components.ScalingLazyColumnWithRotary
import com.samleatherdale.trainwatch.presentation.theme.ColorVeryLate
import com.samleatherdale.trainwatch.presentation.theme.Green500
import com.samleatherdale.trainwatch.presentation.theme.TrainWatchTheme
import com.samleatherdale.trainwatch.presentation.theme.getLineColor
import com.samleatherdale.trainwatch.presentation.viewmodel.MockTripViewModel
import com.samleatherdale.trainwatch.presentation.viewmodel.TripUiState
import com.samleatherdale.trainwatch.presentation.viewmodel.TripViewModelInterface
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun TripListScreen(tripViewModel: TripViewModelInterface, navHostController: NavHostController) {
    TrainWatchTheme {
        when (val uiState = tripViewModel.tripUiState) {
            is TripUiState.Initial -> LoadingScreen()
            is TripUiState.Success -> if (uiState.journeys.isNotEmpty()) {
                TripList(tripViewModel = tripViewModel, uiState.journeys) { tripId ->
                    tripViewModel.selectTrip(tripId)
                    navHostController.popBackStack(
                        route = MainActivityRoute.Main.route,
                        inclusive = false
                    )
                }
            } else {
                EmptyScreen()
            }
        }
    }
}

@Composable
fun TripList(
    tripViewModel: TripViewModelInterface,
    journeys: List<TripPlannerJourney>,
    onSelectTrip: (id: String?) -> Unit
) {
    ScalingLazyColumnWithRotary(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colors.background),
        verticalArrangement = Arrangement.spacedBy(4.dp, alignment = Alignment.CenterVertically)
    ) {
        if (tripViewModel.selectedTrip != null) {
            item(key = "trip_list_clear") {
                Chip(
                    onClick = { onSelectTrip(null) },
                    colors = ChipDefaults.chipColors(backgroundColor = ColorVeryLate.bg),
                    label = { Text(text = "Clear selected trip") },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Clear"
                        )
                    }
                )
            }
        } else {
            item(key = "trip_list_label") {
                Text(text = "Choose a trip to watch")
            }
        }
        items(journeys.size) { idx ->
            val journey = journeys[idx]
            val tripId = journey.getId()
            val departTimeInfo =
                getDepartTimeInfo(journey.getDepartureEst(), journey.getDeparturePlanned())
            val platform = getPlatformName(journey.getFromName()) ?: ""
            val border =
                if (tripViewModel.selectedTrip != null && tripViewModel.selectedTrip == tripId) {
                    ChipDefaults.outlinedChipBorder(
                        borderColor = Green500,
                        borderWidth = 2.dp
                    )
                } else {
                    ChipDefaults.chipBorder()
                }

            Chip(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    if (tripId != null) {
                        onSelectTrip(tripId)
                    }
                },
                colors = ChipDefaults.chipColors(
                    backgroundColor = getLineColor(journey.legs.first().transportation)
                ),
                border = border,
                enabled = tripId != null,
                label = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = "${
                                getRelativeTimeString(
                                    journey.getDepartureEst(),
                                    affix = false
                                )
                            } | ${departTimeInfo.absTime}"
                        )
                    }
                },
                secondaryLabel = {
                    val iconModifier = Modifier
                        .size(14.dp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (tripViewModel.isError == null) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(departTimeInfo.color.bg)
                                        .border(
                                            color = Color.White,
                                            shape = RectangleShape,
                                            width = 1.dp
                                        )
                                )
                            }

                            if (platform.isNotEmpty()) {
                                Icon(
                                    imageVector = PlatformSign,
                                    contentDescription = "Platform",
                                    modifier = iconModifier
                                )
                                Text(text = "P$platform")
                            }
                        }
                        Row {
                            if (journey.legs.size > 1) {
                                Icon(
                                    imageVector = TransferWithinAStation,
                                    contentDescription = "Transfer",
                                    modifier = iconModifier
                                )
                                Text(text = "${journey.legs.size - 1}")
                            } else {
                                Icon(
                                    imageVector = TripTime,
                                    contentDescription = "Trip time",
                                    modifier = iconModifier
                                )
                                Text(
                                    text = getRelativeHours(
                                        journey.getDepartureEst(),
                                        journey.getArrivalEst()
                                    )
                                )
                            }
                        }
                        Row {
                            Icon(
                                imageVector = ArriveLocation,
                                contentDescription = "Arrive",
                                modifier = iconModifier
                            )
                            Text(
                                text = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
                                    .format(journey.getArrivalEst())
                            )
                        }
                    }
                },
                contentPadding = ChipDefaults.CompactChipContentPadding
            )
        }
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun TripListPreview() {
    TripListScreen(
        tripViewModel = MockTripViewModel(
            TripUiState.Success(getTripPlannerResponseExample())
        ),
        navHostController = rememberSwipeDismissableNavController()
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun TripListNoLivePreview() {
    TripListScreen(
        tripViewModel = MockTripViewModel(
            TripUiState.Success(getTripPlannerResponseExample()),
            isError = Exception("Test"),
            selectedTrip = "122V.959.133.12.A.8.74118085"
        ),
        navHostController = rememberSwipeDismissableNavController()
    )
}