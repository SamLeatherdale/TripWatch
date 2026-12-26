package com.samleatherdale.tripwatch.phone.ui.activity.main

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.locationbutton.compose.LocationButton
import androidx.core.locationbutton.compose.LocationButtonTextType
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.model.GenericStopFinderResponse
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.TripStopType
import com.samleatherdale.tripwatch.common.model.getSelectableModes
import com.samleatherdale.tripwatch.common.model.getTransportMode
import com.samleatherdale.tripwatch.common.model.mocks.*
import com.samleatherdale.tripwatch.common.model.toggleModeSelection
import com.samleatherdale.tripwatch.common.myiconpack.Commute
import com.samleatherdale.tripwatch.common.myiconpack.History
import com.samleatherdale.tripwatch.common.myiconpack.QrCodeScanner
import com.samleatherdale.tripwatch.phone.R
import com.samleatherdale.tripwatch.phone.ui.TrackedScreen
import com.samleatherdale.tripwatch.phone.ui.components.CenterRow
import com.samleatherdale.tripwatch.phone.ui.components.ModeSelectionDropdown
import com.samleatherdale.tripwatch.phone.ui.components.StopIcon
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme
import com.samleatherdale.tripwatch.phone.ui.theme.previewDevice
import com.samleatherdale.tripwatch.phone.util.recordException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhoneStopSelectionScreen(
    model: PhoneSettingsModelInterface,
    placeholder: String,
    onChange: (stop: GenericStopFinderLocation) -> Unit,
    onClose: () -> Unit,
    recentStops: List<GenericStopFinderLocation>,
    stopType: TripStopType? = null,
    stopIdx: Int = 0,
) {
    TrackedScreen(name = "StopSelectionScreen")

    val context = LocalContext.current
    val useCurrentLocationDescription = stringResource(R.string.cd_use_current_location)
    val lifecycleOwner = LocalLifecycleOwner.current
    val (searchFieldFocus) = remember { FocusRequester.createRefs() }
    val scope = rememberCoroutineScope()
    var pendingSearch by remember { mutableStateOf<Job?>(null) }
    var value by remember { mutableStateOf(TextFieldValue("")) }
    var searchExcludedModes by remember { mutableStateOf<Set<String>>(emptySet()) }
    var lastSearchWasLocation by remember { mutableStateOf(false) }
    var showModeMenu by remember { mutableStateOf(false) }

    val selectableModes = remember {
        getSelectableModes().filter { it != TransportMode.WALK }
    }

    val doSearch: (Set<String>) -> Unit = { excluded ->
        lastSearchWasLocation = false
        pendingSearch?.cancel()
        pendingSearch = scope.launch {
            model.getStops(value.text, excluded)
        }
    }

    val refreshActiveSearch: (Set<String>) -> Unit = { excluded ->
        when {
            value.text.isNotBlank() -> doSearch(excluded)
            lastSearchWasLocation -> model.getStopsByCurrentLocation(excluded)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                model.onResumeFromSettings()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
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
                model.getStops(value.text, searchExcludedModes)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TextField(
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(searchFieldFocus),
            placeholder = {
                Text(text = stopSearchPlaceholder(placeholder, stopType, stopIdx))
            },
            value = value,
            onValueChange = { value = it },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { doSearch(searchExcludedModes) }),
            singleLine = true,
            leadingIcon = {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back)
                    )
                }
            },
            trailingIcon = {
                Row(
                    modifier = Modifier.padding(end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (value.text.isNotEmpty()) {
                        IconButton(onClick = { value = TextFieldValue("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.cd_clear_search),
                            )
                        }
                    }
                    if (model.checkGps()) {
                        LocationButton(
                            modifier = Modifier
                                .size(48.dp)
                                .semantics {
                                    contentDescription = useCurrentLocationDescription
                                },
                            backgroundColor = MaterialTheme.colorScheme.primary,
                            iconTint = MaterialTheme.colorScheme.onPrimary,
                            textType = LocationButtonTextType.None,
                            cornerRadius = 24.dp,
                            pressedCornerRadius = 16.dp,
                            clickablePadding = PaddingValues(4.dp),
                            onError = { error ->
                                Log.e("LocationPermission", "LocationButton error", error)
                                recordException(error)
                            },
                            onPermissionResult = { isGranted ->
                                if (isGranted) {
                                    lastSearchWasLocation = true
                                    model.getStopsByCurrentLocation(searchExcludedModes)
                                } else {
                                    val activity = context.findActivity()
                                    val shouldShowRationale = activity?.let {
                                        ActivityCompat.shouldShowRequestPermissionRationale(
                                            it,
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                        )
                                    }
                                    val permanentlyDenied = shouldShowRationale == false
                                    Log.i(
                                        "LocationPermission",
                                        "Location permission denied (shouldShowRationale=$shouldShowRationale, permanentlyDenied=$permanentlyDenied)"
                                    )
                                    model.onLocationPermissionDenied(permanentlyDenied)
                                }
                            }
                        )
                    }
                }
            },
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AssistChip(
                onClick = { model.scanQrCode(context) },
                label = { Text(stringResource(R.string.stop_search_scan_qr)) },
                leadingIcon = {
                    Icon(
                        imageVector = QrCodeScanner,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                },
            )

            Box {
                val activeFilterCount = selectableModes.count { it.value.toString() !in searchExcludedModes }
                val hasFilter = searchExcludedModes.isNotEmpty()
                FilterChip(
                    selected = hasFilter,
                    onClick = { showModeMenu = true },
                    colors = FilterChipDefaults.filterChipColors(
                        labelColor = MaterialTheme.colorScheme.onSurface,
                        iconColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    label = {
                        Text(
                            if (hasFilter) {
                                stringResource(R.string.stop_search_modes_count, activeFilterCount)
                            } else {
                                stringResource(R.string.stop_search_modes)
                            }
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Commute,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                )
                ModeSelectionDropdown(
                    expanded = showModeMenu,
                    onDismissRequest = { showModeMenu = false },
                    availableModes = selectableModes,
                    excludedModes = searchExcludedModes,
                    onSelectAny = {
                        searchExcludedModes = emptySet()
                        refreshActiveSearch(emptySet())
                    },
                    onToggleMode = { mode, included ->
                        val updated = toggleModeSelection(
                            currentExcluded = searchExcludedModes,
                            availableModes = selectableModes,
                            mode = mode,
                            included = included,
                        )
                        searchExcludedModes = updated
                        refreshActiveSearch(updated)
                    },
                )
            }
        }

        StopSelectionResults(
            state = model.stopFinderState,
            excludedModes = searchExcludedModes,
            onSelect = onChange,
            recentStops = recentStops,
        )
    }
}

@Composable
private fun SectionDivider(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
) {
    CenterRow(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(modifier = Modifier.weight(1f))
        CenterRow(
            modifier = Modifier.padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                modifier = Modifier.size(14.dp),
                imageVector = icon,
                contentDescription = label
            )
            Text(
                text = label,
                textAlign = TextAlign.Center,
            )
        }
        HorizontalDivider(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun StopSelectionResults(
    state: StopFinderState,
    excludedModes: Set<String>,
    recentStops: List<GenericStopFinderLocation>,
    onSelect: (stop: GenericStopFinderLocation) -> Unit,
) {
    LazyColumn {
        if (state !is StopFinderState.Initial) {
            item {
                SectionDivider(
                    label = stringResource(R.string.stop_search_results),
                    icon = Icons.Default.Search,
                )
            }
        }
        when (state) {
            is StopFinderState.Success -> {
                if (state.response.locations.isEmpty()) {
                    item {
                        ListItem(
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = stringResource(R.string.cd_info)
                                )
                            }
                        ) { Text(stringResource(R.string.stop_search_no_results)) }
                    }
                }
                items(state.response.locations.size) {
                    val item = state.response.locations[it]
                    StopSelectionResult(
                        item = item,
                        excludedModes = excludedModes,
                        onSelect = onSelect,
                    )
                }
            }

            is StopFinderState.Loading -> {
                item {
                    ListItem(
                        leadingContent = { CircularProgressIndicator() }
                    ) { Text(text = stringResource(R.string.stop_search_loading)) }
                }
            }

            is StopFinderState.Error -> {
                item {
                    ListItem(
                        modifier = state.onClick?.let { Modifier.clickable(onClick = it) }
                            ?: Modifier,
                        leadingContent = {
                            Icon(
                                modifier = Modifier.size(18.dp),
                                imageVector = Icons.Default.Warning,
                                contentDescription = stringResource(R.string.stop_search_loading_failed),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    ) {
                        Text(text = state.message ?: stringResource(R.string.stop_search_loading_failed))
                    }
                }
            }

            else -> {}
        }
        val filteredRecents = if (excludedModes.isEmpty()) {
            recentStops
        } else {
            recentStops.filter { stop ->
                stop.transportModes.isEmpty() || stop.transportModes.any { it.toString() !in excludedModes }
            }
        }
        if (filteredRecents.isNotEmpty()) {
            item {
                SectionDivider(
                    label = stringResource(R.string.stop_search_recents),
                    icon = History,
                    modifier = Modifier.padding(top = 8.dp.takeIf { state is StopFinderState.Initial } ?: 0.dp),
                )
            }
        }
        items(filteredRecents.size) {
            val item = filteredRecents[it]
            StopSelectionResult(item = item, excludedModes = excludedModes, onSelect = onSelect)
        }
    }
}

@Composable
private fun StopSelectionResult(
    item: GenericStopFinderLocation,
    excludedModes: Set<String>,
    onSelect: (stop: GenericStopFinderLocation) -> Unit,
) {
    val (headline, subhead) = item.simpleNameParts()
    val displayedModes = item.transportModes
        .filter { it.toString() !in excludedModes }
        .ifEmpty { item.transportModes }
    ListItem(
        modifier = Modifier.clickable(
            enabled = true,
            onClick = { onSelect(item) }
        ),
        supportingContent = subhead?.let { { Text(it) } },
        leadingContent = {
            val mode = getTransportMode(displayedModes)
            StopIcon(mode)
        }
    ) { Text(headline) }
}

@Composable
private fun stopSearchPlaceholder(
    placeholder: String,
    stopType: TripStopType?,
    stopIdx: Int,
): String {
    return when (stopType) {
        TripStopType.ORIGIN -> stringResource(R.string.stop_search_origin)
        TripStopType.DESTINATION -> stringResource(R.string.stop_search_destination)
        TripStopType.STOP -> stringResource(R.string.stop_search_stop, stopIdx)
        null -> when {
            placeholder.equals("Origin", ignoreCase = true) ->
                stringResource(R.string.stop_search_origin)
            placeholder.equals("Destination", ignoreCase = true) ->
                stringResource(R.string.stop_search_destination)
            else -> {
                val stopMatch = Regex("""Stop (\d+)""").matchEntire(placeholder)
                if (stopMatch != null) {
                    stringResource(R.string.stop_search_stop, stopMatch.groupValues[1].toInt())
                } else {
                    stringResource(
                        R.string.stop_search_select,
                        placeholder.replaceFirstChar { char ->
                            if (char.isUpperCase()) char.lowercase() else char.toString()
                        },
                    )
                }
            }
        }
    }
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
                            stopCentral.copy(transportModes = listOf())
                        ),
                        3
                    ),
                    search = ""
                ),
            ),
            onChange = {},
            onClose = {},
            placeholder = "Origin",
            stopType = TripStopType.ORIGIN,
            stopIdx = 0,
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
                stopFinderState = StopFinderState.Error(
                    Exception(),
                    stringResource(R.string.error_failed_scan_qr)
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
            stopType = TripStopType.DESTINATION,
            stopIdx = 1,
            recentStops = listOf(stopHaymarket)
        )
    }
}
