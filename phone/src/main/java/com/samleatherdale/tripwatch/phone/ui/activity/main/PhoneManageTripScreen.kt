package com.samleatherdale.tripwatch.phone.ui.activity.main

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samleatherdale.tripwatch.common.icons.CompareArrowsVert
import com.samleatherdale.tripwatch.common.icons.WatchOff
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme

private val buttonIconModifier = Modifier.size(24.dp)

@Composable
fun PhoneManageTripScreen(
    model: PhoneSettingsModelInterface,
    wearableName: String
) {
    Column(
        modifier = Modifier.padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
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

        Text(text = "$wearableName settings", fontSize = 24.sp)

        StopSelection(
            model = model,
            state = model.fromStopFinderState,
            placeholder = model.originStopName,
            expanded = model.fromExpanded,
            onToggleExpanded = { model.fromExpanded = it },
            onChange = { model.selectOrigin(it) },
            onSearch = { model.getStops(true, it) },
            onSearchByLocation = { model.initGetStopsByLocation(true) },
            label = "Origin"
        )
        StopSelection(
            model = model,
            state = model.toStopFinderState,
            placeholder = model.destinationStopName,
            expanded = model.toExpanded,
            onToggleExpanded = { model.toExpanded = it },
            onChange = { model.selectDestination(it) },
            onSearch = { model.getStops(false, it) },
            onSearchByLocation = { model.initGetStopsByLocation(false) },
            label = "Destination"
        )
        OutlinedButton(
            onClick = { model.reverseStops() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = CompareArrowsVert,
                contentDescription = "Reverse",
                modifier = buttonIconModifier
            )
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text(text = "Reverse trip")
        }
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun ConnectedPreview() {
    TripWatchTheme(darkTheme = true) {
        PhoneManageTripScreen(
            model = MockPhoneSettingsModel(wearableConnected = ConnectedState.Connected()),
            wearableName = "Sam's Galaxy Watch"
        )
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun SyncingPreview() {
    TripWatchTheme(darkTheme = true) {
        PhoneManageTripScreen(
            model = MockPhoneSettingsModel(
                wearableConnected = ConnectedState.Connected(),
                syncsInProgress = 1
            ),
            wearableName = "Sam's Galaxy Watch"
        )
    }
}

const val previewDevice = Devices.PIXEL_4