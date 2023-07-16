package com.samleatherdale.tripwatch.wear.ui.activity.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.material.*
import androidx.wear.compose.material.dialog.Alert
import androidx.wear.compose.material.dialog.Dialog
import com.samleatherdale.tripwatch.common.icons.CompareArrowsVert
import com.samleatherdale.tripwatch.common.icons.LineEnd
import com.samleatherdale.tripwatch.common.icons.LineStart
import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.theme.Red500
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.ui.components.*
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.success
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen

@Composable
fun ManageTripsScreen(
    navController: NavHostController,
    state: ScalingLazyListState,
    model: SettingsViewModelInterface
) {
    TrackedScreen(name = "ManageTripsScreen")

    val iconModifier = Modifier.size(24.dp)
    val menuItemModifier = Modifier.fillMaxWidth()
    var staticItemCount = 0
    fun addStaticItem(label: String): String {
        staticItemCount++
        return label
    }

    var showDialog by remember { mutableStateOf(false) }
    var pendingClearTrip by remember { mutableStateOf(MockSettingsViewModel.NullTrip) }

    var scrollCount: Int by remember { mutableIntStateOf(0) }
    var scrollTo: Int by remember { mutableIntStateOf(0) }
    LaunchedEffect(scrollCount) {
        if (scrollCount > 0) {
            state.animateScrollToItem(scrollTo)
        }
    }

    val route = navController.currentDestination?.route ?: ""
    val itemOrigin = createSettingsMenuItem(
        navController = navController,
        R.string.label_origin,
        SettingsScreenRoute.Origin,
        LineStart
    )
    val itemDestination = createSettingsMenuItem(
        navController = navController,
        R.string.label_destination,
        SettingsScreenRoute.Destination,
        LineEnd
    )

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

        item(key = addStaticItem("settingsOrigin")) {
            SelectStopChip(
                modifier = menuItemModifier,
                stop = model.originStop,
                menuItem = itemOrigin,
                route = route
            )
        }
        item(key = addStaticItem("settingsDestination")) {
            SelectStopChip(
                modifier = menuItemModifier,
                stop = model.destinationStop,
                menuItem = itemDestination,
                route = route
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
                    scrollTo = staticItemCount
                },
                label = {
                    Text(text = "Save as trip")
                },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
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
                route = route,
                selected = selectedTripId == trip.getId(),
                onSelect = model::selectTrip,
                onDelete = { savedTrip ->
                    pendingClearTrip = savedTrip
                    showDialog = true
                }
            )
        }
    }
    Dialog(
        showDialog = showDialog,
        onDismissRequest = { showDialog = false },
    ) {
        ConfirmDeleteDialog(
            trip = pendingClearTrip,
            onClose = { delete ->
                showDialog = false
                if (delete) {
                    model.clearTrip(pendingClearTrip)
                }
            }
        )
    }
}


@Composable
private fun SelectStopChip(
    modifier: Modifier,
    stop: GenericStopFinderLocation,
    menuItem: SettingsMenuItem,
    route: String,
) {
    val transportMode = stop.getTransportMode()
    Chip(
        modifier = modifier,
        label = {
            ChevronLabel {
                Text(text = menuItem.name)
            }
        },
        secondaryLabel = {
            AutoscrollText(
                text = stop.shortName(),
                route = route
            )
        },
        onClick = menuItem.clickHandler,
        colors = ChipDefaults.chipColors(
            backgroundColor = transportMode?.color ?: MaterialTheme.colors.surface
        ),
        icon = {
            if (transportMode != null) {
                TransportIcon(mode = transportMode)
            } else {
                Icon(
                    imageVector = menuItem.icon,
                    contentDescription = menuItem.name,
                    modifier = iconModifier
                )
            }
        },
    )
}

@Composable
private fun SavedTripChip(
    trip: SavedTrip,
    selected: Boolean,
    route: String,
    onSelect: (trip: SavedTrip) -> Unit,
    onDelete: (trip: SavedTrip) -> Unit,
) {
    val iconModifier = Modifier
        .padding(end = 4.dp)
        .size(12.dp)
    SplitChip(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 12.dp, bottom = 6.dp, top = 6.dp, end = 0.dp),
        colors = ToggleChipDefaults.splitToggleChipColors(
            splitBackgroundOverlayColor = Red500
        ),
        icon = {
            RadioButton(
                modifier = Modifier.size(16.dp),
                selected = selected
            )
        },
        label = {
            CompositionLocalProvider(
                LocalTextStyle provides MaterialTheme.typography.caption2
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        modifier = iconModifier,
                        imageVector = LineStart,
                        contentDescription = "Origin",
                    )
                    AutoscrollText(text = trip.origin.shortName(), route = route)
                }
            }
        },
        secondaryLabel = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    modifier = iconModifier,
                    imageVector = LineEnd,
                    contentDescription = "Destination",
                )
                AutoscrollText(text = trip.destination.shortName(), route = route)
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
fun ConfirmDeleteDialog(
    trip: SavedTrip,
    onClose: (result: Boolean) -> Unit
) {
    Alert(
        contentPadding =
        PaddingValues(start = 10.dp, end = 10.dp, top = 32.dp, bottom = 32.dp),
        title = { Text(text = "Delete this trip?", textAlign = TextAlign.Center) },
        message = {
            Text(text = "${trip.origin.shortName()} to ${trip.destination.shortName()}")
        }
    ) {
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {

                Button(
                    onClick = { onClose(false) },
                    colors = ButtonDefaults.buttonColors(MaterialTheme.colors.error),
                ) {
                    Icon(imageVector = Icons.Filled.Close, contentDescription = "No")
                }
                Button(
                    onClick = { onClose(true) },
                    colors = ButtonDefaults.buttonColors(MaterialTheme.colors.success),
                ) {
                    Icon(imageVector = Icons.Filled.Check, contentDescription = "Yes")
                }
            }
        }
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
            SavedTripChip(
                trip = trip,
                selected = true,
                route = "",
                onSelect = {},
                onDelete = {}
            )
            SavedTripChip(
                trip = trip,
                selected = false,
                route = "",
                onSelect = {},
                onDelete = {}
            )
        }
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun ConfirmDeletePreview() {
    val trip = MockSettingsViewModel.SavedTrip
    AppTheme {
        ConfirmDeleteDialog(trip = trip, onClose = {})
    }
}