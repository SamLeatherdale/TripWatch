package com.samleatherdale.tripwatch.wear.ui.activity.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.ExperimentalWearFoundationApi
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import androidx.wear.compose.material.dialog.Dialog
import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.model.GenericStopFinderResponse
import com.samleatherdale.tripwatch.common.model.getStopFinderResponseExample
import com.samleatherdale.tripwatch.common.myiconpack.Commute
import com.samleatherdale.tripwatch.common.myiconpack.History
import com.samleatherdale.tripwatch.common.myiconpack.LocationOff
import com.samleatherdale.tripwatch.common.myiconpack.OutlinedStar
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.ui.components.*
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview
import com.samleatherdale.tripwatch.wear.ui.theme.getStationColor
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen

@OptIn(ExperimentalComposeUiApi::class, ExperimentalWearFoundationApi::class)
@Composable
fun StopSelectionScreen(
    state: ScalingLazyListState,
    label: String,
    labelLower: String,
    onValueEnter: (search: String, excludedModes: Set<String>) -> Unit,
    onSelect: (stop: GenericStopFinderLocation) -> Unit,
    model: SettingsViewModelInterface
) {
    TrackedScreen(name = "StopSelectionScreen")
    val iconModifier = Modifier.size(24.dp)
    val stopFinderState = model.stopFinderState
    val focusManager = LocalFocusManager.current
    val searchState = rememberTextFieldState("")
    var showModeFilter by remember { mutableStateOf(false) }
    var searchExcludedModes by remember { mutableStateOf<Set<String>>(emptySet()) }
    var lastSearchWasLocation by remember { mutableStateOf(false) }

    var staticListItemCount = 0
    val keyLabel = "stopLabel"
    staticListItemCount++
    val keyTextInput = "stopTextInput"
    staticListItemCount++

    ScalingLazyColumnWithRotary(
        modifier = Modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colors.background),
        verticalArrangement = Arrangement.spacedBy(4.dp, alignment = Alignment.CenterVertically),
        state = state,
    ) {
        item(key = keyLabel) {
            Text(text = stringResource(R.string.stop_search_title, labelLower))
        }
        item(key = keyTextInput) {
            BasicTextField(
                state = searchState,
                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = ImeAction.Search
                ),
                textStyle = TextStyle.Default.copy(
                    color = Color.White
                ),
                onKeyboardAction = { performDefaultAction ->
                    lastSearchWasLocation = false
                    onValueEnter(searchState.text.toString(), searchExcludedModes)
                    performDefaultAction()
                    focusManager.moveFocus(focusDirection = FocusDirection.Exit)
                },
                lineLimits = TextFieldLineLimits.SingleLine,
                decorator = { innerTextField ->
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = 2.dp,
                                    color = Color.White,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(4.dp),
                        ) {
                            Icon(Icons.Default.Search, contentDescription = stringResource(R.string.cd_search))
                            innerTextField()
                        }
                    }
                }
            )
        }
        val keyActions = "stopActions"
        staticListItemCount++
        item(key = keyActions) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (model.checkGps()) {
                    Button(
                        onClick = {
                            lastSearchWasLocation = true
                            model.initGetStopsByLocation(searchExcludedModes)
                        },
                        colors = ButtonDefaults.buttonColors(
                            backgroundColor = if (model.permissionDenied) {
                                MaterialTheme.colors.surface
                            } else {
                                MaterialTheme.colors.secondary
                            }
                        ),
                    ) {
                        Icon(
                            imageVector = if (model.permissionDenied) LocationOff else Icons.Default.LocationOn,
                            contentDescription = stringResource(
                                if (model.permissionDenied) R.string.cd_location_denied
                                else R.string.cd_use_location
                            ),
                            modifier = iconModifier,
                        )
                    }
                }
                val hasModeFilter = searchExcludedModes.isNotEmpty()
                Button(
                    onClick = { showModeFilter = true },
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = if (hasModeFilter) {
                            MaterialTheme.colors.primary
                        } else {
                            MaterialTheme.colors.surface
                        }
                    ),
                ) {
                    Icon(
                        imageVector = Commute,
                        contentDescription = stringResource(R.string.cd_filter_modes),
                        modifier = iconModifier,
                    )
                }
            }
        }

        when (stopFinderState) {
            is StopFinderState.Success ->
                if (stopFinderState.response.locations.isEmpty()) {
                    val align = TextAlign.Center
                    item(key = "stop_no_results_title") {
                        Text(text = stringResource(R.string.stop_search_no_results), textAlign = align)
                    }
                    item(key = "stop_no_results_subtitle") {
                        val flavourText = if (stopFinderState.isLocation) {
                            stringResource(R.string.stop_search_check_location)
                        } else if (stopFinderState.response.initialLength == 0) {
                            stringResource(R.string.stop_search_check_spelling)
                        } else {
                            stringResource(R.string.stop_search_more_specific)
                        }
                        Text(text = flavourText, textAlign = align)
                    }
                } else {
                    items(stopFinderState.response.locations.size) {
                        StopItem(
                            stop = stopFinderState.response.locations[it],
                            excludedModes = searchExcludedModes,
                            onSelect = onSelect,
                        )
                    }
                }

            is StopFinderState.Loading ->
                item(key = "stop_results_loading") {
                    LoadingSpinner()
                }

            is StopFinderState.Error ->
                item(key = "stop_results_error") {
                    Row {
                        ErrorStack()
                    }
                }

            else -> {}
        }
        val recentStops = GenericStopFinderLocation.sortStops(model.recentStops).let { list ->
            if (searchExcludedModes.isEmpty()) list
            else list.filter { stop ->
                stop.transportModes.isEmpty() || stop.transportModes.any { it.toString() !in searchExcludedModes }
            }
        }
        if (recentStops.isNotEmpty()) {
            item(key = "stop_recents") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = History,
                        contentDescription = stringResource(R.string.cd_recent),
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(16.dp)
                    )
                    Text(text = stringResource(R.string.stop_search_recents), fontSize = 16.sp)
                }
            }
        }
        items(recentStops.size) {
            RecentStopItem(
                stop = recentStops[it],
                excludedModes = searchExcludedModes,
                onSelect = onSelect,
                onStar = model::addRecentStop
            )
        }
        if (recentStops.any { !it.isStarred }) {
            item(key = "clear_recents") {
                ClearRecentStops {
                    model.clearRecentStops()
                }
            }
        }
    }

    if (stopFinderState is StopFinderState.Success) {
        LaunchedEffect(stopFinderState.timestamp) {
            if (stopFinderState.response.locations.isNotEmpty()) {
                state.animateScrollToItem(staticListItemCount + 1, 0)
            }
        }
    }

    Dialog(
        showDialog = showModeFilter,
        onDismissRequest = { showModeFilter = false },
    ) {
        val modeListState = rememberScalingLazyListState()
        ModeSelectionScreen(
            state = modeListState,
            excludedModes = searchExcludedModes,
            onSelectAny = {
                searchExcludedModes = emptySet()
                when {
                    searchState.text.isNotBlank() -> onValueEnter(searchState.text.toString(), emptySet())
                    lastSearchWasLocation -> model.initGetStopsByLocation(emptySet())
                }
            },
            onChange = { mode, on ->
                val validModes = com.samleatherdale.tripwatch.common.model.getSelectableModes()
                    .filter { it != com.samleatherdale.tripwatch.common.model.TransportMode.WALK }
                searchExcludedModes = com.samleatherdale.tripwatch.common.model.toggleModeSelection(
                    currentExcluded = searchExcludedModes,
                    availableModes = validModes,
                    mode = mode,
                    included = on,
                )
                when {
                    searchState.text.isNotBlank() -> onValueEnter(searchState.text.toString(), searchExcludedModes)
                    lastSearchWasLocation -> model.initGetStopsByLocation(searchExcludedModes)
                }
            },
            onDone = { showModeFilter = false },
        )
    }
}

