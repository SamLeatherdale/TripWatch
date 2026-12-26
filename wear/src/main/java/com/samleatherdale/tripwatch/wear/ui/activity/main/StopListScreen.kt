package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.ui.util.contentDescriptionRes
import com.samleatherdale.tripwatch.wear.ui.util.tripStatusLabel
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import com.google.transit.realtime.GtfsRealtimeTrains.TripUpdate.StopTimeUpdate.ScheduleRelationship
import com.samleatherdale.tripwatch.common.model.*
import com.samleatherdale.tripwatch.common.myiconpack.Change
import com.samleatherdale.tripwatch.common.myiconpack.ChevronRight
import com.samleatherdale.tripwatch.common.myiconpack.LineEnd
import com.samleatherdale.tripwatch.common.myiconpack.LineStart
import com.samleatherdale.tripwatch.common.util.getNameParts
import com.samleatherdale.tripwatch.common.util.getRunningRelativeText
import com.samleatherdale.tripwatch.wear.model.TripUiState
import com.samleatherdale.tripwatch.wear.ui.components.*
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview
import com.samleatherdale.tripwatch.wear.ui.theme.getLineColor
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen
import com.samleatherdale.tripwatch.wear.ui.util.getDepartureTimeInfo

@Composable
fun StopListScreen(
    modifier: Modifier = Modifier,
    model: TripViewModelInterface,
    leg: TripPlannerLeg,
    state: ScalingLazyListState,
    onViewStop: (stop: TripPlannerStop) -> Unit,
) {
    TrackedScreen(name = "StopListScreen")
    val keyLabel = "stopLabel"
    val keyExpand = "stopExpand"

    var showDeparted by remember { mutableStateOf(false) }

    val stops = leg.getStops()
    val (upcomingStops, departedStops) = stops.partition { it.isTimeInFuture() }
    val showExpandButton = departedStops.isNotEmpty()

    @Composable
    fun renderStop(
        stopList: List<TripPlannerStop>,
        idx: Int,
    ) {
        val stop = stopList[idx]
        val isFirst = stop.id == stops.first().id
        val isLast = stop.id == stops.last().id
        val stopType =
            if (isFirst && leg.isFirst) StopType.ORIGIN
            else if (isLast && leg.isLast) StopType.DESTINATION
            else if (isFirst || isLast) StopType.CHANGE
            else StopType.NONE
        StopChip(
            model = model,
            leg = leg,
            stop = stop,
            stopType = stopType,
            onClick = { onViewStop(stop) }
        )
    }

    AppTheme {
        ScalingLazyColumnWithRotary(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colors.background),
            verticalArrangement = Arrangement.spacedBy(
                4.dp,
                alignment = Alignment.CenterVertically
            ),
            state = state,
            snap = false,
        ) {
            item(key = keyLabel) {
                Text(text = stringResource(R.string.stop_list_title))
            }
            if (showExpandButton) {
                item(key = keyExpand) {
                    ChevronChip(
                        isTop = showDeparted,
                        isLoading = false,
                        onClick = {
                            showDeparted = !showDeparted
                        },
                        label = stringResource(R.string.stop_list_departed)
                    )
                }
            }
            if (showDeparted) {
                items(departedStops.size) {
                    renderStop(departedStops, it)
                }
                item {
                    DashedDivider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    )
                }
            }
            items(upcomingStops.size) {
                renderStop(upcomingStops, it)
            }
        }
    }
}

enum class StopType {
    ORIGIN,
    DESTINATION,
    CHANGE,
    NONE
}

