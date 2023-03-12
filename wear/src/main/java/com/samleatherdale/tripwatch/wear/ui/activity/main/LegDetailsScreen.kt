package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.icons.*
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.TripPlannerLeg
import com.samleatherdale.tripwatch.common.model.getTripPlannerResponseExample
import com.samleatherdale.tripwatch.common.util.getRelativeTimeString
import com.samleatherdale.tripwatch.wear.ui.components.*
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme

@Composable
fun LegDetailsScreen(
    modifier: Modifier = Modifier,
    leg: TripPlannerLeg,
    onViewStops: () -> Unit,
    onViewAlerts: () -> Unit,
    state: ScalingLazyListState,
    isPreview: Boolean = false,
) {
    val iconModifier = Modifier.size(24.dp)
    val alerts = leg.getAlerts()
    val transport = leg.transportation
    val isWalk = transport.getTransportMode() == TransportMode.WALK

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
            item {
                Row {
                    val annotated = AnnotatedString.Builder()
                    annotated.appendInlineContent("[icon]")
                    annotated.append(
                        transport.getOperatorName()
                    )
                    Text(
                        modifier = Modifier,
                        text = annotated.toAnnotatedString(),
                        textAlign = TextAlign.Center,
                        inlineContent = mapOf(
                            "[icon]" to InlineTextContent(
                                placeholder = getTransportIconPlaceholder(
                                    transport = transport,
                                    padding = 4
                                )
                            ) {
                                TransportIcon(transport = transport)
                            }
                        ),
                        maxLines = 1
                    )
                }
            }
            item {
                Chip(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onViewStops,
                    label = { Text(text = "View ${if (isWalk) "route" else "stops"}") },
                    icon = {
                        Icon(
                            modifier = iconModifier,
                            imageVector = PinLocation,
                            contentDescription = "Stops"
                        )
                    }
                )
            }
            if (alerts.isNotEmpty()) {
                item {
                    Chip(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onViewAlerts,
                        label = {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "View alerts")
                                Badge(fgColor = Color.Black, text = alerts.size.toString())
                            }
                        },
                        icon = {
                            Icon(
                                modifier = iconModifier,
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Alerts"
                            )
                        }
                    )
                }
            }
            item {
                Text(text = "Info")
            }
            val infoItems = mutableListOf(
                InfoItem(
                    title = "Duration",
                    body = getRelativeTimeString(
                        leg.getDepartureEst(),
                        leg.getArrivalEst(),
                        affix = false
                    ),
                    icon = TripTime
                )
            )
            val parsedTripId = leg.transportation.parseTripId()
            if (parsedTripId != null) {
                infoItems.add(
                    InfoItem(
                        title = "Train type",
                        body = "${parsedTripId.countCars} cars - ${parsedTripId.setType.fullName}",
                        icon = Train
                    )
                )
            }
            if (leg.carriages.isNotEmpty()) {
                infoItems.add(
                    InfoItem(
                        title = "Occupancy",
                        icon = Group,
                    ) {
                        Row(
                            modifier = Modifier.padding(top = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            leg.carriages.asReversed().mapIndexed { index, occupancyStatus ->
                                OccupancyIndicator(
                                    status = occupancyStatus,
                                    clip = index == leg.carriages.lastIndex
                                )
                            }
                        }

                    }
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
            items(infoItems.size) {
                val item = infoItems[it]
                InfoItemChip(item = item)
            }
        }
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun LegDetailsPreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample())
    )
    val trip = model.getTripById("122V.959.133.12.A.8.74118085") ?: throw Exception("Impossible")
    val leg = trip.getLeg("122V.959.133.12.A.8.74118085") ?: throw Exception("Impossible")
    LegDetailsScreen(
        isPreview = true,
        leg = leg,
        onViewStops = { },
        onViewAlerts = { },
        state = rememberScalingLazyListState()
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun LegDetailsLongNamePreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample())
    )
    val trip = model.getTripById("122V.959.133.12.A.8.74118085") ?: throw Exception("Impossible")
    val leg = trip.getLeg("122V.959.133.12.A.8.74118085") ?: throw Exception("Impossible")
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
        state = rememberScalingLazyListState()
    )
}