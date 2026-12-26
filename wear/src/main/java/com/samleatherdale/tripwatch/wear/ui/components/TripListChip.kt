package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.model.*
import com.samleatherdale.tripwatch.common.myiconpack.LineEnd
import com.samleatherdale.tripwatch.common.util.formatStationName
import com.samleatherdale.tripwatch.common.util.getHoursMinutesDiff
import com.samleatherdale.tripwatch.common.util.getPlatformName
import com.samleatherdale.tripwatch.common.util.getRelativeTimeString
import com.samleatherdale.tripwatch.wear.model.TripUiState
import com.samleatherdale.tripwatch.wear.ui.activity.main.MockTripViewModel
import com.samleatherdale.tripwatch.wear.ui.activity.main.TripViewModelInterface
import com.samleatherdale.tripwatch.wear.ui.theme.getLineColor
import com.samleatherdale.tripwatch.wear.ui.util.getDepartureTimeInfo

@Composable
fun TripListChip(
    model: TripViewModelInterface,
    journey: TripPlannerJourney,
    onViewTrip: (trip: TripPlannerJourney) -> Unit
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

    Chip(
        modifier = modifier,
        onClick = {
            onViewTrip(journey)
        },
        colors = ChipDefaults.chipColors(
            backgroundColor = getLineColor(journey.legs.first().transportation),
            contentColor = Color.White
        ),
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
                            text = if (journey.isCancelled != TripStatus.None) {
                                LocalContext.current.let { ctx ->
                                    ctx.getString(
                                        if (journey.isCancelled == TripStatus.Skipped) {
                                            com.samleatherdale.tripwatch.wear.R.string.status_stop_skipped
                                        } else {
                                            com.samleatherdale.tripwatch.wear.R.string.status_cancelled
                                        }
                                    )
                                }
                            } else {
                                getRelativeTimeString(
                                    LocalContext.current,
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
                    isCancelled = journey.isCancelled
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
    val icons = legs.take(3)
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
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            realtimeIndicator()
            Text(
                text = journey.getDepartureArrivalString(LocalContext.current),
                maxLines = 1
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
                            contentDescription = androidx.compose.ui.res.stringResource(
                                com.samleatherdale.tripwatch.wear.R.string.cd_destination
                            )
                        )
                    }
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        } else {
            Text(
                text = getHoursMinutesDiff(
                    journey.getDepartureEst(),
                    journey.getArrivalEst()
                ),
                maxLines = 1
            )
        }
    }
}

@Preview
@Composable
private fun ChipRealtimePreview() {
    // generate a preview for the cancel chip
    val journey = getParraTrip().copy(
        hasRealtime = true
    )
    Row(modifier = Modifier.width(200.dp)) {
        TripListChip(
            model = MockTripViewModel(
                tripListState = TripUiState.Success(getTripPlannerResponseExample()),
            ),
            journey = journey,
        ) { }
    }
}

@Preview
@Composable
private fun ChipCancelPreview() {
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
        ) { }
    }
}

@Preview
@Composable
private fun ChipDeparturePreview() {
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
        ) { }
    }
}
