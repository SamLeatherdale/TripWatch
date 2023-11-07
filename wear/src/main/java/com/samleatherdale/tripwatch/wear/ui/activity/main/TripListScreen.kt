package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.dialog.Dialog
import com.samleatherdale.tripwatch.common.model.*
import com.samleatherdale.tripwatch.common.util.formatUserTime
import com.samleatherdale.tripwatch.wear.ui.components.*
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.AppThemeBg
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun TripListScreen(
    model: TripViewModelInterface,
    onSelectTrip: (trip: TripPlannerJourney?) -> Unit,
    onViewTrip: (trip: TripPlannerJourney) -> Unit,
    state: ScalingLazyListState,
) {
    TrackedScreen(name = "TripListScreen")
    @Composable
    fun ErrorDisplay() {
        ErrorScreen(
            retryAction = { model.getTrips() }
        )
    }
    AppTheme {
        when (val uiState = model.tripListState) {
            is TripUiState.Initial -> if (model.isLoading) LoadingScreen() else ErrorDisplay()
            is TripUiState.Success -> if (uiState.journeys.isNotEmpty()) {
                TripList(
                    model = model,
                    state = state,
                    journeys = uiState.journeys,
                    onSelectTrip = onSelectTrip,
                    onViewTrip = onViewTrip
                )
            } else if (model.isLoading) {
                LoadingScreen()
            } else if (model.hasError()) {
                if (model.hasError()) {
                    ErrorDisplay()
                }
            } else {
                CenterColumn {
                    Text(text = "No trips found")
                }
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
    val context = LocalContext.current
    val savedTrip = model.savedTrip
    val scheduledTrip = model.getAnyActiveSchedule()
    val hasExplicitSchedule = model.scheduledTrip?.isScheduleActive() == true
    val isArrival = hasExplicitSchedule && scheduledTrip?.isDeparture == false

    LaunchedEffect(savedTrip?.journey?.getId()) {
        if (savedTrip != null) {
            val index = journeys.indexOfFirst { it.getId() == savedTrip.journey.getId() }
            if (index >= 0) {
                state.animateScrollToItem(index)
            }
        }
    }

    var showScheduleDialog by remember { mutableStateOf(false) }
    Dialog(
        showDialog = showScheduleDialog,
        onDismissRequest = { showScheduleDialog = false }
    ) {
        ConfirmationDialog(
            title = {},
            message = {
                Text(
                    "Watching a trip causes the trip list to display trips starting from that trip's departure time. " +
                            "Unwatch the trip to see trips departing now."
                )
            },
            showDismiss = false,
            onClose = { showScheduleDialog = false }
        )
    }

    ScalingLazyColumnWithRotary(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colors.background),
        verticalArrangement = Arrangement.spacedBy(4.dp, alignment = Alignment.CenterVertically),
        state = state,
    ) {
        if (savedTrip != null) {
            item(key = "trip_list_clear") {
                SelectClearTripChip(
                    isSelected = true,
                    onClick = {
                        onSelectTrip(null)
                    }
                )
            }
        }
        if (scheduledTrip != null) {
            item(key = "trip_list_schedule") {
                SetScheduleChip(
                    scheduledTrip = scheduledTrip,
                    isSavedTrip = !hasExplicitSchedule
                ) {
                    if (hasExplicitSchedule) {
                        openScheduleScreen(context)
                    } else {
                        showScheduleDialog = true
                    }
                }
            }
        }
        item {
            val loadIsPrev = !isArrival
            GetMoreChip(
                isTop = true,
                isPrev = loadIsPrev,
                onClick = { model.getMoreTrips(loadIsPrev) },
                isLoading = model.isLoading && model.loadingType == if (loadIsPrev) LoadingType.GET_PREVIOUS else LoadingType.GET_NEXT
            )
        }
        items(journeys.size) { idx ->
            val journey = journeys[idx]
            TripListChip(
                model = model,
                journey = journey,
                onViewTrip = onViewTrip
            )
        }
        item {
            GetMoreChip(
                isTop = false,
                isPrev = isArrival,
                onClick = { model.getMoreTrips(isArrival) },
                isLoading = model.isLoading && model.loadingType == if (isArrival) LoadingType.GET_PREVIOUS else LoadingType.GET_NEXT
            )
        }
    }
}

@Composable
fun getScheduledText(scheduledTripSettings: ScheduledTripSettings): String {
    val date =
        scheduledTripSettings.date?.let {
            DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT)
                .format(it)
        }
    val time =
        scheduledTripSettings.time?.let {
            formatUserTime(LocalContext.current, it, true)
        }
    return listOf(date, time).filter { !it.isNullOrEmpty() }.joinToString(" ")
}

@WearPreview
@Composable
private fun TripListPreview() {
    val trips = getTripPlannerResponseExample().map {
        it.copy(
            hasRealtime = true,
            legs = (it.legs + it.legs).mapIndexed { idx, leg ->
                leg.copy(
                    transportation = leg.transportation.copy(
                        mode = TransportMode.values()[idx]
                    )
                )
            }
        )
    }
    TripListScreen(
        model = MockTripViewModel(
            tripListState = TripUiState.Success(trips),
            scheduledTrip = ScheduledTripSettings(
                date = LocalDate.now(),
                time = LocalTime.now()
            )
        ),
        onSelectTrip = { },
        onViewTrip = { },
        state = rememberScalingLazyListState()
    )
}

@WearPreview
@Composable
private fun TripListNoLivePreview() {
    TripListScreen(
        model = MockTripViewModel(
            tripListState = TripUiState.Success(getTripPlannerResponseExample()),
            error = Exception("Test"),
            savedTrip = MockSavedTripPlannerJourney(),
            scheduledTrip = ScheduledTripSettings(
                date = LocalDate.now(),
                time = LocalTime.now()
            )
        ),
        onSelectTrip = { },
        onViewTrip = { },
        state = rememberScalingLazyListState()
    )
}

@WearPreview
@Composable
private fun LoadingPreview() {
    AppThemeBg {
        TripListScreen(
            model = MockTripViewModel(
                tripListState = TripUiState.Initial,
            ),
            onSelectTrip = { },
            onViewTrip = { },
            state = rememberScalingLazyListState()
        )
    }
}

@WearPreview
@Composable
private fun ErrorPreview() {
    AppThemeBg {
        TripListScreen(
            model = MockTripViewModel(
                tripListState = TripUiState.Initial,
                isLoading = false,
                error = Exception("Test")
            ),
            onSelectTrip = { },
            onViewTrip = { },
            state = rememberScalingLazyListState()
        )
    }
}