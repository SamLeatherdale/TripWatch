package com.samleatherdale.tripwatch.wear.ui.activity.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import androidx.navigation.NavHostController
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import androidx.wear.compose.material.dialog.Dialog
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.samleatherdale.tripwatch.common.icons.CompareArrowsVert
import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.model.SavedTrip
import com.samleatherdale.tripwatch.common.model.StopSelectType
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.mocks.mockSavedTrip
import com.samleatherdale.tripwatch.common.theme.Red500
import com.samleatherdale.tripwatch.common.util.firstToLower
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.ui.components.*
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen

private val iconModifier = Modifier.size(24.dp)

@Composable
fun ManageTripsScreen(
    navController: NavHostController,
    state: ScalingLazyListState,
    model: SettingsViewModelInterface
) {
    TrackedScreen(name = "ManageTripsScreen")

    val currentTrip = model.currentTrip
    val stops = currentTrip.stops
    val menuItemModifier = Modifier.fillMaxWidth()
    var listItemCount = 0
    fun addStaticItem(label: String): String {
        listItemCount++
        return label
    }

    var pendingClearTrip: SavedTrip? by remember { mutableStateOf(null) }
    var pendingClearStop: DeleteStopRequest? by remember { mutableStateOf(null) }

    var scrollCount: Int by remember { mutableIntStateOf(0) }
    var scrollTo: Int by remember { mutableIntStateOf(0) }
    LaunchedEffect(scrollCount) {
        if (scrollCount > 0) {
            state.animateScrollToItem(scrollTo)
        }
    }

    ScalingLazyColumnWithRotary(
        modifier = Modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colors.background),
        verticalArrangement = Arrangement.spacedBy(4.dp, alignment = Alignment.CenterVertically),
        state = state,
    ) {
        item(key = addStaticItem("labelManageTrips")) {
            Text(text = stringResource(R.string.label_manage_trips))
        }
        listItemCount += stops.size
        items(stops.size) { stopIdx ->
            val stop = stops[stopIdx]
            SelectStopChip(
                isDeletable = stops.size > 1,
                modifier = menuItemModifier,
                stop = stop,
                menuItem = SettingsMenuItem.create(
                    navController = navController,
                    name = currentTrip.getStopLabel(stopIdx),
                    route = SettingsScreenRoute.SelectStop.buildRoute(
                        StopSelectType.EDIT_STOP,
                        stopIdx,
                        currentTrip.getStopType(
                            stopIdx
                        )
                    ),
                    icon = currentTrip.getStopIcon(stopIdx)
                ),
                onDelete = {
                    pendingClearStop = DeleteStopRequest(
                        stop = stop,
                        label = currentTrip.getStopLabel(stopIdx),
                        stopIdx = stopIdx
                    )
                },
            )
        }
        item(key = addStaticItem("settingsAddStop")) {
            val newStopIdx = stops.lastIndex + 1
            Chip(
                modifier = menuItemModifier,
                label = { Text(text = "Add stop") },
                secondaryLabel = {
                    Text(text = currentTrip.getNewStopLabel(newStopIdx))
                },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add stop",
                        modifier = iconModifier
                    )
                },
                onClick = {
                    navController.navigate(
                        SettingsScreenRoute.SelectStop.buildRoute(
                            StopSelectType.NEW_STOP,
                            stops.lastIndex,
                            currentTrip.getNewStopType(
                                newStopIdx
                            )
                        )
                    )
                }
            )
        }
        item(key = addStaticItem("buttonReverseTrip")) {
            Chip(
                modifier = menuItemModifier,
                label = { Text(text = "Reverse trip") },
                icon = {
                    Icon(
                        imageVector = CompareArrowsVert,
                        contentDescription = "Reverse trip",
                        modifier = iconModifier
                    )
                },
                onClick = {
                    model.reverseTrip()
                }
            )
        }
        item(key = addStaticItem("divider")) {
            HorizontalDivider()
        }
        item(key = addStaticItem("buttonAddTrip")) {
            Chip(
                modifier = menuItemModifier,
                onClick = {
                    model.addTrip()
                    scrollCount++
                    scrollTo = listItemCount + model.savedTrips.indexOfFirst {
                        it.getId() == currentTrip.getId()
                    }
                },
                label = {
                    Text(text = "Save as trip")
                },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Add Trip",
                        modifier = iconModifier
                    )
                }
            )
        }
        items(model.savedTrips.size) {
            val trip = model.savedTrips[it]
            val selectedTripId = model.getSelectedTripId()
            SavedTripChip(
                trip = trip,
                selected = selectedTripId == trip.getId(),
                onSelect = model::selectTrip,
                onDelete = { savedTrip ->
                    pendingClearTrip = savedTrip
                }
            )
        }
    }
    Dialog(
        showDialog = pendingClearTrip != null,
        onDismissRequest = { pendingClearTrip = null },
    ) {
        pendingClearTrip?.let {
            ConfirmDeleteTripDialog(
                trip = it,
                onClose = { delete ->
                    pendingClearTrip = null
                    if (delete) {
                        model.clearTrip(it)
                    }
                }
            )
        }
    }
    Dialog(
        showDialog = pendingClearStop != null,
        onDismissRequest = { pendingClearStop = null },
    ) {
        pendingClearStop?.let {
            ConfirmDeleteStopDialog(
                item = it,
                onClose = { delete ->
                    pendingClearStop = null
                    if (delete) {
                        model.deleteStop(it.stopIdx)
                    }
                }
            )
        }
    }
}

