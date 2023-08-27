package com.samleatherdale.tripwatch.phone.ui.activity.main

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.common.icons.*
import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.model.SavedTrip
import com.samleatherdale.tripwatch.common.model.StopSelectType
import com.samleatherdale.tripwatch.common.model.getTransportMode
import com.samleatherdale.tripwatch.common.model.mocks.mockPayload
import com.samleatherdale.tripwatch.phone.ui.components.AlignButton
import com.samleatherdale.tripwatch.phone.ui.components.CenterRow
import com.samleatherdale.tripwatch.phone.ui.components.TransportIcon
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme
import com.samleatherdale.tripwatch.phone.ui.theme.onSuccess
import com.samleatherdale.tripwatch.phone.ui.theme.previewDevice
import com.samleatherdale.tripwatch.phone.ui.theme.success

private val buttonIconModifier = Modifier.size(24.dp)

@Composable
fun PhoneManageTripScreen(
    model: PhoneSettingsModelInterface,
    wearableName: String,
    onEditStop: (route: String) -> Unit
) {
    var tripDeleteRequest: TripDeleteRequest? by remember { mutableStateOf(null) }
    LazyColumn(
        modifier = Modifier.padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            StatusBar(model = model)
        }
        item {
            CompositionLocalProvider(
                LocalTextStyle provides MaterialTheme.typography.headlineMedium
            ) {
                Text(text = "$wearableName settings")
            }
        }
        item {
            TripCard(
                model = model,
                trip = model.payload.currentTrip,
                tripId = null,
                selected = false,
                title = "Current trip",
                onEditStop = onEditStop,
                onDelete = {
                    tripDeleteRequest = it
                }
            )
        }
        item {
            CompositionLocalProvider(
                LocalTextStyle provides MaterialTheme.typography.headlineSmall
            ) {
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = "Saved trips",
                    textAlign = TextAlign.Center
                )
            }
        }
        items(model.payload.savedTrips.size) { index ->
            val trip = model.payload.savedTrips[index]
            TripCard(
                model = model,
                trip = trip,
                tripId = trip.getId(),
                selected = model.payload.currentTrip.getId() == trip.getId(),
                title = "Saved trip #${index + 1}",
                onEditStop = onEditStop,
                onDelete = { request ->
                    tripDeleteRequest = request
                }
            )
        }
    }
    tripDeleteRequest?.let {
        ConfirmDeleteDialog(
            title = it.title,
            body = it.body
        ) { confirm ->
            tripDeleteRequest = null
            if (confirm) {
                when (it) {
                    is TripDeleteRequest.Trip -> model.deleteTrip(it.trip)
                    is TripDeleteRequest.Stop ->
                        model.updateTrip(
                            it.trip.removeStop(it.stopType, it.stopIdx),
                            it.tripId
                        )
                }
            }
        }
    }
}