@Composable
fun StopItem(
    stop: GenericStopFinderLocation,
    excludedModes: Set<String> = emptySet(),
    onSelect: (stop: GenericStopFinderLocation) -> Unit
) {
    val displayedModes = stop.transportModes
        .filter { it.toString() !in excludedModes }
        .ifEmpty { stop.transportModes }
    Chip(
        modifier = Modifier.fillMaxWidth(),
        colors = ChipDefaults.chipColors(backgroundColor = getStationColor(displayedModes)),
        onClick = { onSelect(stop) },
        label = { StopItemLabel(stop) },
        secondaryLabel = stop.simpleNameParts().second?.let {
            { StopItemSecondaryLabel(it) }
        }
    )
}

@Composable
fun RecentStopItem(
    stop: GenericStopFinderLocation,
    excludedModes: Set<String> = emptySet(),
    onSelect: (stop: GenericStopFinderLocation) -> Unit,
    onStar: (stop: GenericStopFinderLocation) -> Unit,
) {
    val displayedModes = stop.transportModes
        .filter { it.toString() !in excludedModes }
        .ifEmpty { stop.transportModes }
    SplitChip(
        modifier = Modifier.fillMaxWidth(),
        colors = ToggleChipDefaults.splitToggleChipColors(backgroundColor = getStationColor(displayedModes)),
        onClick = { onSelect(stop) },
        label = { StopItemLabel(stop) },
        secondaryLabel = stop.simpleNameParts().second?.let {
            { StopItemSecondaryLabel(it) }
        },
        secondaryControl = {
            Icon(
                imageVector = if (stop.isStarred) Icons.Default.Star else OutlinedStar,
                contentDescription = stringResource(R.string.cd_favourite),
                modifier = Modifier
                    .size(24.dp)
                    .padding(start = 2.dp)
            )
        },
        contentPadding = PaddingValues(start = 14.dp, top = 6.dp, end = 10.dp, bottom = 6.dp),
        onClickSecondary = {
            onStar(stop.toggleStarred())
        }
    )
}