private data class DeleteStopRequest(
    val stop: GenericStopFinderLocation,
    val label: String,
    val stopIdx: Int = 0
)


@Composable
private fun SelectStopChip(
    modifier: Modifier,
    stop: GenericStopFinderLocation,
    menuItem: SettingsMenuItem,
    isDeletable: Boolean,
    onDelete: () -> Unit
) {
    val transportMode = stop.getTransportMode()
    val color = transportMode?.color ?: MaterialTheme.colors.surface
    SplitChip(
        modifier = modifier,
        label = {
            StopItemLabel(stop)
        },
        secondaryLabel = stop.simpleNameParts().second?.let {
            {
                StopItemSecondaryLabel(
                    text = it,
                )
            }
        },
        onClick = menuItem.clickHandler,
        colors = ToggleChipDefaults.splitToggleChipColors(
            backgroundColor = color,
            contentColor = contentColorFor(color),
            splitBackgroundOverlayColor = MaterialTheme.colors.error
        ),
        icon = {
            Icon(
                imageVector = menuItem.icon,
                contentDescription = menuItem.name,
                modifier = iconModifier
            )
        },
        onClickSecondary = {
            if (isDeletable) {
                onDelete()
            }
        },
        secondaryWidth = if (isDeletable) SplitChipDefaults.secondaryWidth else 0.dp,
        secondaryControl = {
            if (isDeletable) {
                Icon(
                    modifier = Modifier.size(20.dp),
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color.White
                )
            }
        }
    )
}

