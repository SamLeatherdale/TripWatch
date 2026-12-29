package com.samleatherdale.tripwatch.phone.ui.activity.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.samleatherdale.tripwatch.phone.R
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.model.SavedTrip
import com.samleatherdale.tripwatch.common.model.ScheduledTripSettings
import com.samleatherdale.tripwatch.common.model.StopSelectType
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.getSelectableModes
import com.samleatherdale.tripwatch.common.model.getSingleSelectedMode
import com.samleatherdale.tripwatch.common.model.mocks.DocsFixtures
import com.samleatherdale.tripwatch.common.model.mocks.mockPayload
import com.samleatherdale.tripwatch.common.model.toggleModeSelection
import com.samleatherdale.tripwatch.common.myiconpack.Commute
import com.samleatherdale.tripwatch.common.myiconpack.CompareArrowsVert
import com.samleatherdale.tripwatch.common.myiconpack.Download
import com.samleatherdale.tripwatch.common.myiconpack.WatchOff
import com.samleatherdale.tripwatch.phone.ui.TrackedScreen
import com.samleatherdale.tripwatch.phone.ui.components.*
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme
import com.samleatherdale.tripwatch.phone.ui.theme.onSuccess
import com.samleatherdale.tripwatch.phone.ui.theme.previewDevice
import com.samleatherdale.tripwatch.phone.ui.theme.success

private val buttonIconModifier = Modifier.size(24.dp)
private val filledIconButtonModifier = Modifier.size(40.dp)
private val overflowMenuButtonModifier = Modifier.size(48.dp)

private fun contrastContentColor(background: Color): Color {
    val luminance = background.luminance()
    val contrastWithBlack = (luminance + 0.05f) / 0.05f
    val contrastWithWhite = 1.05f / (luminance + 0.05f)
    return if (contrastWithWhite > contrastWithBlack) Color.White else Color.Black
}

@Composable
fun PhoneManageTripScreen(
    model: PhoneSettingsModelInterface,
    onEditStop: (route: PhoneRoute) -> Unit,
    onImport: () -> Unit,
    initialExpandedModeStopIdx: Int? = null,
) {
    TrackedScreen(name = "ManageTripScreen")

    var tripDeleteRequest: TripDeleteRequest? by remember { mutableStateOf(null) }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .then(screenPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            StatusBar(model = model, onImport = onImport)
        }
        item {
            Text(
                text = stringResource(R.string.manage_trips_title),
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.headlineMedium,
            )
        }
        val payload = model.payload
        if (payload == null) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 1.dp
                    )
                    Text(stringResource(R.string.manage_trips_loading))
                }
            }
            return@LazyColumn
        }
        item {
            TripCard(
                model = model,
                trip = payload.currentTrip,
                tripId = null,
                selected = false,
                title = stringResource(R.string.manage_trips_current),
                onEditStop = onEditStop,
                onDelete = {
                    tripDeleteRequest = it
                },
                initialExpandedModeStopIdx = initialExpandedModeStopIdx,
            )
        }
        item {
            ScheduleTripCard(
                schedule = payload.scheduledTrip,
                onChange = {
                    model.updateScheduleSettings(it)
                }
            )
        }
        item {
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp, bottom = 8.dp),
            )
        }
        item {
            CompositionLocalProvider(
                LocalTextStyle provides MaterialTheme.typography.headlineSmall
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        modifier = buttonIconModifier,
                        imageVector = Icons.Default.Star,
                        contentDescription = stringResource(R.string.cd_star)
                    )
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = stringResource(R.string.manage_trips_saved),
                    )
                }
            }
        }
        if (payload.savedTrips.isEmpty()) {
            item {
                Card {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        text = stringResource(R.string.manage_trips_empty),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        items(payload.savedTrips.size) { index ->
            val trip = payload.savedTrips[index]
            val tripNumber = index + 1
            TripCard(
                model = model,
                trip = trip,
                tripId = trip.getId(),
                selected = payload.currentTrip.getId() == trip.getId(),
                title = stringResource(R.string.manage_trips_trip_hash, tripNumber),
                titleDescription = stringResource(R.string.manage_trips_trip_index, tripNumber),
                onEditStop = onEditStop,
                onDelete = { request ->
                    tripDeleteRequest = request
                }
            )
        }
    }
    tripDeleteRequest?.let {
        ConfirmDeleteDialog(
            request = it
        ) { confirm ->
            tripDeleteRequest = null
            if (confirm) {
                when (it) {
                    is TripDeleteRequest.Trip -> model.deleteTrip(it.trip)
                    is TripDeleteRequest.Stop ->
                        model.updateTrip(
                            it.trip.removeStop(it.stopIdx),
                            it.tripId
                        )
                }
            }
        }
    }
}

@Composable
private fun StatusBar(
    model: PhoneSettingsModelInterface,
    onImport: () -> Unit,
) {
    var showHeaderMenu by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(R.string.manage_trips_status_label),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (model.syncsInProgress > 0) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 1.dp
                )
                Text(
                    text = stringResource(R.string.manage_trips_status_syncing),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            } else {
                Icon(imageVector = Icons.Default.Check, contentDescription = stringResource(R.string.cd_synced))
                Text(
                    text = stringResource(R.string.manage_trips_status_up_to_date),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Box {
            IconButton(
                onClick = { showHeaderMenu = true },
                modifier = overflowMenuButtonModifier,
            ) {
                Icon(
                    modifier = buttonIconModifier,
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = stringResource(R.string.cd_more_options),
                )
            }
            DropdownMenu(
                expanded = showHeaderMenu,
                onDismissRequest = { showHeaderMenu = false },
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.manage_trips_import)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Download,
                            contentDescription = null,
                            modifier = buttonIconModifier,
                        )
                    },
                    onClick = {
                        showHeaderMenu = false
                        onImport()
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.manage_trips_disconnect)) },
                    leadingIcon = {
                        Icon(
                            imageVector = WatchOff,
                            contentDescription = null,
                            modifier = buttonIconModifier,
                        )
                    },
                    onClick = {
                        showHeaderMenu = false
                        model.setConnectedState(ConnectedState.Initial)
                    },
                )
            }
        }
    }
}

