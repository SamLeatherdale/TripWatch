package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.samleatherdale.tripwatch.wear.R
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.samleatherdale.tripwatch.common.model.*
import com.samleatherdale.tripwatch.common.model.mocks.DocsFixtures
import com.samleatherdale.tripwatch.wear.model.TripUiState
import com.samleatherdale.tripwatch.wear.ui.components.*
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.AppThemeBg
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen
import java.time.LocalDate
import java.time.LocalTime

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
                ErrorDisplay()
            } else {
                CenterColumn {
                    Text(text = stringResource(R.string.trip_list_empty))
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
    val savedTrip = model.savedTrip
    val scheduledTrip = model.scheduledTrip

    val hasSavedTrip = savedTrip != null
    val isScheduled = scheduledTrip?.isScheduleActive() == true
    val isArrival = getEffectiveSchedule(savedTrip, scheduledTrip).isArrivalSchedule()

    val keyTripTitle = "trip_list_title"
    val keyGetMore = "trip_list_get_more"
    val keySavedTrip = "trip_list_saved_trip"
    val keyScheduledTrip = "trip_list_scheduled_trip"

    val staticListItemCount = listOfNotNull(
        keyTripTitle,
        if (hasSavedTrip) keySavedTrip else null,
        if (isScheduled) keyScheduledTrip else null,
        keyGetMore,
    ).size

    LaunchedEffect(savedTrip?.journey?.getId()) {
        var scrollTo = staticListItemCount
        if (savedTrip != null) {
            val index = journeys.indexOfFirst { it.getId() == savedTrip.journey.getId() }
            if (index >= 0) {
                scrollTo += index
            }
        }
        state.scrollToItem(scrollTo)
    }

    ScalingLazyColumnWithRotary(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colors.background),
        verticalArrangement = Arrangement.spacedBy(4.dp, alignment = Alignment.CenterVertically),
        state = state,
    ) {
        item(key = keyTripTitle) {
            Text(
                text = pluralStringResource(
                    R.plurals.trip_list_found,
                    journeys.size,
                    journeys.size
                ),
                textAlign = TextAlign.Center,
            )
        }
        if (hasSavedTrip) {
            item(key = keySavedTrip) {
                SelectClearTripChip(
                    scheduledTripSettings = savedTrip.scheduleSettings,
                    isSelected = true,
                    onClick = {
                        onSelectTrip(null)
                    }
                )
            }
        }
        if (isScheduled) {
            item(key = keyScheduledTrip) {
                SetScheduleChip(scheduledTrip = scheduledTrip)
            }
        }
        item(key = keyGetMore) {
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

@WearPreview
@Composable
private fun TripListPreview() {
    val trips = getTripPlannerResponseExample().map {
        it.copy(
            hasRealtime = true,
            legs = (it.legs + it.legs).mapIndexed { idx, leg ->
                leg.copy(
                    transportation = leg.transportation.copy(
                        mode = TransportMode.entries[idx]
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
            scheduledTrip = ScheduledTripSettings(
                date = LocalDate.now(),
                time = LocalTime.now()
            ),
            savedTrip = MockSavedTripPlannerJourney()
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

@WearPreview
@Composable
private fun DepartureMonitorPreview() {
    val previewNow = java.time.ZonedDateTime.now()
    val trips = DocsFixtures.departureMonitorList.map {
        DocsFixtures.rebaseTo(it, previewNow)
    }
    TripListScreen(
        model = MockTripViewModel(
            tripListState = TripUiState.Success(
                trips,
                fetchTime = previewNow,
            ),
            isLoading = false,
            currentTrip = DocsFixtures.singleStopDepartureTrip,
        ),
        onSelectTrip = { },
        onViewTrip = { },
        state = rememberScalingLazyListState(initialCenterItemIndex = 1)
    )
}