@Composable
private fun StatusBar(
    model: PhoneSettingsModelInterface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = "Status:")
            if (model.syncsInProgress > 0) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 1.dp
                )
                Text(text = "Syncing")
            } else {
                Icon(imageVector = Icons.Default.Check, contentDescription = "Synced")
                Text(text = "Up to date")
            }
        }

        OutlinedButton(
            onClick = {
                model.wearableConnected = ConnectedState.Initial
            },
        ) {
            Icon(
                imageVector = WatchOff,
                contentDescription = "Disconnect",
                modifier = buttonIconModifier
            )
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text(text = "Disconnect")
        }

    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TripCard(
    model: PhoneSettingsModelInterface,
    trip: SavedTrip,
    tripId: String?,
    selected: Boolean,
    title: String,
    onEditStop: (route: String) -> Unit,
    onDelete: (request: TripDeleteRequest) -> Unit,
) {
    val isCurrentTrip = tripId == null
    val stops = listOf(
        EditStopItem(
            StopSelectType.ORIGIN,
            trip.origin,
            name = StopSelectType.ORIGIN.getLabel(0),
            icon = LineStart
        ),
    ) + trip.stops.mapIndexed { index, it ->
        EditStopItem(
            StopSelectType.EDIT_STOP,
            it,
            name = StopSelectType.EDIT_STOP.getLabel(index),
            icon = Change,
            index
        )
    } + listOf(
        EditStopItem(
            StopSelectType.DESTINATION,
            trip.destination,
            name = "Dest",
            icon = LineEnd
        ),
    )
    Card {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = title)
                ButtonRow {
                    if (isCurrentTrip) {
                        FilledIconButton(
                            colors = IconButtonDefaults.filledIconButtonColors(
                                success,
                                onSuccess
                            ),
                            onClick = { model.addTrip(trip) })
                        {
                            Icon(
                                modifier = buttonIconModifier,
                                imageVector = Icons.Default.Star,
                                contentDescription = "Reverse"
                            )
                        }
                    } else {
                        Box(modifier = Modifier.padding(end = 8.dp)) {
                            ElevatedFilterChip(
                                selected = selected,
                                onClick = { model.selectTrip(trip) },
                                label = { Text(text = if (selected) "Selected" else "Select trip") },
                                leadingIcon = if (selected) {
                                    {
                                        Icon(
                                            modifier = buttonIconModifier,
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Reverse"
                                        )
                                    }
                                } else null
                            )
                        }

                    }


                    if (!isCurrentTrip) {
                        DeleteButton {
                            onDelete(TripDeleteRequest.Trip(trip))
                        }
                    }
                    FilledIconButton(onClick = { model.updateTrip(trip.reverseStops(), tripId) }) {
                        Icon(
                            modifier = buttonIconModifier,
                            imageVector = CompareArrowsVert, contentDescription = "Reverse"
                        )
                    }
                }
            }
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                color = MaterialTheme.colorScheme.outline
            )
            stops.map {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val transportMode = getTransportMode(it.stop.transportModes)
                    AlignButton(
                        onClick = {
                            onEditStop(
                                PhoneRoute.SelectStop.getRoute(
                                    it.stopSelectType,
                                    it.index,
                                    tripId
                                )
                            )
                        },
                        modifier = Modifier.weight(1f, true),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = transportMode?.color
                                ?: MaterialTheme.colorScheme.primaryContainer,
                            contentColor = transportMode?.color?.let { Color.Black }
                                ?: MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        CenterRow(
                            modifier = Modifier.padding(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                modifier = Modifier.size(18.dp),
                                imageVector = it.icon,
                                contentDescription = it.name
                            )
                            transportMode?.let {
                                TransportIcon(it)
                            }
                            Text(it.stop.shortName())
                        }
                    }
                    ButtonRow {
                        if (stops.size > 1) {
                            DeleteButton {
                                onDelete(
                                    TripDeleteRequest.Stop(
                                        trip,
                                        tripId,
                                        it.stopSelectType,
                                        it.index,
                                        it.stop
                                    )
                                )
                            }
                        }

                        FilledIconButton(onClick = {
                            onEditStop(
                                PhoneRoute.SelectStop.getRoute(
                                    StopSelectType.NEW_STOP,
                                    it.index,
                                    tripId
                                )
                            )
                        }) {
                            Icon(
                                modifier = buttonIconModifier,
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ButtonRow(
    content: @Composable () -> Unit
) {
    CenterRow(
        modifier = Modifier.padding(start = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        content()
    }
}

@Composable
private fun DeleteButton(
    onClick: () -> Unit,
) {
    FilledIconButton(
        onClick = onClick,
        colors = IconButtonDefaults.filledIconButtonColors(MaterialTheme.colorScheme.error)
    ) {
        Icon(
            imageVector = Icons.Default.Delete,
            contentDescription = "Delete",
        )
    }
}

private data class EditStopItem(
    val stopSelectType: StopSelectType,
    val stop: GenericStopFinderLocation,
    val name: String,
    val icon: ImageVector,
    val index: Int = 0
)

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun ConnectedPreview() {
    TripWatchTheme(darkTheme = true) {
        PhoneManageTripScreen(
            model = MockPhoneSettingsModel(wearableConnected = ConnectedState.Connected()),
            wearableName = "Sam's Galaxy Watch",
            onEditStop = {}
        )
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun SyncingPreview() {
    TripWatchTheme(darkTheme = true) {
        PhoneManageTripScreen(
            model = MockPhoneSettingsModel(
                payload = mockPayload.copy(
                    savedTrips = listOf(
                        mockPayload.currentTrip.copy(),
                    )
                ),
                wearableConnected = ConnectedState.Connected(),
                syncsInProgress = 1
            ),
            wearableName = "Sam's Galaxy Watch",
            onEditStop = {}
        )
    }
}
