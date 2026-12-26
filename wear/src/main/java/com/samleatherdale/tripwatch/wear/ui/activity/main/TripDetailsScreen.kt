package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import com.google.transit.realtime.GtfsRealtimeTrains.TripUpdate.StopTimeUpdate
import com.samleatherdale.tripwatch.common.model.*
import com.samleatherdale.tripwatch.common.model.mocks.DocsFixtures
import com.samleatherdale.tripwatch.common.myiconpack.*
import com.samleatherdale.tripwatch.common.util.formatStationName
import com.samleatherdale.tripwatch.common.util.getHoursMinutesDiff
import com.samleatherdale.tripwatch.common.util.getPlatformName
import com.samleatherdale.tripwatch.common.util.getRunningRelativeText
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.model.TripUiState
import com.samleatherdale.tripwatch.wear.ui.util.tripStatusLabel
import com.samleatherdale.tripwatch.wear.ui.components.*
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview
import com.samleatherdale.tripwatch.wear.ui.theme.getChangeoverColor
import com.samleatherdale.tripwatch.wear.ui.theme.getLineColor
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen
import com.samleatherdale.tripwatch.wear.ui.util.getDepartureTimeInfo
import kotlinx.coroutines.delay

@Composable
fun TripDetailsScreen(
    modifier: Modifier = Modifier,
    model: TripViewModelInterface,
    trip: TripPlannerJourney,
    onSelectTrip: (trip: TripPlannerJourney?) -> Unit,
    onViewLeg: (leg: TripPlannerLeg) -> Unit,
    alarm: AlarmSettings?,
    onScheduleAlarm: () -> Unit,
    state: ScalingLazyListState,
) {
    TrackedScreen(name = "TripDetailsScreen")
    var showDeparted by remember { mutableStateOf(false) }
    var scrollToChangeover by remember { mutableIntStateOf(0) }

    val keyTripTitle = "tripTitle"
    val keyBtnSelect = "tripSelect"
    val keyChangeoverAlert = "tripChangeoverAlert"
    var staticListItemCount = listOf(
        keyTripTitle,
        keyBtnSelect,
        keyChangeoverAlert,
    ).size

    val allLegs = trip.getLegsWithChangeovers()
    val (upcomingLegs, departedLegs) = allLegs.partition { it.isCurrentOrFuture() }
    val legs = if (showDeparted) allLegs else upcomingLegs
    val showExpandButton = departedLegs.isNotEmpty()

    val keyExpand = "tripExpand"
    if (showExpandButton) {
        staticListItemCount++
    }
    val keyDivider = "tripDivider"
    if (showDeparted) {
        staticListItemCount++
    }

    val changeoverStatus = trip.getChangeoverStatus()
    val isSelected = model.savedTrip?.journey?.getId() == trip.getId()
    val infoItems = getTripInfoItems(trip, model.fareType)

    LaunchedEffect(scrollToChangeover) {
        val legIdx = if (scrollToChangeover > 0) {
            legs.indexOfFirst {
                it.getChangeoverStatus() != null && it.isCurrentOrFuture()
            }
        } else null
        if (legIdx != null) {
            delay(250)
            state.animateScrollToItem(staticListItemCount + legIdx)
        }
    }

    @Composable
    fun renderListItem(legList: List<TripPlannerLeg>, idx: Int) {
        val leg = legList[idx]
        if (leg.isChangeover) {
            ChangeoverSegment(leg = leg)
        } else {
            TripSegment(
                model = model,
                leg = leg,
                onViewLeg = onViewLeg,
                isFirst = leg.isFirst,
                isLast = leg.isLast
            )
        }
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
            item(key = keyTripTitle) {
                Text(
                    text = stringResource(R.string.trip_details_title),
                    textAlign = TextAlign.Center,
                )
            }
            item(key = keyBtnSelect) {
                SelectClearTripChip(
                    scheduledTripSettings = null,
                    isSelected = isSelected,
                    onClick = {
                        onSelectTrip(trip.takeUnless { isSelected })
                    }
                )
            }
            if (changeoverStatus != null) {
                item(key = keyChangeoverAlert) {
                    ChangeoverChip(changeoverStatus = changeoverStatus) {
                        scrollToChangeover++
                    }
                }
            }
            if (showExpandButton) {
                item(keyExpand) {
                    ChevronChip(
                        isTop = showDeparted,
                        isLoading = false,
                        onClick = {
                            showDeparted = !showDeparted
                        },
                        label = stringResource(
                            if (showDeparted) R.string.trip_details_hide_departed
                            else R.string.trip_details_show_departed
                        )
                    )
                }
            }
            if (showDeparted) {
                items(departedLegs.size) {
                    renderListItem(departedLegs, it)
                }
                item(key = keyDivider) {
                    DashedDivider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    )
                }
            }
            items(upcomingLegs.size) {
                renderListItem(upcomingLegs, it)
            }
            if (trip.canSetAlarm()) {
                item {
                    SetAlarmChip(alarm = alarm, onClick = onScheduleAlarm)
                }
            }
            item {
                Text(text = stringResource(R.string.trip_details_info))
            }
            if (trip.isDepartureOnly) {
                item {
                    TitleCard(
                        onClick = {},
                        title = { Text(text = stringResource(R.string.trip_details_departure_only)) }
                    ) {
                        Text(
                            text = stringResource(R.string.trip_details_departure_only_body)
                        )
                    }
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
fun getTripInfoItems(trip: TripPlannerJourney, fareType: FareType): List<InfoItem> {
    val context = LocalContext.current
    val infoItems = mutableListOf<InfoItem>()
    if (trip.legs.size == 1) {
        infoItems.addAll(getLegInfoItems(trip.legs.first()))
    } else if (!trip.isDepartureOnly) {
        infoItems.add(
            InfoItem(
                title = stringResource(R.string.trip_details_travel_time),
                body = getHoursMinutesDiff(
                    trip.getDepartureEst(),
                    trip.getArrivalEst(),
                ),
                icon = TripTime
            )
        )
    }

    val ticket = trip.fare?.tickets?.filter {
        it.person == fareType.person
    }?.maxByOrNull {
        // Return the fare spanning the largest number of legs
        (it.toLeg ?: 0) - (it.fromLeg ?: 0)
    }
    ticket?.properties?.priceTotalFare?.let {
        infoItems.add(
            InfoItem(
                title = stringResource(R.string.trip_details_fare, stringResource(fareType.labelRes)),
                body = stringResource(R.string.trip_details_fare_amount, it),
                icon = CreditCard
            )
        )
    }
    return infoItems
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
            contentDescription = stringResource(R.string.cd_transfer),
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
                        contentDescription = stringResource(R.string.cd_show_details),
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
                        icon = if (isFirst) LineStart else Change,
                        iconContentDescription = stringResource(
                            if (isFirst) R.string.cd_nav_start else R.string.cd_nav_change
                        )
                    )
                    HorizontalDivider()
                    StationPlatformRow(
                        name = leg.getToName(),
                        icon = if (isLast) LineEnd else Change,
                        iconContentDescription = stringResource(
                            if (isLast) R.string.cd_nav_end else R.string.cd_nav_change
                        )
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
    iconContentDescription: String? = null,
) {
    val platform = getPlatformName(name)
    val station = formatStationName(name, platform.isNotEmpty())

    Row(
        horizontalArrangement = Arrangement.Start
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = iconContentDescription,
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
    val context = LocalContext.current
    val (est, planned) = leg.getCurrentEstPlannedTimes()
    val departTimeInfo = getDepartureTimeInfo(est, planned)
    val hasRealtime = leg.hasRealtime
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = leg.getDepartureArrivalString(LocalContext.current),
            fontSize = MaterialTheme.typography.caption1.fontSize
        )
    }
    if (hasRealtime != null && !leg.transportation.isWalk()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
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
                    leg.isCancelled != TripStatus.None -> context.tripStatusLabel(leg.isCancelled)
                    model.hasError() -> stringResource(R.string.status_failed_fetch)
                    hasRealtime != false -> getRunningRelativeText(context, est, planned)
                    else -> stringResource(R.string.status_realtime_unavailable)
                },
                fontSize = MaterialTheme.typography.caption2.fontSize
            )
        }
    }

}

@WearPreview
@Composable
private fun TripDetailsScreenPreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample())
    )
    val trip = getParraTrip()
    TripDetailsScreen(
        model = model,
        trip = trip,
        onSelectTrip = {},
        onViewLeg = {},
        alarm = null,
        onScheduleAlarm = {},
        state = rememberScalingLazyListState(),
    )
}

@WearPreview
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

@WearPreview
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

@WearPreview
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

@WearPreview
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

@WearPreview
@Composable
private fun ChangeoverTripDetailsPreview() {
    val previewNow = java.time.ZonedDateTime.now()
    val trip = DocsFixtures.rebaseTo(
        DocsFixtures.impossibleChangeoverJourney,
        previewNow,
    )
    TripDetailsScreen(
        model = MockTripViewModel(
            tripListState = TripUiState.Success(
                listOf(trip),
                fetchTime = previewNow,
            ),
            isLoading = false,
        ),
        trip = trip,
        onSelectTrip = {},
        onViewLeg = {},
        alarm = null,
        onScheduleAlarm = {},
        state = rememberScalingLazyListState(initialCenterItemIndex = 2),
    )
}
