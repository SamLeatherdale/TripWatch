package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.icons.ArrowDown
import com.samleatherdale.tripwatch.common.icons.Change
import com.samleatherdale.tripwatch.common.icons.LineEnd
import com.samleatherdale.tripwatch.common.icons.LineStart
import com.samleatherdale.tripwatch.common.model.TripPlannerLeg
import com.samleatherdale.tripwatch.common.model.TripPlannerStop
import com.samleatherdale.tripwatch.common.model.getTripPlannerResponseExample
import com.samleatherdale.tripwatch.common.model.setHasRealtimeFalse
import com.samleatherdale.tripwatch.common.util.getNameParts
import com.samleatherdale.tripwatch.common.util.getRunningRelativeText
import com.samleatherdale.tripwatch.wear.ui.components.BorderLine
import com.samleatherdale.tripwatch.wear.ui.components.CenterColumn
import com.samleatherdale.tripwatch.wear.ui.components.RealtimeStatusIndicator
import com.samleatherdale.tripwatch.wear.ui.components.ScalingLazyColumnWithRotary
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.getLineColor
import com.samleatherdale.tripwatch.wear.ui.util.getDepartureTimeInfo
import kotlinx.coroutines.delay

@Composable
fun StopDetailsScreen(
    modifier: Modifier = Modifier,
    model: TripViewModelInterface,
    leg: TripPlannerLeg,
    state: ScalingLazyListState,
    isPreview: Boolean = false,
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
                StopChip(model = model, leg = leg, stop = stop, stopType = stopType)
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
    stopType: StopType
) {
    val bgColor =
        if (stop.isTimeInFuture()) getLineColor(transport = leg.transportation)
        else MaterialTheme.colors.surface
    val nameParts = getNameParts(stop.disassembledName, stop.name)

    val iconModifier = Modifier
        .padding(top = 4.dp, end = 2.dp)
        .size(14.dp)
    TitleCard(
        onClick = { },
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

                    BorderLine()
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
                            )

                            Text(
                                text = if (model.hasError()) {
                                    "Failed to fetch data"
                                } else if (timeEst != null && hasRealtime != false) {
                                    getRunningRelativeText(
                                        timeEst,
                                        timePlanned
                                    )
                                } else {
                                    "Realtime unavailable"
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
private fun LegDetailsPreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample())
    )
    val trip = model.getTripById("122V.959.133.12.A.8.74118085") ?: throw Exception("Impossible")
    val leg = trip.getLeg("122V.959.133.12.A.8.74118085") ?: throw Exception("Impossible")
    StopDetailsScreen(
        isPreview = true,
        model = model,
        leg = leg,
        state = rememberScalingLazyListState()
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun StopChipRealtimePreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample())
    )
    val trip = model.getTripById("122V.959.133.12.A.8.74118085") ?: throw Exception("Impossible")
    val leg = trip.getLeg("122V.959.133.12.A.8.74118085") ?: throw Exception("Impossible")
    CenterColumn {
        StopChip(
            model = model,
            leg = leg,
            stop = leg.stopSequence.first(),
            stopType = StopType.ORIGIN
        )
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun StopChipNoRealtimePreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample())
    )
    val trip = setHasRealtimeFalse(
        model.getTripById("122V.959.133.12.A.8.74118085") ?: throw Exception("Impossible")
    )
    val leg = trip.getLeg("122V.959.133.12.A.8.74118085") ?: throw Exception("Impossible")
    CenterColumn {
        StopChip(
            model = model,
            leg = leg,
            stop = leg.stopSequence.first(),
            stopType = StopType.CHANGE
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
    val trip = model.getTripById("122V.959.133.12.A.8.74118085") ?: throw Exception("Impossible")
    val leg = trip.getLeg("122V.959.133.12.A.8.74118085") ?: throw Exception("Impossible")
    CenterColumn {
        StopChip(
            model = model,
            leg = leg,
            stop = leg.stopSequence.first(),
            stopType = StopType.DESTINATION
        )
    }
}