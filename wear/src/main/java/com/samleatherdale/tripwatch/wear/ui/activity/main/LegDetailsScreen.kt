package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.samleatherdale.tripwatch.common.icons.*
import com.samleatherdale.tripwatch.common.model.AlarmSettings
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.TripPlannerLeg
import com.samleatherdale.tripwatch.common.model.getT1Leg
import com.samleatherdale.tripwatch.common.util.getHoursMinutesDiff
import com.samleatherdale.tripwatch.wear.ui.components.*
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen

@Composable
fun LegDetailsScreen(
    state: ScalingLazyListState,
    modifier: Modifier = Modifier,
    leg: TripPlannerLeg,
    alarm: AlarmSettings?,
    onViewStops: () -> Unit,
    onViewAlerts: () -> Unit,
    onScheduleAlarm: () -> Unit,
) {
    TrackedScreen(name = "LegDetailsScreen")
    val alerts = leg.getAlerts()
    val transport = leg.transportation
    val isWalk = transport.getTransportMode() == TransportMode.WALK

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
            item {
                AnnotatedTransportIcon(transport = transport, text = transport.getOperatorName())
            }
            item {
                Chip(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onViewStops,
                    label = { Text(text = "View ${if (isWalk) "route" else "stops"}") },
                    secondaryLabel = transport.getHeadsign()
                        ?.let { { AutoscrollText(text = it) } },
                )
            }
            if (alerts.isNotEmpty()) {
                item {
                    Chip(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onViewAlerts,
                        label = {
                            Row {
                                Text(text = "View alerts")
                            }
                        },
                        secondaryLabel = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            )
                            {
                                leg.getAlerts().groupingBy { getAlertIcon(it) }.eachCount()
                                    .forEach { (icon, count) ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        )
                                        {
                                            Icon(
                                                modifier = Modifier.size(12.dp),
                                                imageVector = icon,
                                                contentDescription = "Alert"
                                            )
                                            Text(text = count.toString())
                                        }
                                    }
                            }
                        }
                    )
                }
            }
            if (leg.canSetAlarm()) {
                item {
                    SetAlarmChip(alarm = alarm, onClick = onScheduleAlarm)
                }
            }

            // Info items
            val infoItems = mutableListOf<InfoItem>()
            if (leg.carriages.isNotEmpty()) {
                infoItems.add(
                    InfoItem(
                        title = "Occupancy",
                        icon = Group,
                    ) {
                        OccupancyIndicatorRow(cars = leg.carriages)
                    }
                )
            }
            if (!leg.isDepartureOnly) {
                infoItems.add(
                    InfoItem(
                        title = "Duration",
                        body = getHoursMinutesDiff(
                            leg.getDepartureEst(),
                            leg.getArrivalEst()
                        ),
                        icon = TripTime
                    )
                )
            }

            val parsedTripId = leg.transportation.parseTripId()
            val setType = parsedTripId?.setType
            if (setType != null) {
                infoItems.add(
                    InfoItem(
                        title = "Train type",
                        body = "${parsedTripId.countCars} cars - ${setType.fullName}",
                        icon = Train
                    )
                )
            }
            leg.origin.properties?.getTravelInCarsBody()?.let {
                infoItems.add(
                    InfoItem(
                        title = "Travel in cars",
                        body = it,
                        icon = Train
                    )
                )
            }
            leg.isWheelchairAccessible()?.let {
                infoItems.add(
                    InfoItem(
                        title = "Accessible",
                        body = if (it) "Yes" else "No",
                        icon = if (it) Accessible else NotAccessible
                    )
                )
            }
            if (infoItems.isNotEmpty()) {
                item {
                    Text(text = "Info")
                }
                items(infoItems.size) {
                    val item = infoItems[it]
                    InfoItemChip(item = item)
                }
            }
        }
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun LegDetailsPreview() {
    val leg = getT1Leg()
    LegDetailsScreen(
        leg = leg,
        onViewStops = { },
        onViewAlerts = { },
        state = rememberScalingLazyListState(),
        alarm = AlarmSettings(),
        onScheduleAlarm = {}
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun LegDetailsLongNamePreview() {
    val leg = getT1Leg()
    LegDetailsScreen(
        leg = leg.copy(
            transportation = leg.transportation.copy(
                disassembledName = "MMMMM",
                operator = leg.transportation.operator?.copy(
                    name = "NSW TrainLink Trains"
                )
            )
        ),
        onViewStops = { },
        onViewAlerts = { },
        state = rememberScalingLazyListState(),
        alarm = null,
        onScheduleAlarm = {}
    )
}