@Composable
private fun SavedTripChip(
    trip: SavedTrip,
    selected: Boolean,
    onSelect: (trip: SavedTrip) -> Unit,
    onDelete: (trip: SavedTrip) -> Unit,
) {
    val iconModifier = Modifier
        .padding(end = 4.dp)
        .size(12.dp)
    SplitChip(
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .height(SplitChipDefaults.height / 2 + (trip.stops.size) * 14.dp),
        contentPadding = PaddingValues(start = 12.dp, bottom = 6.dp, top = 6.dp, end = 0.dp),
        colors = ToggleChipDefaults.splitToggleChipColors(
            splitBackgroundOverlayColor = Red500
        ),
        icon = {
            RadioButton(
                modifier = Modifier.size(12.dp),
                selected = selected
            )
        },
        label = {
            CompositionLocalProvider(
                LocalTextStyle provides MaterialTheme.typography.caption2
            ) {
                Column {
                    trip.stops.mapIndexed { stopIdx, it ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                modifier = iconModifier,
                                imageVector = trip.getStopIcon(stopIdx),
                                contentDescription = "Stop",
                            )
                            AutoscrollText(text = it.shortName())
                        }
                    }
                }
            }
        },
        onClick = {
            onSelect(trip)
        },
        onClickSecondary = {
            onDelete(trip)
        },
        secondaryWidth = SplitChipDefaults.secondaryWidth,
        secondaryControl = {
            Icon(
                modifier = Modifier.size(20.dp),
                imageVector = Icons.Default.Delete, contentDescription = "Delete"
            )
        }
    )
}

@Composable
private fun ConfirmDeleteTripDialog(
    trip: SavedTrip,
    onClose: (result: Boolean) -> Unit
) {
    ConfirmationDialog(
        title = { Text(text = "Delete this trip?", textAlign = TextAlign.Center) },
        message = {
            Text(
                text = trip.toLabel(), textAlign = TextAlign.Center
            )
        },
        onClose = onClose
    )
}

@Composable
private fun ConfirmDeleteStopDialog(
    item: DeleteStopRequest,
    onClose: (result: Boolean) -> Unit
) {
    ConfirmationDialog(title = {
        Text(
            text = "Delete ${item.label.firstToLower()}?",
            textAlign = TextAlign.Center
        )
    }, message = {
        Text(
            text = item.stop.shortName(),
            textAlign = TextAlign.Center
        )
    }, onClose = onClose)
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun ManageTripsPreview() {
    AppTheme {
        ManageTripsScreen(
            navController = rememberSwipeDismissableNavController(),
            state = rememberScalingLazyListState(),
            model = MockSettingsViewModel(
                currentTrip = SavedTrip(
                    stops = listOf(
                        GenericStopFinderLocation(
                            id = "",
                            name = "M2 Motorway, Cropley Dr, Baulkham Hills",
                            transportModes = listOf(TransportMode.BUS.value)
                        ),
                        GenericStopFinderLocation(
                            id = "",
                            name = "The Crescent at M2 Motorway, Seven Hills",
                            transportModes = listOf(TransportMode.BUS.value)
                        ), GenericStopFinderLocation(
                            id = "",
                            name = "Wynyard Station, Carrington St, Sydney",
                            transportModes = listOf(TransportMode.BUS.value)
                        )
                    ),
                ),
            ),
        )
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND)
@Composable
private fun PreviewSavedTripChip() {
    val trip = MockSettingsViewModel.SavedTrip
    AppTheme {
        CenterColumn(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (i in 1..3) {
                SavedTripChip(
                    trip = SavedTrip(
                        stops = List(i) { trip.stops.first() }
                    ),
                    selected = false,
                    onSelect = {},
                    onDelete = {}
                )
            }
        }
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND)
@Composable
private fun PreviewSavedTripChipBig() {
    val trip = MockSettingsViewModel.SavedTrip
    AppTheme {
        CenterColumn(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (i in 4..5) {
                SavedTripChip(
                    trip = SavedTrip(
                        stops = List(i) { trip.stops.first() }
                    ),
                    selected = false,
                    onSelect = {},
                    onDelete = {}
                )
            }
        }
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun ConfirmDeleteTripPreview() {
    val trip = MockSettingsViewModel.SavedTrip
    AppTheme {
        ConfirmDeleteTripDialog(trip = trip, onClose = {})
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun ConfirmDeleteStopPreview() {
    AppTheme {
        ConfirmDeleteStopDialog(
            item = DeleteStopRequest(
                stop = mockSavedTrip.origin,
                label = mockSavedTrip.getStopLabel(0),
                stopIdx = 0
            ), onClose = {})
    }
}