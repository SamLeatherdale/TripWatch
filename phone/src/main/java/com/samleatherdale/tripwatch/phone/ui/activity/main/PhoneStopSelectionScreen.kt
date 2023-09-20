package com.samleatherdale.tripwatch.phone.ui.activity.main

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.common.icons.History
import com.samleatherdale.tripwatch.common.icons.LocationOff
import com.samleatherdale.tripwatch.common.icons.PinLocation
import com.samleatherdale.tripwatch.common.icons.QrCodeScanner
import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.model.GenericStopFinderResponse
import com.samleatherdale.tripwatch.common.model.getTransportMode
import com.samleatherdale.tripwatch.common.model.mocks.*
import com.samleatherdale.tripwatch.common.util.firstToLower
import com.samleatherdale.tripwatch.phone.ui.TrackedScreen
import com.samleatherdale.tripwatch.phone.ui.components.CenterRow
import com.samleatherdale.tripwatch.phone.ui.components.TransportIcon
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme
import com.samleatherdale.tripwatch.phone.ui.theme.previewDevice
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val buttonIconModifier = Modifier.size(24.dp)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun PhoneStopSelectionScreen(
    model: PhoneSettingsModelInterface,
    placeholder: String,
    onChange: (stop: GenericStopFinderLocation) -> Unit,
    onClose: () -> Unit,
    recentStops: List<GenericStopFinderLocation>
) {
    TrackedScreen(name = "StopSelectionScreen")

    val context = LocalContext.current
    val (searchFieldFocus) = remember { FocusRequester.createRefs() }
    val scope = rememberCoroutineScope()
    var pendingSearch by remember { mutableStateOf<Job?>(null) }
    var value by remember { mutableStateOf(TextFieldValue("")) }
    val doSearch = {
        pendingSearch?.cancel()
        pendingSearch = scope.launch {
            model.getStops(value.text)
        }
    }

    LaunchedEffect(Unit) {
        searchFieldFocus.requestFocus()
    }
    LaunchedEffect(key1 = value) {
        if (value.text.isNotBlank()) {
            pendingSearch?.cancel()
            pendingSearch = launch {
                delay(300)
                model.getStops(value.text)
            }
        }
    }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(searchFieldFocus),
                placeholder = { Text(text = "Select ${placeholder.firstToLower()}") },
                value = value,
                onValueChange = {
                    value = it
                },
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        doSearch()
                    }
                ),
                singleLine = true,
                leadingIcon = {
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Stop"
                        )
                    }
                },
                trailingIcon = {
                    CenterRow(
                        modifier = Modifier.padding(end = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(
                            4.dp,
                            Alignment.CenterHorizontally
                        )
                    ) {
                        if (model.checkGps()) {
                            FilledIconButton(onClick = { model.initGetStopsByLocation() }) {
                                val icon =
                                    if (model.permissionDenied) LocationOff else Icons.Default.LocationOn
                                Icon(
                                    modifier = buttonIconModifier,
                                    imageVector = icon,
                                    contentDescription = icon.name
                                )
                            }
                        }
                        FilledIconButton(onClick = {
                            model.scanQrCode(context)
                        }) {
                            Icon(
                                modifier = buttonIconModifier,
                                imageVector = QrCodeScanner,
                                contentDescription = "Scan QR Code"
                            )
                        }
                    }
                }
            )
        }
        StopSelectionResults(
            state = model.stopFinderState,
            onSelect = onChange,
            recentStops = recentStops
        )
    }
}

@Composable
private fun StopSelectionResults(
    state: StopFinderState,
    recentStops: List<GenericStopFinderLocation>,
    onSelect: (stop: GenericStopFinderLocation) -> Unit,
) {
    LazyColumn {
        when (state) {
            is StopFinderState.Success -> {
                if (state.response.locations.isEmpty()) {
                    item {
                        ListItem(
                            headlineContent = { Text("No results found.") },
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Info"
                                )
                            }
                        )
                    }
                }
                items(state.response.locations.size) {
                    val item = state.response.locations[it]
                    StopSelectionResult(item = item, onSelect = onSelect)
                }
            }

            is StopFinderState.Loading -> {
                item {
                    ListItem(
                        headlineContent = {
                            Text(text = "Loading...")
                        },
                        leadingContent = {
                            CircularProgressIndicator()
                        }
                    )
                }
            }

            is StopFinderState.Error -> {
                item {
                    ListItem(
                        headlineContent = {
                            Text(text = state.message ?: "Loading failed.")
                        },
                        leadingContent = {
                            Icon(
                                modifier = Modifier.size(18.dp),
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Loading failed",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    )
                }
            }

            else -> {
            }
        }
        if (recentStops.isNotEmpty()) {
            item {
                CenterRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp.takeIf { state is StopFinderState.Initial } ?: 0.dp)
                ) {
                    HorizontalDivider(
                        modifier = Modifier
                            .weight(1f)
                    )
                    CenterRow(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            modifier = Modifier.size(14.dp),
                            imageVector = History,
                            contentDescription = "Recents"
                        )
                        Text(
                            text = "Recents",
                            textAlign = TextAlign.Center,
                        )
                    }
                    HorizontalDivider(
                        modifier = Modifier
                            .weight(1f)
                    )
                }
            }
        }
        items(recentStops.size) {
            val item = recentStops[it]
            StopSelectionResult(item = item, onSelect = onSelect)
        }
    }
}

@Composable
private fun StopSelectionResult(
    item: GenericStopFinderLocation,
    onSelect: (stop: GenericStopFinderLocation) -> Unit
) {
    val (headline, subhead) = item.simpleNameParts()
    ListItem(
        modifier = Modifier.clickable(
            enabled = true,
            onClick = { onSelect(item) }
        ),
        headlineContent = { Text(headline) },
        supportingContent = subhead?.let { { Text(it) } },
        leadingContent = {
            val mode = getTransportMode(item.transportModes)
            if (mode != null) {
                TransportIcon(mode = mode)
            } else {
                Icon(
                    modifier = Modifier.size(18.dp),
                    imageVector = PinLocation,
                    contentDescription = "Stop"
                )
            }
        }
    )
}

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun StopSelectionPreview() {
    TripWatchTheme {
        PhoneStopSelectionScreen(
            model = MockPhoneSettingsModel(
                stopFinderState = StopFinderState.Success(
                    response = GenericStopFinderResponse(
                        listOf(
                            stopParramatta,
                            stopStrathfield,
                            stopCentral,
                            stopCentral.copy(
                                transportModes = listOf()
                            )
                        ),
                        3
                    ),
                    search = ""
                ),
            ),
            onChange = {},
            onClose = {},
            placeholder = "Origin",
            recentStops = listOf()
        )
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun StopSelectionExpandedPreview() {
    TripWatchTheme {
        PhoneStopSelectionScreen(
            model = MockPhoneSettingsModel(
                permissionDenied = true,
                stopFinderState = StopFinderState.Error(
                    Exception(),
                    "Failed to scan QR code"
                ),
                payload = mockPayload.copy(
                    recentStops = listOf(
                        stopParramatta,
                        stopStrathfield,
                        stopCentral
                    )
                )
            ),
            onChange = {},
            onClose = {},
            placeholder = "Destination",
            recentStops = listOf(
                stopHaymarket
            )
        )
    }
}