@Composable
private fun StopChip(
    model: TripViewModelInterface,
    leg: TripPlannerLeg,
    stop: TripPlannerStop,
    stopType: StopType,
    onClick: () -> Unit,
) {
    val bgColor =
        if (stop.isTimeInFuture()) getLineColor(transport = leg.transportation)
        else MaterialTheme.colors.surface
    val nameParts = getNameParts(stop.name, stop.disassembledName)

    val iconModifier = Modifier
        .padding(top = 4.dp, end = 2.dp)
        .size(14.dp)
    TitleCard(
        onClick = onClick,
        backgroundPainter = CardDefaults.cardBackgroundPainter(
            startBackgroundColor = bgColor,
            endBackgroundColor = bgColor
        ),
        contentColor = Color.White,
        title = {
            Row {
                val icon = when (stopType) {
                    StopType.ORIGIN -> LineStart
                    StopType.CHANGE -> Change
                    StopType.DESTINATION -> LineEnd
                    StopType.NONE -> null
                }
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = stopType.contentDescriptionRes()?.let { stringResource(it) },
                        modifier = iconModifier
                    )
                }

                Text(modifier = Modifier.weight(1f, fill = true), text = nameParts.station)

                Icon(
                    imageVector = ChevronRight,
                    contentDescription = stringResource(R.string.cd_show_details),
                    modifier = Modifier.size(18.dp)
                )
            }
        },
        content = {
            Column {
                if (nameParts.hasDetail()) {
                    Text(nameParts.getDetailAndPlatform())
                }

                val timeEst = stop.getTimeEst()
                val timePlanned = stop.getTimePlanned()
                if (timePlanned != null) {
                    val departTimeInfo = getDepartureTimeInfo(
                        departureEst = timeEst ?: timePlanned,
                        departurePlanned = timePlanned
                    )

                    HorizontalDivider()
                    if (stop.isSkipped == TripStatus.None) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.stop_time_pair,
                                    departTimeInfo.relTime,
                                    departTimeInfo.absTime
                                ),
                                fontSize = MaterialTheme.typography.caption1.fontSize
                            )
                        }
                    }

                    val hasRealtime = stop.hasRealtime ?: if (timeEst != null) true else null
                    if (hasRealtime != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RealtimeStatusIndicator(
                                color = departTimeInfo.color.bg,
                                isError = model.hasError(),
                                isRealtime = hasRealtime,
                                isCancelled = stop.isSkipped
                            )
                            Text(
                                text = when {
                                    model.hasError() -> stringResource(R.string.status_failed_fetch)
                                    stop.isSkipped === TripStatus.Skipped ->
                                        LocalContext.current.tripStatusLabel(TripStatus.Skipped)
                                    timeEst != null && hasRealtime != false -> getRunningRelativeText(
                                        LocalContext.current,
                                        timeEst,
                                        timePlanned
                                    )

                                    else -> stringResource(R.string.status_realtime_unavailable)
                                },
                                fontSize = MaterialTheme.typography.caption2.fontSize
                            )
                        }
                    }
                }
            }
        }
    )
}

@WearPreview
@Composable
private fun StopListPreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample())
    )
    val leg = getT1Leg()
    StopListScreen(
        model = model,
        leg = leg,
        state = rememberScalingLazyListState(),
        onViewStop = {}
    )
}

@WearPreview
@Composable
private fun StopChipRealtimePreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample())
    )
    val leg = getT1Leg()
    CenterColumn {
        StopChip(
            model = model,
            leg = leg,
            stop = leg.stopSequence.first(),
            stopType = StopType.ORIGIN,
            onClick = {}
        )
    }
}

@WearPreview
@Composable
private fun StopChipNoRealtimePreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample())
    )
    val leg = getT1Leg()
    val name = "This is a really long stop name that goes over 3 lines"
    CenterColumn {
        StopChip(
            model = model,
            leg = leg,
            stop = leg.stopSequence.first().copy(
                name = name,
                disassembledName = name
            ).applyScheduleRelationship(
                ScheduleRelationship.NO_DATA
            ),
            stopType = StopType.CHANGE,
            onClick = {}
        )
    }
}

@WearPreview
@Composable
private fun StopChipLoadingRealtimePreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample())
    )
    val leg = getT1Leg()
    CenterColumn {
        StopChip(
            model = model,
            leg = leg,
            stop = leg.stopSequence.first().copy(
                hasRealtime = null,
                arrivalTimeEstimated = null,
                departureTimeEstimated = null
            ),
            stopType = StopType.CHANGE,
            onClick = {}
        )
    }
}

@WearPreview
@Composable
private fun StopChipErrorPreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample()),
        error = Exception("No data!")
    )
    val leg = getT1Leg()
    CenterColumn {
        StopChip(
            model = model,
            leg = leg,
            stop = leg.stopSequence.first(),
            stopType = StopType.DESTINATION,
            onClick = {}
        )
    }
}

@WearPreview
@Composable
private fun StopChipSkippedPreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample()),
    )
    val leg = getT1Leg()
    CenterColumn {
        StopChip(
            model = model,
            leg = leg,
            stop = leg.stopSequence.first()
                .applyScheduleRelationship(ScheduleRelationship.SKIPPED),
            stopType = StopType.DESTINATION,
            onClick = {}
        )
    }
}
