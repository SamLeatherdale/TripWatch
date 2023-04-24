package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.LocalTextStyle
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.ToggleChipDefaults
import com.samleatherdale.tripwatch.common.icons.ChevronRight
import com.samleatherdale.tripwatch.common.icons.Schedule
import com.samleatherdale.tripwatch.common.model.MockSavedTripPlannerJourney
import com.samleatherdale.tripwatch.common.model.ScheduledTripSettings
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.common.model.TripPlannerLeg
import com.samleatherdale.tripwatch.common.model.TripStatus
import com.samleatherdale.tripwatch.common.model.findTrackedTrip
import com.samleatherdale.tripwatch.common.model.getParraTrip
import com.samleatherdale.tripwatch.common.model.getTripPlannerResponseExample
import com.samleatherdale.tripwatch.common.util.formatUserTime
import com.samleatherdale.tripwatch.common.util.getHoursMinutesDiff
import com.samleatherdale.tripwatch.common.util.getRelativeTimeString
import com.samleatherdale.tripwatch.wear.ui.components.CenterColumn
import com.samleatherdale.tripwatch.wear.ui.components.ClearTripChip
import com.samleatherdale.tripwatch.wear.ui.components.DefaultSecondaryWidth
import com.samleatherdale.tripwatch.wear.ui.components.ErrorScreen
import com.samleatherdale.tripwatch.wear.ui.components.GetMoreChip
import com.samleatherdale.tripwatch.wear.ui.components.LoadingScreen
import com.samleatherdale.tripwatch.wear.ui.components.RealtimeStatusIndicator
import com.samleatherdale.tripwatch.wear.ui.components.ScalingLazyColumnWithRotary
import com.samleatherdale.tripwatch.wear.ui.components.SplitChip
import com.samleatherdale.tripwatch.wear.ui.components.TransportIcon
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.AppThemeBg
import com.samleatherdale.tripwatch.wear.ui.theme.getLineColor
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen
import com.samleatherdale.tripwatch.wear.ui.util.getDepartureTimeInfo
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.Temporal

