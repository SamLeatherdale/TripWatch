package com.samleatherdale.tripwatch.wear.ui.activity.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import androidx.navigation.NavHostController
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import androidx.wear.compose.material.dialog.Dialog
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.model.SavedTrip
import com.samleatherdale.tripwatch.common.model.StopSelectType
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.getSelectableModes
import com.samleatherdale.tripwatch.common.model.mocks.DocsFixtures
import com.samleatherdale.tripwatch.common.model.getSingleSelectedMode
import com.samleatherdale.tripwatch.common.model.mocks.mockSavedTrip
import com.samleatherdale.tripwatch.common.model.toggleModeSelection
import com.samleatherdale.tripwatch.common.myiconpack.Commute
import com.samleatherdale.tripwatch.common.myiconpack.CompareArrowsVert
import com.samleatherdale.tripwatch.common.theme.Red500
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.ui.util.stopLabelLower
import com.samleatherdale.tripwatch.wear.ui.components.*
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview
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
    val context = LocalContext.current
    val menuItemModifier = Modifier.fillMaxWidth()
    var listItemCount = 0
    fun addStaticItem(label: String): String {
        listItemCount++
        return label
    }

    var pendingClearTrip: SavedTrip? by remember { mutableStateOf(null) }
    var pendingClearStop: DeleteStopRequest? by remember { mutableStateOf(null) }
    var editingModesTarget: EditingModesTarget? by remember { mutableStateOf(null) }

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
            val isFinalDestination = stops.size > 1 && stopIdx == stops.lastIndex
            SelectStopChip(
                isDeletable = stops.size > 1,
                isFinalDestination = isFinalDestination,
                modifier = menuItemModifier,
                stop = stop,
                menuItem = SettingsMenuItem.create(
                    navController = navController,
                    name = currentTrip.getStopLabel(context, stopIdx),
                    screen = SettingsScreenRoute.SelectStop(
                        selectType = StopSelectType.EDIT_STOP,
                        stopIdx = stopIdx,
                        stopType = currentTrip.getStopType(
                            stopIdx
                        )
                    ),
                    icon = currentTrip.getStopIcon(stopIdx)
                ),
                onEditModes = {
                    editingModesTarget = EditingModesTarget(
                        tripId = currentTrip.getId(),
                        stopIdx = stopIdx,
                        stopId = stop.id,
                    )
                },
                onDelete = {
                    pendingClearStop = DeleteStopRequest(
                        stop = stop,
                        label = currentTrip.getStopLabel(context, stopIdx),
                        stopIdx = stopIdx,
                        stopType = currentTrip.getStopType(stopIdx)
                    )
                },
            )
        }
        item(key = addStaticItem("settingsAddStop")) {
            val newStopIdx = stops.lastIndex + 1
            Chip(
                modifier = menuItemModifier,
                label = { Text(text = stringResource(R.string.stop_details_add_stop)) },
                secondaryLabel = {
                    Text(text = currentTrip.getNewStopLabel(context, newStopIdx))
                },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.stop_details_add_stop),
                        modifier = iconModifier
                    )
                },
                onClick = {
                    navController.navigate(
                        SettingsScreenRoute.SelectStop(
                            selectType = StopSelectType.NEW_STOP,
                            stopIdx = stops.lastIndex,
                            stopType = currentTrip.getNewStopType(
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
                label = { Text(text = stringResource(R.string.manage_trips_reverse)) },
                icon = {
                    Icon(
                        imageVector = CompareArrowsVert,
                        contentDescription = stringResource(R.string.manage_trips_reverse),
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
                    Text(text = stringResource(R.string.manage_trips_save))
                },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = stringResource(R.string.cd_add_trip),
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
    Dialog(
        showDialog = editingModesTarget != null,
        onDismissRequest = { editingModesTarget = null },
    ) {
        editingModesTarget?.let { target ->
            val currentMatch = currentTrip.getId() == target.tripId
            val stop = if (currentMatch) {
                stops.getOrNull(target.stopIdx)?.takeIf { it.id == target.stopId }
            } else null
            if (stop != null) {
                StopModeSelectionDialog(
                    stop = stop,
                    onFetchModes = { model.fetchStopModes(stop.id) },
                    onModesFetched = { fetched ->
                        model.updateStopModes(
                            stopIdx = target.stopIdx,
                            modes = fetched,
                            expectedTripId = target.tripId,
                            expectedStopId = target.stopId,
                        )
                    },
                    onUpdateExcludedModes = { updated ->
                        model.updateStopExcludedModes(
                            stopIdx = target.stopIdx,
                            excludedModes = updated,
                            expectedTripId = target.tripId,
                            expectedStopId = target.stopId,
                        )
                    },
                    onDismiss = { editingModesTarget = null },
                )
            } else {
                LaunchedEffect(target) { editingModesTarget = null }
            }
        }
    }
}

private data class EditingModesTarget(
    val tripId: String,
    val stopIdx: Int,
    val stopId: String,
)

@Composable
private fun StopModeSelectionDialog(
    stop: GenericStopFinderLocation,
    onFetchModes: suspend () -> List<Int>?,
    onModesFetched: (List<Int>) -> Unit,
    onUpdateExcludedModes: (Set<String>?) -> Unit,
    onDismiss: () -> Unit,
) {
    val allSelectableModes = remember { getSelectableModes() }
    var fetchedModes by remember(stop.id) { mutableStateOf<List<Int>?>(null) }
    var fetchFailed by remember(stop.id) { mutableStateOf(false) }

    LaunchedEffect(stop.id, stop.modesFetched) {
        if (!stop.modesFetched && fetchedModes == null && !fetchFailed) {
            val fetched = onFetchModes()
            if (fetched != null) {
                fetchedModes = fetched
            } else {
                fetchFailed = true
            }
        }
    }

    val isLoading = !stop.modesFetched && fetchedModes == null && !fetchFailed
    val effectiveModes = when {
        stop.modesFetched && stop.transportModes.isNotEmpty() -> stop.transportModes
        fetchedModes != null -> fetchedModes!!
        else -> emptyList()
    }
    val availableModes = remember(effectiveModes, fetchFailed) {
        if (effectiveModes.isNotEmpty()) {
            allSelectableModes.filter {
                it == TransportMode.WALK || it.value in effectiveModes
            }
        } else {
            allSelectableModes
        }
    }

    fun applySelection(newExcluded: Set<String>?) {
        if (fetchedModes != null && !stop.modesFetched) {
            onModesFetched(fetchedModes!!)
        }
        onUpdateExcludedModes(newExcluded)
    }

    val listState = rememberScalingLazyListState()
    ModeSelectionScreen(
        state = listState,
        title = stringResource(R.string.manage_trips_departing_modes),
        availableModes = availableModes,
        excludedModes = stop.excludedModes,
        isLoading = isLoading,
        onSelectAny = {
            applySelection(emptySet())
        },
        onChange = { mode, nowChecked ->
            applySelection(
                toggleModeSelection(
                    currentExcluded = stop.excludedModes,
                    availableModes = availableModes,
                    mode = mode,
                    included = nowChecked,
                )
            )
        },
        onDone = onDismiss,
    )
}

private data class DeleteStopRequest(
    val stop: GenericStopFinderLocation,
    val label: String,
    val stopIdx: Int = 0,
    val stopType: com.samleatherdale.tripwatch.common.model.TripStopType =
        com.samleatherdale.tripwatch.common.model.TripStopType.ORIGIN
)


@Composable
private fun SelectStopChip(
    modifier: Modifier,
    stop: GenericStopFinderLocation,
    menuItem: SettingsMenuItem,
    isDeletable: Boolean,
    isFinalDestination: Boolean,
    onEditModes: () -> Unit,
    onDelete: () -> Unit
) {
    val color = stop.getColor() ?: MaterialTheme.colors.surface
    if (isFinalDestination) {
        SplitChip(
            modifier = modifier,
            label = {
                StopItemLabel(stop)
            },
            secondaryLabel = stop.simpleNameParts().second?.let {
                {
                    StopItemSecondaryLabel(
                        text = it,
                        strikethrough = !stop.isSupported()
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
            secondaryControl = if (isDeletable) {
                {
                    Icon(
                        modifier = Modifier.size(20.dp),
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.action_delete),
                        tint = Color.White
                    )
                }
            } else null
        )
        return
    }

    val allSelectableModes = remember { getSelectableModes() }
    val availableModes = remember(stop.modesFetched, stop.transportModes) {
        if (stop.modesFetched && stop.transportModes.isNotEmpty()) {
            allSelectableModes.filter {
                it == TransportMode.WALK || it.value in stop.transportModes
            }
        } else {
            allSelectableModes
        }
    }
    val singleSelectedMode = remember(stop.excludedModes, availableModes) {
        getSingleSelectedMode(stop.excludedModes, availableModes)
    }

    // Single unified 3-split chip matching SplitChipDefaults exactly:
    // [32dp grey tappable mode handle | stop label | 32dp delete handle]
    val clipShape = MaterialTheme.shapes.small
    val handleWidth = SplitChipDefaults.secondaryWidth
    Row(
        modifier = modifier
            .height(SplitChipDefaults.height)
            .clip(clipShape),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(handleWidth)
                .fillMaxHeight()
                .background(MaterialTheme.colors.surface)
                .clickable(onClick = onEditModes),
            contentAlignment = Alignment.Center,
        ) {
            if (singleSelectedMode != null) {
                TransportIcon(mode = singleSelectedMode)
            } else {
                Icon(
                    imageVector = Commute,
                    contentDescription = stringResource(R.string.manage_trips_departing_modes),
                    modifier = Modifier.size(18.dp),
                    tint = Color.White,
                )
            }
        }
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(Color.Black.copy(alpha = 0.25f))
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(color)
                .clickable(onClick = menuItem.clickHandler)
                .padding(start = 8.dp, end = SplitChipDefaults.secondaryControlSpacing, top = 6.dp, bottom = 6.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Column(verticalArrangement = Arrangement.Center) {
                CompositionLocalProvider(
                    LocalContentColor provides contentColorFor(color),
                    LocalTextStyle provides MaterialTheme.typography.button,
                ) {
                    StopItemLabel(stop)
                }
                stop.simpleNameParts().second?.let {
                    CompositionLocalProvider(
                        LocalContentColor provides contentColorFor(color),
                        LocalTextStyle provides MaterialTheme.typography.caption2,
                    ) {
                        StopItemSecondaryLabel(
                            text = it,
                            strikethrough = !stop.isSupported()
                        )
                    }
                }
            }
        }
        if (isDeletable) {
            Box(
                modifier = Modifier
                    .width(handleWidth)
                    .fillMaxHeight()
                    .background(MaterialTheme.colors.error)
                    .clickable(onClick = onDelete),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    modifier = Modifier.size(20.dp),
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.action_delete),
                    tint = Color.White
                )
            }
        }
    }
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
                    trip.stops.forEachIndexed { stopIdx, stop ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                modifier = iconModifier,
                                imageVector = trip.getStopIcon(stopIdx),
                                contentDescription = stringResource(R.string.cd_stop),
                            )
                            AutoscrollText(
                                text = stop.shortName(),
                                textDecoration = TextDecoration.LineThrough.takeUnless { stop.isSupported() }
                            )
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
        secondaryControl = {
            Icon(
                modifier = Modifier.size(20.dp),
                imageVector = Icons.Default.Delete, contentDescription = stringResource(R.string.action_delete)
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
        title = { Text(text = stringResource(R.string.manage_trips_delete_trip), textAlign = TextAlign.Center) },
        message = {
            Text(
                text = trip.toLabel(LocalContext.current), textAlign = TextAlign.Center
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
            text = stringResource(
                R.string.manage_trips_delete_stop,
                LocalContext.current.stopLabelLower(item.stopType, item.stopIdx)
            ),
            textAlign = TextAlign.Center
        )
    }, message = {
        Text(
            text = item.stop.shortName(),
            textAlign = TextAlign.Center
        )
    }, onClose = onClose)
}

@WearPreview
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
                            id = "123456",
                            name = "M2 Motorway, Cropley Dr, Baulkham Hills",
                            transportModes = listOf(TransportMode.BUS.value)
                        ),
                        GenericStopFinderLocation(
                            id = "789012",
                            name = "The Crescent at M2 Motorway, Seven Hills",
                            transportModes = listOf(TransportMode.BUS.value)
                        ), GenericStopFinderLocation(
                            id = "12345",
                            name = "Wynyard Station, Carrington St, Sydney",
                            transportModes = listOf(TransportMode.BUS.value)
                        )
                    ),
                ),
            ),
        )
    }
}

@WearPreview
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

@WearPreview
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

@WearPreview
@Composable
private fun ConfirmDeleteTripPreview() {
    val trip = MockSettingsViewModel.SavedTrip
    AppTheme {
        ConfirmDeleteTripDialog(trip = trip, onClose = {})
    }
}

@WearPreview
@Composable
private fun ConfirmDeleteStopPreview() {
    AppTheme {
        ConfirmDeleteStopDialog(
            item = DeleteStopRequest(
                stop = mockSavedTrip.origin,
                label = mockSavedTrip.getStopLabel(LocalContext.current, 0),
                stopIdx = 0,
                stopType = mockSavedTrip.getStopType(0)
            ), onClose = {})
    }
}

@WearPreview
@Composable
private fun StopModeSelectionDialogPreview() {
    AppTheme {
        StopModeSelectionDialog(
            stop = DocsFixtures.stopChatswood,
            onFetchModes = { null },
            onModesFetched = {},
            onUpdateExcludedModes = {},
            onDismiss = {},
        )
    }
}
