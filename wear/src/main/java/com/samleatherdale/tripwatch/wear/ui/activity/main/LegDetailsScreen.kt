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
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.icons.*
import com.samleatherdale.tripwatch.common.model.LegWithPos
import com.samleatherdale.tripwatch.common.model.TripPlannerLeg
import com.samleatherdale.tripwatch.common.model.TripPlannerStop
import com.samleatherdale.tripwatch.common.model.getTripPlannerResponseExample
import com.samleatherdale.tripwatch.common.util.getNameParts
import com.samleatherdale.tripwatch.common.util.getRelativeTimeString
import com.samleatherdale.tripwatch.wear.ui.components.InfoItem
import com.samleatherdale.tripwatch.wear.ui.components.InfoItemChip
import com.samleatherdale.tripwatch.wear.ui.components.RealtimeStatusIndicator
import com.samleatherdale.tripwatch.wear.ui.components.ScalingLazyColumnWithRotary
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.getLineColor
import com.samleatherdale.tripwatch.wear.ui.util.RelativeTimeInfo
import com.samleatherdale.tripwatch.wear.ui.util.getRelativeTimeInfo

@Composable
fun LegDetailsScreen(
    modifier: Modifier = Modifier,
    model: TripViewModelInterface,
    legWithPos: LegWithPos,
    state: ScalingLazyListState
) {
    var staticListItemCount = 0
    val keyLabel = "stop_label"
    staticListItemCount++
    val keyBtnJump = "stop_btn_jump"
    staticListItemCount++

    val leg = legWithPos.leg
    val stops = leg.getStops()
    var selectedItem by remember { mutableStateOf(-1) }
    val iconModifier = Modifier.size(24.dp)

    LaunchedEffect(key1 = selectedItem) {
        if (selectedItem >= 0) {
            state.animateScrollToItem(staticListItemCount + selectedItem)
        }
    }

    fun scrollToCurrentItem() {
        selectedItem = -1 // Reset it so we can animate again
        val idx = stops.indexOfFirst { it.isTimeInFuture() }
        selectedItem = if (idx >= 0) idx else stops.lastIndex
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
        ) {
            item(key = keyLabel) {
                Text(text = "Stops")
            }
            item(key = keyBtnJump) {
                CompactChip(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { scrollToCurrentItem() },
                    colors = ChipDefaults.secondaryChipColors(),
                    icon = {
                        Icon(
                            modifier = iconModifier,
                            imageVector = ArrowDown,
                            contentDescription = "Jump to current"
                        )
                    },
                    label = { Text(text = "Jump to current stop") },
                )
            }
            items(stops.size) { idx ->
                val stop = stops[idx]
                val isFirst = idx == 0
                val isLast = idx == stops.lastIndex
                val stopType =
                    if (isFirst && legWithPos.isFirst) StopType.ORIGIN
                    else if (isLast && legWithPos.isLast) StopType.DESTINATION
                    else if (isFirst || isLast) StopType.CHANGE
                    else StopType.NONE
                StopChip(model = model, leg = leg, stop = stop, stopType = stopType)
            }
            item {
                Text(text = "Info")
            }
            val infoItems = mutableListOf(
                InfoItem(
                    title = "Segment duration",
                    body = getRelativeTimeString(
                        leg.getDepartureEst(),
                        leg.getArrivalEst(),
                        affix = false
                    ),
                    icon = TripTime
                )
            )
            items(infoItems.size) {
                val item = infoItems[it]
                InfoItemChip(item = item)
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
    val timeEst = stop.getTimeEst()
    val timePlanned = stop.getTimePlanned()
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
                if (timeEst != null && timePlanned != null) {
                    val departTimeInfo = getRelativeTimeInfo(timeEst, timePlanned)
                    RealtimeRow(model = model, departTimeInfo = departTimeInfo)
                }
            }
        }
    )
}

@Composable
private fun RealtimeRow(
    model: TripViewModelInterface,
    departTimeInfo: RelativeTimeInfo
) {
    val fontSize = 14.sp
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (model.isError == null) {
            RealtimeStatusIndicator(color = departTimeInfo.color.bg)
        }
        Text(
            text = "${departTimeInfo.absTime} / ${departTimeInfo.relTime}",
            fontSize = fontSize
        )
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun LegDetailsPreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample())
    )
    val trip = model.getTripById("122V.959.133.12.A.8.74118085") ?: throw Exception("Impossible")
    val legWithPos = trip.getLeg("122V.959.133.12.A.8.74118085") ?: throw Exception("Impossible")
    val leg = legWithPos.leg
    Box(
        modifier = Modifier.offset(y = 30.dp)
    ) {
        StopChip(
            model = model,
            leg = leg,
            stop = leg.stopSequence[0],
            stopType = StopType.ORIGIN
        )
    }
}