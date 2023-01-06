package com.samleatherdale.trainwatch.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.navigation.NavHostController
import androidx.wear.compose.material.*
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.samleatherdale.trainwatch.materialicons.TripTime
import com.samleatherdale.trainwatch.model.MockSavedTripPlannerJourney
import com.samleatherdale.trainwatch.model.TripPlannerJourney
import com.samleatherdale.trainwatch.model.TripPlannerLeg
import com.samleatherdale.trainwatch.model.getTripPlannerResponseExample
import com.samleatherdale.trainwatch.presentation.components.*
import com.samleatherdale.trainwatch.presentation.theme.ColorVeryLate
import com.samleatherdale.trainwatch.presentation.theme.Green500
import com.samleatherdale.trainwatch.presentation.theme.AppTheme
import com.samleatherdale.trainwatch.presentation.theme.getLineColor
import com.samleatherdale.trainwatch.presentation.viewmodel.MockTripViewModel
import com.samleatherdale.trainwatch.presentation.viewmodel.TripUiState
import com.samleatherdale.trainwatch.presentation.viewmodel.TripViewModelInterface

@Composable
fun TripListScreen(
    model: TripViewModelInterface,
    navHostController: NavHostController,
    onSelectTrip: (trip: TripPlannerJourney?) -> Unit,
    state: ScalingLazyListState
) {
    AppTheme {
        when (val uiState = model.tripListState) {
            is TripUiState.Initial -> LoadingScreen()
            is TripUiState.Success -> if (uiState.journeys.isNotEmpty()) {
                TripList(
                    model = model,
                    state = state,
                    journeys = uiState.journeys,
                    onSelectTrip = onSelectTrip,
                    onViewTrip = {
                        navHostController.navigate(route = "${MainActivityRoute.TripDetails.route}/${it.getId()}")
                    },
                )
            } else {
                LoadingScreen()
            }
        }
    }
}

@Composable
fun TripList(
    model: TripViewModelInterface,
    journeys: List<TripPlannerJourney>,
    onSelectTrip: (trip: TripPlannerJourney?) -> Unit,
    onViewTrip: (trip: TripPlannerJourney) -> Unit,
    state: ScalingLazyListState
) {
    val savedTrip = model.savedTrip
    LaunchedEffect(savedTrip?.realtimeId) {
        if (savedTrip != null) {
            val index = journeys.indexOfFirst { it.getId() == savedTrip.realtimeId }
            if (index >= 0) {
                state.animateScrollToItem(index)
            }
        }
    }
    ScalingLazyColumnWithRotary(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colors.background),
        verticalArrangement = Arrangement.spacedBy(4.dp, alignment = Alignment.CenterVertically),
        state = state,
    ) {
        if (model.savedTrip != null) {
            item(key = "trip_list_clear") {
                CompactChip(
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
            val departTimeInfo =
                getRelativeTimeInfo(journey.getDepartureEst(), journey.getDeparturePlanned())
            val savedTrip = model.savedTrip
            var modifier = Modifier.fillMaxWidth()
            if (savedTrip != null && savedTrip.realtimeId == journey.getId()) {
                modifier = Modifier
                    .border(
                        color = Color.White,
                        width = 4.dp,
                        shape = RoundedCornerShape(22.dp)
                    )
                    .fillMaxWidth()
            }

            SplitChip(
                modifier = modifier,
                contentPadding = PaddingValues(start = 12.dp, end = 6.dp),
                onClick = {
                    onSelectTrip(journey)
                },
                onClickSecondary = {
                    onViewTrip(journey)
                },
                colors = ToggleChipDefaults.splitToggleChipColors(
                    backgroundColor = getLineColor(journey.legs.first().transportation)
                ),
                secondaryControl = {
                    Icon(imageVector = Icons.Default.MoreVert, contentDescription = "Details")
                },
                label = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (model.isError == null) {
                                Box(
                                    modifier = Modifier
                                        .padding(end = 4.dp)
                                        .size(8.dp)
                                        .background(departTimeInfo.color.bg)
                                        .border(
                                            color = Color.White,
                                            shape = RectangleShape,
                                            width = 1.dp
                                        )
                                )
                            }
                            Text(
                                text = getRelativeTimeString(
                                    journey.getDepartureEst(),
                                    affix = false
                                )
                            )
                        }

                        Box(
                            modifier = Modifier
                                .zIndex(1f)
                                .fillMaxWidth()
                                .offset(x = 4.dp),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            TripIconStack(legs = journey.legs)
                        }
                    }
                },
                secondaryLabel = {
                    TripIconRow(journey = journey)
                },
            )
        }
    }
}

@Composable
private fun TripIconStack(legs: List<TripPlannerLeg>) {
    val icons = legs.subList(0, 3.coerceAtMost(legs.size))
    val shouldShowMore = icons.size < legs.size
    icons.forEachIndexed { index, leg ->
        val offsetMultiplier = icons.size - index - 1
        val offsetExtra = if (shouldShowMore && index < icons.lastIndex) -2 else 0
        Row(
            modifier = Modifier.absoluteOffset(x = (offsetMultiplier * -12 + offsetExtra).dp)
        ) {
            if (index == icons.lastIndex && shouldShowMore) {
                TransportIcon(
                    color = MaterialTheme.colors.surface,
                    // Plus one because this icon consumes one spot
                    text = "+${legs.size - icons.size + 1}"
                )
            } else {
                TransportIcon(transport = leg.transportation, useMode = true)
            }
        }
    }
}

@Composable
private fun TripIconRow(
    journey: TripPlannerJourney
) {
    val iconModifier = Modifier.size(14.dp)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val formatter = dateTimeFormatter12HoursOnly
            Text(
                text = "${
                    formatter
                        .format(journey.getDepartureEst())
                } - ${
                    formatter
                        .format(journey.getArrivalEst())
                }"
            )
        }
        if (LocalConfiguration.current.screenWidthDp >= 200) {
            Row {
                Icon(
                    imageVector = TripTime,
                    contentDescription = "Trip time",
                    modifier = iconModifier
                )
                Text(
                    getRelativeHours(
                        journey.getDepartureEst(),
                        journey.getArrivalEst()
                    )
                )
            }
        }
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun TripListPreview() {
    TripListScreen(
        model = MockTripViewModel(
            TripUiState.Success(getTripPlannerResponseExample())
        ),
        navHostController = rememberSwipeDismissableNavController(),
        onSelectTrip = { },
        state = rememberScalingLazyListState()
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun TripListNoLivePreview() {
    TripListScreen(
        model = MockTripViewModel(
            TripUiState.Success(getTripPlannerResponseExample()),
            isError = Exception("Test"),
            savedTrip = MockSavedTripPlannerJourney("122V.959.133.12.A.8.74118085")
        ),
        navHostController = rememberSwipeDismissableNavController(),
        onSelectTrip = { },
        state = rememberScalingLazyListState()
    )
}