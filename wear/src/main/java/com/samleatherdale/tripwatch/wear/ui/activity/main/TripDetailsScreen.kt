package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import com.google.transit.realtime.GtfsRealtimeTrains.TripUpdate.StopTimeUpdate
import com.samleatherdale.tripwatch.common.icons.*
import com.samleatherdale.tripwatch.common.model.*
import com.samleatherdale.tripwatch.common.util.*
import com.samleatherdale.tripwatch.wear.ui.components.*
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.getChangeoverColor
import com.samleatherdale.tripwatch.wear.ui.theme.getLineColor
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen
import com.samleatherdale.tripwatch.wear.ui.util.getDepartureTimeInfo
import kotlinx.coroutines.delay
import java.text.DecimalFormat
import java.time.temporal.Temporal
import java.util.Locale

@Composable
fun TripDetailsScreen(
    modifier: Modifier = Modifier,
    model: TripViewModelInterface,
    trip: TripPlannerJourney,
    onSelectTrip: (trip: TripPlannerJourney?) -> Unit,
    onStartTrip: (trip: TripPlannerJourney?) -> Unit,
    onViewLeg: (leg: TripPlannerLeg) -> Unit,
    alarm: AlarmSettings? = null,
    onScheduleAlarm: () -> Unit,
    state: ScalingLazyListState,
) {
    TrackedScreen(name = "TripDetailsScreen")
    val staticListItemCount = 2
    val keySegmentsLabel = "tripSegmentsLabel"
    val keyBtnSelect = "tripSelect"
    val legs = trip.getLegsWithChangeovers(includeWaitSamePlatform = true)

    fun getCurrentLegIndex() = legs.indexOfFirst { it.isCurrentOrFuture() }

    LaunchedEffect(key1 = trip.getId()) {
        val selectedItem =
            if (trip.getChangeoverStatus() != null) legs.indexOfFirst {
                it.getChangeoverStatus() != null && it.isCurrentOrFuture()
            }
            else getCurrentLegIndex()
        if (selectedItem > 0) {
            delay(250)
            state.animateScrollToItem(staticListItemCount + selectedItem)
        }
    }

    val isSelected = model.savedTrip?.journey?.getId() == trip.getId()
    val isNavigation = model.isNavigation && isSelected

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
            item(key = keyBtnSelect) {
                WatchStartNavigationChip(
                    modifier = Modifier.fillMaxWidth(),
                    isSelected = isSelected,
                    isNavigation = isNavigation,
                    secondaryEnabled = !trip.isDepartureOnly,
                    onSelect = {
                        onSelectTrip(trip.takeUnless { isSelected })
                    },
                    onStart = {
                        onStartTrip(trip.takeUnless { isNavigation })
                    })
            }
            item(key = keySegmentsLabel) {
                Text(text = "Segments")
            }
            items(legs.size) { idx ->
                val leg = legs[idx]
                if (leg.isChangeover) {
                    ChangeoverSegment(leg = leg)
                } else {
                    val isFirst = idx == 0
                    val isLast = idx == legs.lastIndex
                    TripSegment(
                        model = model,
                        leg = leg,
                        onViewLeg = onViewLeg,
                        isFirst = isFirst,
                        isLast = isLast
                    )
                }
            }
            if (trip.canSetAlarm()) {
                item {
                    SetAlarmChip(alarm = alarm, onClick = onScheduleAlarm)
                }
            }
            item {
                Text(text = "Info")
            }
            if (trip.isDepartureOnly) {
                item {
                    TitleCard(
                        onClick = {},
                        title = { Text(text = "Departure only") }
                    ) {
                        Text(
                            text = "This trip does not have any arrival info. " +
                                    "Some features are not available."
                        )
                    }
                }
            }
            val infoItems = mutableListOf<InfoItem>()
            if (!trip.isDepartureOnly) {
                infoItems.add(
                    InfoItem(
                        title = "Trip duration",
                        body = getHoursMinutesDiff(
                            trip.getDepartureEst(),
                            trip.getArrivalEst(),
                        ),
                        icon = TripTime
                    )
                )
            }

            val ticket = trip.fare?.tickets?.firstOrNull()
            if (ticket?.id?.isNotEmpty() == true) {
                ticket.priceBrutto?.let {
                    infoItems.add(
                        InfoItem(
                            title = "Adult fare",
                            body = DecimalFormat.getCurrencyInstance(Locale.US).format(it),
                            icon = Payments
                        )
                    )
                }
            }
            items(infoItems.size) {
                val item = infoItems[it]
                InfoItemChip(item = item)
            }
        }
    }
}

@Composable
private fun ChangeoverSegment(leg: TripPlannerLeg) {
    val changeoverStatus = leg.getChangeoverStatus()
    val color = getChangeoverColor(changeoverStatus = changeoverStatus)
    Row(
        modifier = Modifier.padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = leg.transportation.mode?.icon ?: Transfer,
            contentDescription = "Transfer",
            modifier = Modifier.size(22.dp),
            tint = color
        )
        Text(
            text = getHoursMinutesDiff(
                leg.getDepartureEst(),
                leg.getArrivalEst(),
                allowNegative = true,
            ),
            color = color
        )
    }
}

