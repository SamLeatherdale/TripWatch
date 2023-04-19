package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.CardDefaults
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.CompactChip
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TitleCard
import com.google.transit.realtime.GtfsRealtimeTrains.TripUpdate.StopTimeUpdate.ScheduleRelationship
import com.samleatherdale.tripwatch.common.icons.ArrowDown
import com.samleatherdale.tripwatch.common.icons.Change
import com.samleatherdale.tripwatch.common.icons.LineEnd
import com.samleatherdale.tripwatch.common.icons.LineStart
import com.samleatherdale.tripwatch.common.model.TripPlannerLeg
import com.samleatherdale.tripwatch.common.model.TripPlannerStop
import com.samleatherdale.tripwatch.common.model.TripStatus
import com.samleatherdale.tripwatch.common.model.getT1Leg
import com.samleatherdale.tripwatch.common.model.getTripPlannerResponseExample
import com.samleatherdale.tripwatch.common.util.getNameParts
import com.samleatherdale.tripwatch.common.util.getRunningRelativeText
import com.samleatherdale.tripwatch.wear.ui.components.CenterColumn
import com.samleatherdale.tripwatch.wear.ui.components.HorizontalDivider
import com.samleatherdale.tripwatch.wear.ui.components.RealtimeStatusIndicator
import com.samleatherdale.tripwatch.wear.ui.components.ScalingLazyColumnWithRotary
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.getLineColor
import com.samleatherdale.tripwatch.wear.ui.util.getDepartureTimeInfo
import kotlinx.coroutines.delay

@Composable
fun StopListScreen(
    modifier: Modifier = Modifier,
    model: TripViewModelInterface,
    leg: TripPlannerLeg,
    state: ScalingLazyListState,
    isPreview: Boolean = false,
    onViewStop: (stop: TripPlannerStop) -> Unit,
) {
    val staticListItemCount = 2
    val keyLabel = "stopLabel"
    val keyBtnJump = "stopBtnJumpCurrent"

    val stops = leg.getStops()

    fun getCurrentStopIndex(): Int {
        val idx = stops.indexOfFirst { it.isTimeInFuture() }
        return if (idx >= 0) idx else stops.lastIndex
    }

    var selectedItem by remember { mutableStateOf(getCurrentStopIndex()) }
    var animationCount by remember { mutableStateOf(0) }
    val iconModifier = Modifier.size(24.dp)

    LaunchedEffect(key1 = animationCount) {
        if (animationCount == 0) {
            delay(250)
        }
        state.animateScrollToItem(staticListItemCount + selectedItem)
    }

    fun scrollToCurrentItem() {
        selectedItem = getCurrentStopIndex()
        animationCount++
    }

    AppTheme {
        ScalingLazyColumnWithRotary(
            isPreview = isPreview,
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colors.background),
            verticalArrangement = Arrangement.spacedBy(
                4.dp,
                alignment = Alignment.CenterVertically
            ),
            state = state,
        ) {
            item(key = keyLabel) {
                Text(text = "Stops")
            }
            item(key = keyBtnJump) {
                CompactChip(
                    onClick = { scrollToCurrentItem() },
                    colors = ChipDefaults.secondaryChipColors(),
                    icon = {
                        Icon(
                            modifier = iconModifier,
                            imageVector = ArrowDown,
                            contentDescription = "Jump to current"
                        )
                    },
                    label = { Text(text = "Jump to current") },
                )
            }
            items(stops.size) { idx ->
                val stop = stops[idx]
                val isFirst = idx == 0
                val isLast = idx == stops.lastIndex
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
                    onClick = { onViewStop(stop) })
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
    val nameParts = getNameParts(stop.disassembledName, stop.name)

    val iconModifier = Modifier
        .padding(top = 4.dp, end = 2.dp)
        .size(14.dp)
    TitleCard(
        onClick = onClick,
        time = { },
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
                        contentDescription = icon.name,
                        modifier = iconModifier
                    )
                }

                Text(text = nameParts.station)
            }
        },
        content = {
            Column {
                val platform = nameParts.platform
                if (!platform.isNullOrEmpty()) {
                    Text(text = platform)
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
                                text = "${departTimeInfo.relTime} / ${departTimeInfo.absTime}",
                                fontSize = MaterialTheme.typography.caption1.fontSize
                            )
                        }
                    }

                    val hasRealtime = stop.hasRealtime ?: if (timeEst != null) true else null
                    if (hasRealtime != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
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
                                    model.hasError() -> {
                                        "Failed to fetch data"
                                    }

                                    stop.isSkipped === TripStatus.Skipped -> {
                                        "Stop skipped"
                                    }

                                    timeEst != null && hasRealtime != false -> {
                                        getRunningRelativeText(
                                            timeEst,
                                            timePlanned
                                        )
                                    }

                                    else -> {
                                        "Realtime unavailable"
                                    }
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

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun StopListPreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample())
    )
    val leg = getT1Leg()
    StopListScreen(
        isPreview = true,
        model = model,
        leg = leg,
        state = rememberScalingLazyListState(),
        onViewStop = {}
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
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

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun StopChipNoRealtimePreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample())
    )
    val leg = getT1Leg()
    CenterColumn {
        StopChip(
            model = model,
            leg = leg,
            stop = leg.stopSequence.first().applyScheduleRelationship(
                ScheduleRelationship.NO_DATA
            ),
            stopType = StopType.CHANGE,
            onClick = {}
        )
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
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

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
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