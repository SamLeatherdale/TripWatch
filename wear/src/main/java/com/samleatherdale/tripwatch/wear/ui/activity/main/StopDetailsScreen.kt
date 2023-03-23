package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.icons.LineEnd
import com.samleatherdale.tripwatch.common.icons.LineStart
import com.samleatherdale.tripwatch.common.model.*
import com.samleatherdale.tripwatch.common.util.getNameParts
import com.samleatherdale.tripwatch.wear.ui.activity.settings.iconModifier
import com.samleatherdale.tripwatch.wear.ui.components.AutoscrollText
import com.samleatherdale.tripwatch.wear.ui.components.CenterRow
import com.samleatherdale.tripwatch.wear.ui.components.ScalingLazyColumnWithRotary
import com.samleatherdale.tripwatch.wear.ui.components.TransportIcon
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme

@Composable
fun StopDetailsScreen(
    state: ScalingLazyListState,
    model: TripViewModelInterface,
    stop: TripPlannerStop,
    isPreview: Boolean = false,
    onSelect: (origin: Boolean, stop: GenericStopFinderLocation) -> Unit
) {
    val chipModifier = Modifier.fillMaxWidth()
    val surfaceBg = ChipDefaults.chipColors(backgroundColor = MaterialTheme.colors.surface)
    AppTheme {
        ScalingLazyColumnWithRotary(
            isPreview = isPreview,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colors.background),
            verticalArrangement = Arrangement.spacedBy(
                4.dp,
                alignment = Alignment.CenterVertically
            ),
            state = state,
        ) {
            val nameParts = getNameParts(stop.disassembledName, stop.name)
            val station = nameParts.station
            val platform = nameParts.platform
            item {
                Text(text = station, textAlign = TextAlign.Center)
            }
            if (platform != null) {
                item {
                    Text(text = platform, textAlign = TextAlign.Center)
                }
            }
            if (stop.productClasses.isNotEmpty()) {
                item {
                    CenterRow(
                        modifier = Modifier.padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(
                            space = 4.dp,
                            alignment = Alignment.CenterHorizontally
                        )
                    ) {
                        getTransportModes(stop.productClasses).filter { it != TransportMode.SCHOOL_BUS }
                            .forEach {
                                TransportIcon(mode = it)
                            }
                    }
                }
            }
            val location = GenericStopFinderLocation(
                id = stop.parent?.id ?: stop.id,
                name = stop.parent?.name ?: stop.name,
                transportModes = stop.productClasses
            )
            item {
                Chip(
                    enabled = model.originId != location.id,
                    modifier = chipModifier,
                    label = { Text(text = "Set origin") },
                    secondaryLabel = {
                        AutoscrollText(
                            text = GenericStopFinderLocation.shortName(model.originName),
                            route = model.route
                        )
                    },
                    colors = surfaceBg,
                    icon = {
                        Icon(
                            imageVector = LineStart,
                            contentDescription = "Origin",
                            modifier = iconModifier
                        )
                    },
                    onClick = { onSelect(true, location) }
                )
            }
            item {
                Chip(
                    enabled = model.destinationId != location.id,
                    modifier = chipModifier,
                    label = { Text(text = "Set destination") },
                    secondaryLabel = {
                        AutoscrollText(
                            text = GenericStopFinderLocation.shortName(model.destinationName),
                            route = model.route
                        )
                    },
                    colors = surfaceBg,
                    icon = {
                        Icon(
                            imageVector = LineEnd,
                            contentDescription = "Destination",
                            modifier = iconModifier
                        )
                    },
                    onClick = { onSelect(false, location) }
                )
            }
        }
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun StopDetailsPreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample())
    )
    val stop = getCentral()
    StopDetailsScreen(
        isPreview = true,
        stop = stop,
        state = rememberScalingLazyListState(),
        model = model,
        onSelect = { _, _ -> }
    )
}