@Composable
fun StopItemLabel(stop: GenericStopFinderLocation) {
    CompositionLocalProvider(LocalTextStyle provides MaterialTheme.typography.caption1) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = stop.simpleNameParts().first,
            maxLines = 2,
            textDecoration = TextDecoration.LineThrough.takeUnless { stop.isSupported() }
        )
    }
}

@Composable
fun StopItemSecondaryLabel(text: String, strikethrough: Boolean = false) {
    CompositionLocalProvider(LocalTextStyle provides MaterialTheme.typography.caption3) {
        AutoscrollText(
            modifier = Modifier.fillMaxWidth(),
            text = text,
            maxLines = 1,
            textDecoration = TextDecoration.LineThrough.takeIf { strikethrough }
        )
    }
}

@Composable
fun ClearRecentStops(
    onClearStops: () -> Unit
) {
    CompactChip(
        onClick = onClearStops,
        colors = ChipDefaults.chipColors(backgroundColor = MaterialTheme.colors.error),
        label = { Text(text = stringResource(R.string.stop_search_clear_recents)) },
        icon = {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = stringResource(R.string.cd_clear)
            )
        }
    )
}

@WearPreview
@Composable
private fun StopSelectionPreviewEmpty() {
    AppTheme {
        StopSelectionScreen(
            state = rememberScalingLazyListState(),
            model = MockSettingsViewModel(
                permissionDenied = true
            ),
            label = "Origin",
            labelLower = "origin",
            onSelect = { },
            onValueEnter = { _, _ -> },
        )
    }
}

@WearPreview
@Composable
private fun StopSelectionPreviewNoGps() {
    AppTheme {
        StopSelectionScreen(
            state = rememberScalingLazyListState(),
            model = MockSettingsViewModel(
                checkGps = { false }
            ),
            label = "Origin",
            labelLower = "origin",
            onSelect = { },
            onValueEnter = { _, _ -> },
        )
    }
}

@WearPreview
@Composable
private fun StopSelectionPreviewResults() {
    AppTheme {
        StopSelectionScreen(
            state = rememberScalingLazyListState(),
            model = MockSettingsViewModel(
                StopFinderState.Success(
                    GenericStopFinderResponse(
                        getStopFinderResponseExample(), 20
                    ),
                    false
                )
            ),
            label = "Origin",
            labelLower = "origin",
            onSelect = { },
            onValueEnter = { _, _ -> },
        )
    }
}

@WearPreview
@Composable
private fun StopSelectionPreviewLoading() {
    AppTheme {
        StopSelectionScreen(
            state = rememberScalingLazyListState(
                initialCenterItemIndex = 2
            ),
            model = MockSettingsViewModel(
                StopFinderState.Loading
            ),
            label = "Origin",
            labelLower = "origin",
            onSelect = { },
            onValueEnter = { _, _ -> },
        )
    }
}

@WearPreview
@Composable
private fun StopSelectionPreviewError() {
    AppTheme {
        StopSelectionScreen(
            state = rememberScalingLazyListState(),
            model = MockSettingsViewModel(
                StopFinderState.Error(Exception("Oh no!"))
            ),
            label = "Origin",
            labelLower = "origin",
            onSelect = { },
            onValueEnter = { _, _ -> },
        )
    }
}