@Composable
fun TripListScreen(
    model: TripViewModelInterface,
    onSelectTrip: (trip: TripPlannerJourney?) -> Unit,
    onViewTrip: (trip: TripPlannerJourney) -> Unit,
    state: ScalingLazyListState,
    isPreview: Boolean = false,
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
                    isPreview = isPreview,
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
    isPreview: Boolean,
    onSelectTrip: (trip: TripPlannerJourney?) -> Unit,
    onViewTrip: (trip: TripPlannerJourney) -> Unit,
    state: ScalingLazyListState
) {
    val savedTrip = model.savedTrip
    val scheduledTrip = model.scheduledTrip
    LaunchedEffect(savedTrip?.journey?.getId()) {
        if (savedTrip != null) {
            val index = journeys.indexOfFirst { it.getId() == savedTrip.journey.getId() }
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
        isPreview = isPreview
    ) {
        if (savedTrip == null) {
            item(key = "trip_list_label") {
                Text(text = "Choose a trip to watch")
            }
        }
        if (scheduledTrip?.isActive == true) {
            item(key = "trip_list_schedule") {
                Row(
                    modifier = Modifier
                        .border(
                            width = 2.dp,
                            color = Color.White,
                            shape = RoundedCornerShape(size = 8.dp)
                        )
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Schedule,
                        contentDescription = "Schedule",
                        modifier = Modifier.size(16.dp)
                    )
                    Text(text = getScheduledText(scheduledTrip))
                }
            }
        }
        if (savedTrip != null) {
            item(key = "trip_list_clear") {
                ClearTripChip {
                    onSelectTrip(null)
                }
            }
        }
        item {
            GetMoreChip(isPrev = true, onClick = { model.getMoreTrips(true) })
        }
        if (savedTrip != null) {
            val tripTrackState = model.tripTrackState
            if (tripTrackState != null
                // Don't show again if already in below list
                && journeys.findTrackedTrip(savedTrip) == null
            ) {
                item {
                    TripListChip(
                        model = model,
                        journey = tripTrackState,
                        onSelectTrip = onSelectTrip,
                        onViewTrip = onViewTrip
                    )
                }
            }
        }
        items(journeys.size) { idx ->
            val journey = journeys[idx]
            TripListChip(
                model = model,
                journey = journey,
                onSelectTrip = onSelectTrip,
                onViewTrip = onViewTrip
            )
        }
        item {
            GetMoreChip(isPrev = false, onClick = { model.getMoreTrips(false) })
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

@Composable
fun TripListChip(
    model: TripViewModelInterface,
    journey: TripPlannerJourney,
    onViewTrip: (trip: TripPlannerJourney) -> Unit,
    onSelectTrip: (journey: TripPlannerJourney) -> Unit
) {
    val departTimeInfo =
        getDepartureTimeInfo(journey.getDepartureEst(), journey.getDeparturePlanned())
    val savedTrip = model.savedTrip
    var modifier = Modifier.fillMaxWidth()
    if (savedTrip != null && savedTrip.journey.getId() == journey.getId()) {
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
        secondaryWidth = DefaultSecondaryWidth,
        secondaryControl = {
            Icon(imageVector = ChevronRight, contentDescription = "Details")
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
                    RealtimeStatusIndicator(
                        color = departTimeInfo.color.bg,
                        isError = model.hasError(),
                        isRealtime = journey.hasRealtime,
                        isCancelled = journey.isCancelled,
                    )
                    CompositionLocalProvider(LocalTextStyle provides MaterialTheme.typography.button) {
                        Text(
                            text = if (journey.isCancelled != TripStatus.None) journey.isCancelled.name else {
                                getRelativeTimeString(
                                    compare = journey.getDepartureEst()
                                )
                            },
                        )
                    }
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
            TripTimeRow(journey = journey)
        },
    )
}

@Composable
private fun TripIconStack(legs: List<TripPlannerLeg>) {
    val icons = legs.subList(0, 3.coerceAtMost(legs.size))
    val shouldShowMore = icons.size < legs.size
    icons.forEachIndexed { index, leg ->
        val offsetMultiplier = icons.size - index - 1
        val offsetSize = -12
        val offsetExtra = if (shouldShowMore && index < icons.lastIndex) -2 else 0
        Row(
            modifier = Modifier.absoluteOffset(x = (offsetMultiplier * offsetSize + offsetExtra).dp)
        ) {
            if (index == icons.lastIndex && shouldShowMore) {
                TransportIcon(
                    color = MaterialTheme.colors.surface,
                    // Plus one because this icon consumes one spot
                    text = "+${legs.size - icons.size + 1}"
                )
            } else {
                TransportIcon(transport = leg.transportation, letterOnly = true)
            }
        }
    }
}

@Composable
private fun TripTimeRow(
    journey: TripPlannerJourney
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val timeFormat = @Composable { time: Temporal ->
            formatUserTime(LocalContext.current, time, false)
        }
        Text(
            text = "${
                timeFormat(journey.getDepartureEst())
            } - ${
                timeFormat(journey.getArrivalEst())
            }"
        )
        Row {
            Text(
                getHoursMinutesDiff(
                    journey.getDepartureEst(),
                    journey.getArrivalEst()
                )
            )
        }
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun TripListPreview() {
    val trips = getTripPlannerResponseExample().map {
        it.copy(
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
        isPreview = true,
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

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun TripListNoLivePreview() {
    TripListScreen(
        isPreview = true,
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

@Preview
@Composable
private fun TripListChipCancelPreview() {
    // generate a preview for the cancel chip
    val journey = getParraTrip().copy(
        isCancelled = TripStatus.Cancelled
    )
    Row(modifier = Modifier.width(200.dp)) {
        TripListChip(
            model = MockTripViewModel(
                tripListState = TripUiState.Success(getTripPlannerResponseExample()),
            ),
            journey = journey,
            onSelectTrip = { },
            onViewTrip = { },
        )
    }

}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun LoadingPreview() {
    AppThemeBg {
        TripListScreen(
            isPreview = true,
            model = MockTripViewModel(
                tripListState = TripUiState.Initial,
            ),
            onSelectTrip = { },
            onViewTrip = { },
            state = rememberScalingLazyListState()
        )
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun ErrorPreview() {
    AppThemeBg {
        TripListScreen(
            isPreview = true,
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