@Composable
private fun TripSegment(
    model: TripViewModelInterface,
    leg: TripPlannerLeg,
    onViewLeg: (leg: TripPlannerLeg) -> Unit,
    isFirst: Boolean,
    isLast: Boolean
) {
    val transport = leg.transportation

    val bgColor =
        if (leg.isCurrentOrFuture()) getLineColor(transport) else MaterialTheme.colors.surface
    val hasDetailsView = leg.getStops().isNotEmpty()
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val maximumWidth = maxWidth
        AppCard(
            onClick = {
                if (hasDetailsView) {
                    onViewLeg(leg)
                }
            },
            appImage = {
                TransportIcon(transport = transport)
            },
            appName = {
                Text(
                    modifier = Modifier.widthIn(max = maximumWidth - 80.dp),
                    text = transport.getOperatorName(),
                    maxLines = 2,
                    fontSize = MaterialTheme.typography.caption2.fontSize
                )
            },
            time = {
                if (hasDetailsView) {
                    val occupancy = leg.occupancy
                    if (occupancy != null) {
                        OccupancyIndicatorSingle(
                            modifier = Modifier.padding(start = 4.dp),
                            status = occupancy
                        )
                    }
                    Icon(
                        imageVector = ChevronRight,
                        contentDescription = "Show details",
                        modifier = Modifier.size(18.dp)
                    )
                }
            },
            backgroundPainter = CardDefaults.cardBackgroundPainter(
                startBackgroundColor = bgColor,
            ),
            contentColor = Color.White,
            title = {
                Column {
                    StationPlatformRow(
                        name = leg.getFromName(),
                        icon = if (isFirst) LineStart else Change
                    )
                    HorizontalDivider()
                    StationPlatformRow(
                        name = leg.getToName(),
                        icon = if (isLast) LineEnd else Change
                    )
                    HorizontalDivider()
                }
            }
        ) {
            RealtimeRow(
                model = model,
                leg = leg
            )
        }
    }
}

@Composable
fun StationPlatformRow(
    name: String,
    icon: ImageVector? = null,
) {
    val platform = getPlatformName(name)
    val station = formatStationName(name, platform.isNotEmpty())

    Row(
        horizontalArrangement = Arrangement.Start
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = icon.name,
                modifier = Modifier
                    .padding(top = 4.dp, end = 4.dp)
                    .size(14.dp)
            )
        }
        Text(
            modifier = Modifier.weight(weight = 1f, fill = true),
            fontSize = MaterialTheme.typography.body2.fontSize,
            text = station
        )
        if (platform.isNotEmpty()) {
            Box(modifier = Modifier.padding(start = 4.dp, top = 2.dp)) {
                TransportIcon(
                    color = Color.Transparent,
                    text = platform,
                    shape = RectangleShape,
                )
            }
        }
    }
}

@Composable
private fun RealtimeRow(
    model: TripViewModelInterface,
    leg: TripPlannerLeg,
) {
    val (est, planned) = leg.getCurrentEstPlannedTimes()
    val departTimeInfo = getDepartureTimeInfo(est, planned)
    val hasRealtime = leg.hasRealtime
    val formatTime = @Composable { time: Temporal ->
        formatUserTime(LocalContext.current, time, true)
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = listOfNotNull(
                formatTime(leg.getDepartureEst()),
                formatTime(leg.getArrivalEst()).takeUnless { leg.isDepartureOnly }
            ).joinToString(" - "),
            fontSize = MaterialTheme.typography.caption1.fontSize
        )
    }
    if (hasRealtime != null && !leg.transportation.isWalk()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RealtimeStatusIndicator(
                color = departTimeInfo.color.bg,
                isError = model.hasError(),
                isRealtime = hasRealtime,
                isCancelled = leg.isCancelled
            )
            Text(
                text = when {
                    leg.isCancelled != TripStatus.None -> leg.isCancelled.name
                    model.hasError() -> "Failed to fetch data"
                    hasRealtime != false -> getRunningRelativeText(est, planned)
                    else -> "Realtime unavailable"
                },
                fontSize = MaterialTheme.typography.caption2.fontSize
            )
        }
    }

}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun TripDetailsScreenPreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample())
    )
    val trip = getParraTrip()
    TripDetailsScreen(
        state = rememberScalingLazyListState(),
        model = model,
        trip = trip,
        onSelectTrip = {},
        onStartTrip = {},
        onViewLeg = {},
        onScheduleAlarm = {},
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun TripSegmentRealtimePreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample())
    )
    val leg = getT1Leg().copy(
        hasRealtime = true,
        occupancy = StopTimeUpdate.OccupancyStatus.STANDING_ROOM_ONLY
    )
    CenterColumn {
        TripSegment(
            model = model,
            leg = leg,
            onViewLeg = {},
            isFirst = true,
            isLast = false
        )
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun TripSegmentNoRealtimePreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample())
    )
    val leg = getT1Leg().copy(
        hasRealtime = false,
        occupancy = StopTimeUpdate.OccupancyStatus.NOT_ACCEPTING_PASSENGERS
    )
    CenterColumn {
        TripSegment(
            model = model,
            leg = leg,
            onViewLeg = {},
            isFirst = true,
            isLast = false
        )
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun TripSegmentLoadingRealtimePreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample())
    )
    val leg = getT1Leg().copy(
        hasRealtime = null,
        occupancy = StopTimeUpdate.OccupancyStatus.NOT_ACCEPTING_PASSENGERS
    )
    CenterColumn {
        TripSegment(
            model = model,
            leg = leg,
            onViewLeg = {},
            isFirst = true,
            isLast = false
        )
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun TripSegmentCancelledPreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample())
    )
    val leg = getT1Leg().copy(
        hasRealtime = false,
        occupancy = StopTimeUpdate.OccupancyStatus.NOT_ACCEPTING_PASSENGERS,
        isCancelled = TripStatus.Cancelled
    )
    CenterColumn {
        TripSegment(
            model = model,
            leg = leg,
            onViewLeg = {},
            isFirst = true,
            isLast = false
        )
    }
}