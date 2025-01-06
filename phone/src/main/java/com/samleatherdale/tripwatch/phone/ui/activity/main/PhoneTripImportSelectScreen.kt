package com.samleatherdale.tripwatch.phone.ui.activity.main

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.common.MyIconPack
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.myiconpack.SelectAll
import com.samleatherdale.tripwatch.common.myiconpack.SelectNone
import com.samleatherdale.tripwatch.common.theme.bottomBorder
import com.samleatherdale.tripwatch.common.theme.warningColor
import com.samleatherdale.tripwatch.phone.model.TripViewItem
import com.samleatherdale.tripwatch.phone.model.TripViewSegment
import com.samleatherdale.tripwatch.phone.ui.TrackedScreen
import com.samleatherdale.tripwatch.phone.ui.components.StopIcon
import com.samleatherdale.tripwatch.phone.ui.theme.PhonePreview
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable

@Composable
fun PhoneTripImportSelectScreen(
    trips: List<TripViewItem.Trip>?,
    importError: String?,
    onImportTrips: (List<TripViewItem.Trip>) -> Job,
    onBack: () -> Unit,
) {
    val selected = remember {
        mutableStateMapOf<TripViewItem.Trip, Boolean>()
    }
    val showDialog = remember { mutableStateOf(true) }
    val submitting = remember { mutableStateOf(false) }
    TrackedScreen(name = "TripImportSelectScreen")

    if (trips == null) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (importError != null) {
                Text(importError, color = MaterialTheme.colorScheme.error)
            } else {
                Text("Downloading imported file...")
                CircularProgressIndicator()
            }
        }
        return
    }

    if (showDialog.value && trips.any { !it.isSupported() }) {
        AlertDialog(
            onDismissRequest = { showDialog.value = false },
            confirmButton = {
                TextButton(onClick = { showDialog.value = false }) {
                    Text("OK")
                }
            },
            title = { Text("Unsupported stops") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Some trips contain stops with an incompatible stop ID format.")
                    Text("They have been marked using a warning symbol.")
                    Text("These stops will need to be re-selected after importing.")
                }
            }
        )
    }
    Column(
        modifier = Modifier.padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val iconButtonModifier = Modifier.size(24.dp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        modifier = iconButtonModifier,
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
                Text("Select trips to import")
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = {
                    trips.forEach { selected[it] = false }
                }) {
                    Icon(
                        modifier = iconButtonModifier,
                        imageVector = MyIconPack.SelectNone,
                        contentDescription = "Deselect all trips"
                    )
                }
                IconButton(onClick = {
                    trips.forEach { selected[it] = true }
                }) {
                    Icon(
                        modifier = iconButtonModifier,
                        imageVector = MyIconPack.SelectAll,
                        contentDescription = "Select all trips"
                    )
                }
                IconButton(onClick = {
                    submitting.value = true
                    onImportTrips(trips.filter {
                        selected.getOrDefault(
                            it,
                            false
                        )
                    }).invokeOnCompletion { submitting.value = false }
                }) {
                    if (submitting.value) {
                        CircularProgressIndicator(
                            modifier = iconButtonModifier,
                        )
                    } else {
                        Icon(
                            modifier = iconButtonModifier,
                            imageVector = Icons.Default.Check,
                            contentDescription = "Import selected trips"
                        )
                    }
                }
            }
        }

        LazyColumn {
            items(trips.size) { idx ->
                val trip = trips[idx]
                Trip(
                    trip = trip,
                    selected = selected.getOrDefault(trip, false),
                    onSelectedChange = {
                        selected[trip] = it
                    })
            }
        }
    }
}

@Composable
private fun Trip(
    trip: TripViewItem.Trip,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .bottomBorder(1.dp, SolidColor(MaterialTheme.colorScheme.onSurface))
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Checkbox(
            checked = selected,
            onCheckedChange = onSelectedChange,
        )
        Column(
            modifier = Modifier
                .clickable(onClick = { onSelectedChange(!selected) })
                .weight(1f)
        ) {
            trip.segments.forEach {
                TripSegment(it.src, it.getTransportMode(), it.isSrcSupported())
            }
            trip.segments.last().let {
                TripSegment(it.dst, it.getTransportMode(), it.isDstSupported())
            }
        }
    }
}

@Composable
private fun TripSegment(
    name: String,
    mode: TransportMode?,
    supported: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        StopIcon(mode = mode)
        if (!supported) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Unsupported stop",
                tint = warningColor
            )
        }
        Text(
            name,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textDecoration = TextDecoration.LineThrough.takeUnless { supported }
        )
    }
}

@PhonePreview
@Composable
private fun PhoneTripImportSelectPreview() {
    val mockTrips = listOf(
        TripViewItem.Trip(
            segments = listOf(
                TripViewSegment.mock(
                    src = "Stop 1",
                    dst = "Stop 2",
                    timetable = "syd-trains",
                ),
                TripViewSegment.mock(
                    src = "Stop 2",
                    dst = "Stop 3",
                    timetable = "syd-bus",
                ),
                TripViewSegment.mock(
                    src = "Stop 3",
                    dst = "Stop 4",
                    timetable = "syd-ferries"
                ),
            )
        ),
        TripViewItem.Trip(
            segments = listOf(
                TripViewSegment.mock(
                    src = "Stop 1",
                    dst = "Stop 2",
                    timetable = "syd-lightrail",
                ),
                TripViewSegment.mock(
                    src = "Stop 2",
                    dst = "Stop 3",
                    timetable = "syd-school",
                ),
            )
        )
    )
    TripWatchTheme(darkTheme = true) {
        PhoneTripImportSelectScreen(
            trips = mockTrips,
            importError = null,
            onImportTrips = { NonCancellable },
            onBack = {},
        )
    }
}

@PhonePreview
@Composable
private fun PhoneTripImportSelectPreviewEmpty() {
    TripWatchTheme(darkTheme = true) {
        PhoneTripImportSelectScreen(
            trips = null,
            importError = null,
            onImportTrips = { NonCancellable },
            onBack = {}
        )
    }
}

@PhonePreview
@Composable
private fun PhoneTripImportSelectPreviewError() {
    TripWatchTheme(darkTheme = true) {
        PhoneTripImportSelectScreen(
            trips = null,
            importError = "Failed to download file",
            onImportTrips = { NonCancellable },
            onBack = {}
        )
    }
}
