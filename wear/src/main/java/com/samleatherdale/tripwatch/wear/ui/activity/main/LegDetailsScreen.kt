package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.icons.PinLocation
import com.samleatherdale.tripwatch.common.icons.Train
import com.samleatherdale.tripwatch.common.icons.TripTime
import com.samleatherdale.tripwatch.common.model.TripPlannerLeg
import com.samleatherdale.tripwatch.common.model.getTripPlannerResponseExample
import com.samleatherdale.tripwatch.common.model.parseTripId
import com.samleatherdale.tripwatch.common.util.getRelativeTimeString
import com.samleatherdale.tripwatch.wear.ui.components.InfoItem
import com.samleatherdale.tripwatch.wear.ui.components.InfoItemChip
import com.samleatherdale.tripwatch.wear.ui.components.ScalingLazyColumnWithRotary
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme

@Composable
fun LegDetailsScreen(
    modifier: Modifier = Modifier,
    model: TripViewModelInterface,
    leg: TripPlannerLeg,
    onViewStops: () -> Unit,
    onViewAlerts: () -> Unit,
    state: ScalingLazyListState
) {
    val iconModifier = Modifier.size(24.dp)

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
                Chip(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onViewStops,
                    label = { Text(text = "View stops") },
                    icon = {
                        Icon(
                            modifier = iconModifier,
                            imageVector = PinLocation,
                            contentDescription = "Stops"
                        )
                    }
                )
            }
            item {
                Chip(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onViewAlerts,
                    label = { Text(text = "View alerts") },
                    icon = {
                        Icon(
                            modifier = iconModifier,
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Alerts"
                        )
                    }
                )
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
            val parsedTripId =
                leg.transportation.properties?.RealtimeTripId?.let { parseTripId(it) }
            if (parsedTripId != null) {
                infoItems.add(
                    InfoItem(
                        title = "Train type",
                        body = "${parsedTripId.countCars} cars - ${parsedTripId.setType.fullName}",
                        icon = Train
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
        model = MockTripViewModel(
            tripListState = TripUiState.Success(getTripPlannerResponseExample())
        ),
        leg = leg,
        onViewStops = { },
        onViewAlerts = { },
        state = rememberScalingLazyListState()
    )
}