package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.model.*
import com.samleatherdale.tripwatch.common.util.firstToLower
import com.samleatherdale.tripwatch.common.util.getNameParts
import com.samleatherdale.tripwatch.wear.model.TripUiState
import com.samleatherdale.tripwatch.wear.ui.components.AutoscrollText
import com.samleatherdale.tripwatch.wear.ui.components.PlatformIconWithDetail
import com.samleatherdale.tripwatch.wear.ui.components.ScalingLazyColumnWithRotary
import com.samleatherdale.tripwatch.wear.ui.components.TransportIconRow
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen

@Composable
fun StopDetailsScreen(
    state: ScalingLazyListState,
    model: TripViewModelInterface,
    stop: TripPlannerStop,
    onSelect: (
        stopType: StopSelectType,
        stopId: Int,
        stop: GenericStopFinderLocation
    ) -> Unit
) {
    TrackedScreen(name = "StopDetailsScreen")

    val currentTrip = model.currentTrip
    val stops = currentTrip.stops
    val chipModifier = Modifier.fillMaxWidth()
    val surfaceBg = ChipDefaults.chipColors(backgroundColor = MaterialTheme.colors.surface)
    AppTheme {
        ScalingLazyColumnWithRotary(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colors.background),
            verticalArrangement = Arrangement.spacedBy(
                4.dp,
                alignment = Alignment.CenterVertically
            ),
            state = state,
        ) {
            val nameParts = getNameParts(stop.name, stop.disassembledName)
            item {
                Text(text = nameParts.station, textAlign = TextAlign.Center)
            }
            if (nameParts.hasDetail()) {
                item {
                    PlatformIconWithDetail(
                        platform = nameParts.platform,
                        detail = nameParts.stationDetail
                    )
                }
            }
            if (stop.productClasses.isNotEmpty()) {
                item {
                    TransportIconRow(getTransportModes(stop.productClasses).filter { it != TransportMode.SCHOOL_BUS })
                }
            }
            val location = GenericStopFinderLocation(
                id = stop.parent?.id ?: stop.id,
                name = stop.parent?.name ?: stop.name,
                transportModes = stop.productClasses
            )

            items(stops.size) { stopIdx ->
                val tripStop = stops[stopIdx]
                Chip(
                    enabled = tripStop.id != location.id,
                    modifier = chipModifier,
                    label = {
                        Text(
                            text = "Set ${
                                currentTrip.getStopLabel(stopIdx).firstToLower()
                            }",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    secondaryLabel = {
                        AutoscrollText(text = tripStop.shortName())
                    },
                    colors = surfaceBg,
                    onClick = { onSelect(StopSelectType.EDIT_STOP, stopIdx, location) }
                )
            }
            item {
                val newStopIdx = stops.lastIndex.takeIf {
                    stops.size == 1
                } ?: (stops.lastIndex - 1)
                Chip(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        onSelect(
                            StopSelectType.NEW_STOP,
                            newStopIdx,
                            location
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add"
                        )
                    },
                    label = {
                        Text(
                            text = "Add stop"
                        )
                    },
                    secondaryLabel = {
                        Text(
                            text = currentTrip.getNewStopLabel(newStopIdx + 1)
                        )
                    }
                )
            }
        }
    }
}

@WearPreview
@Composable
private fun StopDetailsPreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample())
    )
    val stop = getCentral()
    StopDetailsScreen(
        stop = stop,
        state = rememberScalingLazyListState(),
        model = model,
        onSelect = { _, _, _ -> },
    )
}