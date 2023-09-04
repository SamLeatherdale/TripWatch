package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.icons.ChevronRight
import com.samleatherdale.tripwatch.common.icons.LineEnd
import com.samleatherdale.tripwatch.common.model.*
import com.samleatherdale.tripwatch.common.util.*
import com.samleatherdale.tripwatch.wear.ui.components.*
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
    ) {
        if (savedTrip == null) {
            item(key = "trip_list_label") {
                Text(text = "Choose a trip to watch")
            }
        }
        if (scheduledTrip?.isActive == true) {
            item(key = "trip_list_schedule") {
                SetScheduleChip(scheduledTrip = scheduledTrip)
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
    val (est, planned) = journey.getCurrentEstPlannedTimes()
    val departTimeInfo = getDepartureTimeInfo(est, planned)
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
        secondaryWidth = SplitChipDefaults.secondaryWidth,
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
            TripTimeRow(journey = journey) {
                RealtimeStatusIndicator(
                    color = departTimeInfo.color.bg,
                    isError = model.hasError(),
                    isRealtime = journey.hasRealtime,
                    isCancelled = journey.isCancelled,
                    paddingValues = PaddingValues(end = 2.dp)
                )
            }
        },
    )
}

@Composable
private fun TripIconStack(legs: List<TripPlannerLeg>) {
    if (legs.size == 1) {
        val leg = legs.first()
        val platform = getPlatformName(leg.origin.resolveName())
        CenterRow(horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End)) {
            if (platform.isNotEmpty()) {
                PlatformIcon(text = platform)
            }
            TransportIcon(transport = leg.transportation)
        }
        return
    }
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
    journey: TripPlannerJourney,
    realtimeIndicator: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            realtimeIndicator()
            val timeFormat = @Composable { time: Temporal ->
                formatUserTime(LocalContext.current, time, false)
            }
            Text(
                text = listOfNotNull(
                    timeFormat(journey.getDepartureEst()),
                    timeFormat(journey.getArrivalEst()).takeUnless { journey.isDepartureOnly }
                ).joinToString(" - ")
            )
        }
        if (journey.isDepartureOnly) {
            Text(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 2.dp),
                textAlign = TextAlign.End,
                text = buildAnnotatedString {
                    appendInlineContent("[icon]")
                    append(formatStationName(journey.getToName(), true))
                },
                inlineContent = mapOf(
                    "[icon]" to InlineTextContent(
                        placeholder =
                        Placeholder(
                            width = 17.sp,
                            height = 16.sp,
                            placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                        )
                    ) {
                        Icon(
                            modifier = Modifier
                                .size(16.dp)
                                .padding(end = 1.dp),
                            imageVector = LineEnd,
                            contentDescription = "Destination"
                        )
                    }
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        } else {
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

@Preview
@Composable
private fun TripListChipDeparturePreview() {
    // generate a preview for the cancel chip
    val journey = getParraTrip().copy(
        isCancelled = TripStatus.Cancelled
    )
    Row(modifier = Modifier.width(200.dp)) {
        TripListChip(
            model = MockTripViewModel(
                tripListState = TripUiState.Success(getTripPlannerResponseExample()),
            ),
            journey = journey.copy(
                isDepartureOnly = true,
                legs = journey.legs.take(1).map {
                    it.copy(
                        isDepartureOnly = true,
                        destination = journey.legs.first().destination.copy(
                            name = "Westpoint Blacktown via Parramatta",
                            disassembledName = "Westpoint Blacktown via Parramatta"
                        )
                    )
                }
            ),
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