@Composable
private fun TripCard(
    model: PhoneSettingsModelInterface,
    trip: SavedTrip,
    tripId: String?,
    selected: Boolean,
    title: String,
    titleDescription: String? = null,
    onEditStop: (route: PhoneRoute) -> Unit,
    onDelete: (request: TripDeleteRequest) -> Unit,
    initialExpandedModeStopIdx: Int? = null,
) {
    val isCurrentTrip = tripId == null
    Card {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    modifier = if (isCurrentTrip) {
                        Modifier.weight(1f)
                    } else {
                        Modifier.semantics {
                            contentDescription = titleDescription ?: title
                        }
                    },
                    style = MaterialTheme.typography.titleLarge.takeIf {
                        isCurrentTrip
                    } ?: LocalTextStyle.current,
                    maxLines = if (isCurrentTrip) Int.MAX_VALUE else 1,
                    overflow = if (isCurrentTrip) TextOverflow.Clip else TextOverflow.Ellipsis,
                )
                if (isCurrentTrip) {
                    ButtonRow {
                        FilledIconButton(
                            modifier = filledIconButtonModifier,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                success,
                                onSuccess
                            ),
                            onClick = { model.addTrip(trip) })
                        {
                            Icon(
                                modifier = buttonIconModifier,
                                imageVector = Icons.Default.Star,
                                contentDescription = stringResource(R.string.cd_save)
                            )
                        }
                        FilledIconButton(
                            modifier = filledIconButtonModifier,
                            onClick = { model.updateTrip(trip.reverseStops(), tripId) },
                        ) {
                            Icon(
                                modifier = buttonIconModifier,
                                imageVector = CompareArrowsVert, contentDescription = stringResource(R.string.cd_reverse_trip)
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.End),
                    ) {
                        ElevatedFilterChip(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .padding(end = 6.dp),
                            selected = selected,
                            onClick = { model.selectTrip(trip) },
                            label = {
                                Text(
                                    text = stringResource(
                                        if (selected) R.string.manage_trips_selected
                                        else R.string.manage_trips_select_trip
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            leadingIcon = if (selected) {
                                {
                                    Icon(
                                        modifier = buttonIconModifier,
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null
                                    )
                                }
                            } else null
                        )
                        DeleteButton(modifier = filledIconButtonModifier) {
                            onDelete(TripDeleteRequest.Trip(trip))
                        }
                        FilledIconButton(
                            modifier = filledIconButtonModifier,
                            onClick = { model.updateTrip(trip.reverseStops(), tripId) },
                        ) {
                            Icon(
                                modifier = buttonIconModifier,
                                imageVector = CompareArrowsVert, contentDescription = stringResource(R.string.cd_reverse_trip)
                            )
                        }
                    }
                }
            }
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                trip.stops.forEachIndexed { stopIdx, stop ->
                    val isFinalDestination = trip.stops.size > 1 && stopIdx == trip.stops.lastIndex
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        val color = stop.getColor()
                        if (isFinalDestination) {
                            Box(
                                modifier = Modifier.size(48.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    modifier = Modifier.size(20.dp),
                                    imageVector = trip.getStopIcon(stopIdx),
                                    contentDescription = stop.name,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else {
                            var showModeMenu by remember(tripId, stopIdx) {
                                mutableStateOf(initialExpandedModeStopIdx == stopIdx)
                            }
                            var pendingExcludedModes by remember(tripId, stopIdx, stop.id) {
                                mutableStateOf(stop.excludedModes)
                            }
                            var awaitingEcho by remember(tripId, stopIdx, stop.id) {
                                mutableStateOf(false)
                            }
                            LaunchedEffect(stop.excludedModes) {
                                if (!awaitingEcho || stop.excludedModes == pendingExcludedModes) {
                                    awaitingEcho = false
                                    pendingExcludedModes = stop.excludedModes
                                }
                            }
                            var fetchedModes by remember(tripId, stopIdx, stop.id) {
                                mutableStateOf<List<Int>?>(null)
                            }
                            var fetchFailed by remember(tripId, stopIdx, stop.id) { mutableStateOf(false) }
                            val allSelectableModes = remember { getSelectableModes() }

                            LaunchedEffect(showModeMenu, stop.id, stop.modesFetched) {
                                if (showModeMenu && !stop.modesFetched && fetchedModes == null && !fetchFailed) {
                                    val fetched = model.fetchStopModes(stop.id)
                                    if (fetched != null) {
                                        fetchedModes = fetched
                                    } else {
                                        fetchFailed = true
                                    }
                                }
                            }

                            val isLoadingModes = showModeMenu && !stop.modesFetched && fetchedModes == null && !fetchFailed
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

                            val singleSelectedMode = remember(pendingExcludedModes, availableModes) {
                                getSingleSelectedMode(pendingExcludedModes, availableModes)
                            }
                            val modeButtonColor = singleSelectedMode?.color
                                ?: MaterialTheme.colorScheme.outlineVariant
                            val modeContentColor = singleSelectedMode?.color?.let(::contrastContentColor)
                                ?: MaterialTheme.colorScheme.onSurface

                            fun persistStopUpdate(newExcludedModes: Set<String>?) {
                                pendingExcludedModes = newExcludedModes
                                awaitingEcho = true
                                val updatedStop = if (fetchedModes != null && !stop.modesFetched) {
                                    stop.copy(
                                        excludedModes = newExcludedModes,
                                        transportModes = fetchedModes!!,
                                        modesFetched = true,
                                    )
                                } else {
                                    stop.copy(excludedModes = newExcludedModes)
                                }
                                model.updateTrip(
                                    trip.applyStopUpdate(StopSelectType.EDIT_STOP, stopIdx, updatedStop),
                                    tripId,
                                )
                            }

                            Box {
                                FilledIconButton(
                                    onClick = { showModeMenu = true },
                                    colors = IconButtonDefaults.filledIconButtonColors(
                                        containerColor = modeButtonColor,
                                        contentColor = modeContentColor,
                                    ),
                                ) {
                                    if (singleSelectedMode != null) {
                                        TransportIcon(singleSelectedMode)
                                    } else {
                                        Icon(
                                            imageVector = Commute,
                                            contentDescription = stringResource(R.string.cd_select_departing_modes),
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                                ModeSelectionDropdown(
                                    expanded = showModeMenu,
                                    onDismissRequest = { showModeMenu = false },
                                    availableModes = availableModes,
                                    excludedModes = pendingExcludedModes,
                                    isLoading = isLoadingModes,
                                    onSelectAny = { persistStopUpdate(emptySet()) },
                                    onToggleMode = { mode, included ->
                                        persistStopUpdate(
                                            toggleModeSelection(
                                                currentExcluded = pendingExcludedModes,
                                                availableModes = availableModes,
                                                mode = mode,
                                                included = included,
                                            )
                                        )
                                    },
                                )
                            }
                        }

                        AlignButton(
                            onClick = {
                                onEditStop(
                                    PhoneRoute.SelectStop(
                                        stopType = StopSelectType.EDIT_STOP,
                                        stopIdx = stopIdx,
                                        tripId = tripId
                                    )
                                )
                            },
                            modifier = Modifier.weight(1f, true),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = color ?: MaterialTheme.colorScheme.primaryContainer,
                                contentColor = color?.let(::contrastContentColor)
                                    ?: MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            CenterRow(
                                modifier = Modifier.padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    stop.shortName(),
                                    textDecoration = TextDecoration.LineThrough.takeUnless { stop.isSupported() })
                            }
                        }
                        StopOverflowMenu(
                            canDelete = trip.stops.size > 1,
                            onAddStop = {
                                onEditStop(
                                    PhoneRoute.SelectStop(
                                        stopType = StopSelectType.NEW_STOP,
                                        stopIdx = stopIdx,
                                        tripId = tripId
                                    )
                                )
                            },
                            onDeleteStop = {
                                onDelete(
                                    TripDeleteRequest.Stop(
                                        trip,
                                        tripId,
                                        stopIdx,
                                        stop
                                    )
                                )
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StopOverflowMenu(
    canDelete: Boolean,
    onAddStop: () -> Unit,
    onDeleteStop: () -> Unit,
    initiallyExpanded: Boolean = false,
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }

    Box(modifier = Modifier.padding(start = 8.dp)) {
        FilledIconButton(onClick = { expanded = true }) {
            Icon(
                modifier = buttonIconModifier,
                imageVector = Icons.Default.MoreVert,
                contentDescription = stringResource(R.string.cd_stop_options),
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.manage_trips_add_stop)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                    )
                },
                onClick = {
                    expanded = false
                    onAddStop()
                },
            )
            if (canDelete) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.manage_trips_delete_stop)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                        )
                    },
                    onClick = {
                        expanded = false
                        onDeleteStop()
                    },
                )
            }
        }
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun ConnectedPreview() {
    val wrappingTrip = SavedTrip(
        stops = listOf(
            GenericStopFinderLocation(
                id = "blacktown-westpoint",
                name = "Blacktown, Westpoint Shopping Centre",
                transportModes = listOf(TransportMode.BUS.value),
            ),
            GenericStopFinderLocation(
                id = "toongabbie-portico",
                name = "Toongabbie, Portico Parade Medical Centre",
                transportModes = listOf(TransportMode.BUS.value),
            ),
        )
    )
    TripWatchTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            PhoneManageTripScreen(
                model = MockPhoneSettingsModel(
                    wearableConnected = ConnectedState.Connected(),
                payload = mockPayload.copy(
                    currentTrip = wrappingTrip,
                    scheduledTrip = ScheduledTripSettings(),
                ),
                ),
                onEditStop = {},
                onImport = {}
            )
        }
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun StopMenuPreview() {
    TripWatchTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
            ) {
                Card {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Blacktown, Westpoint",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        StopOverflowMenu(
                            canDelete = true,
                            onAddStop = {},
                            onDeleteStop = {},
                            initiallyExpanded = true,
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun EmptyPreview() {
    TripWatchTheme(darkTheme = true) {
        PhoneManageTripScreen(
            model = MockPhoneSettingsModel(
                wearableConnected = ConnectedState.Connected(),
                payload = mockPayload.copy(
                    savedTrips = emptyList()
                )
            ),
            onEditStop = {},
            onImport = {}
        )
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun SyncingPreview() {
    TripWatchTheme(darkTheme = true) {
        PhoneManageTripScreen(
            model = MockPhoneSettingsModel(
                payload = null,
                wearableConnected = ConnectedState.Connected(),
                syncsInProgress = 1
            ),
            onEditStop = {},
            onImport = {}
        )
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun ModesExpandedWithSchedulePreview() {
    TripWatchTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            PhoneManageTripScreen(
                model = MockPhoneSettingsModel(
                    wearableConnected = ConnectedState.Connected(),
                    payload = DocsFixtures.phonePayload,
                ),
                onEditStop = {},
                onImport = {},
                initialExpandedModeStopIdx = 0,
            )
        }
    }
}
