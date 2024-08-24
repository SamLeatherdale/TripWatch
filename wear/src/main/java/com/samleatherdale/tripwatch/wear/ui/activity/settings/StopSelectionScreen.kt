package com.samleatherdale.tripwatch.wear.ui.activity.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.ExperimentalWearFoundationApi
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.foundation.rememberActiveFocusRequester
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.model.GenericStopFinderResponse
import com.samleatherdale.tripwatch.common.model.getStopFinderResponseExample
import com.samleatherdale.tripwatch.common.myiconpack.History
import com.samleatherdale.tripwatch.common.myiconpack.LocationOff
import com.samleatherdale.tripwatch.common.myiconpack.OutlinedStar
import com.samleatherdale.tripwatch.common.util.firstToLower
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
    onValueEnter: (search: String) -> Unit,
    onSelect: (stop: GenericStopFinderLocation) -> Unit,
    model: SettingsViewModelInterface
) {
    TrackedScreen(name = "StopSelectionScreen")
    val iconModifier = Modifier.size(24.dp)
    val stopFinderState = model.stopFinderState
    val focusManager = LocalFocusManager.current
    val focusRequester = rememberActiveFocusRequester()
    val textField = remember { mutableStateOf("") }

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
        focusRequester = focusRequester
    ) {
        item(key = keyLabel) {
            Text(text = "Search ${label.firstToLower()}")
        }
        item(key = keyTextInput) {
            BasicTextField(
                value = textField.value,
                onValueChange = { textField.value = it },
                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = ImeAction.Search
                ),
                textStyle = TextStyle.Default.copy(
                    color = Color.White
                ),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        onValueEnter(textField.value)
                        this.defaultKeyboardAction(ImeAction.Search)
                        focusManager.moveFocus(focusDirection = FocusDirection.Exit)
                    }
                ),
                singleLine = true
            ) { innerTextField ->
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
                        Icon(Icons.Default.Search, contentDescription = "Search")
                        innerTextField()
                    }
                }
            }
        }
        if (model.checkGps()) {
            val keyLocation = "stopLocation"
            staticListItemCount++
            item(key = keyLocation) {
                CompactChip(
                    colors = ChipDefaults.chipColors(backgroundColor = if (model.permissionDenied) MaterialTheme.colors.surface else MaterialTheme.colors.secondary),
                    label = { Text(text = if (model.permissionDenied) "Location denied" else "Use location") },
                    icon = {
                        Icon(
                            imageVector = if (model.permissionDenied) LocationOff else Icons.Default.LocationOn,
                            contentDescription = "Location",
                            modifier = iconModifier
                        )
                    },
                    onClick = {
                        model.initGetStopsByLocation()
                    }
                )
            }
        }

        when (stopFinderState) {
            is StopFinderState.Success ->
                if (stopFinderState.response.locations.isEmpty()) {
                    val align = TextAlign.Center
                    item(key = "stop_no_results_title") {
                        Text(text = "No results found.", textAlign = align)
                    }
                    item(key = "stop_no_results_subtitle") {
                        val flavourText = if (stopFinderState.isLocation) {
                            "Check location settings."
                        } else if (stopFinderState.response.initialLength == 0) {
                            "Check the spelling and try again."
                        } else {
                            "Try being more specific."
                        }
                        Text(text = flavourText, textAlign = align)
                    }
                } else {
                    items(stopFinderState.response.locations.size) {
                        StopItem(stop = stopFinderState.response.locations[it], onSelect = onSelect)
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
        val recentStops = GenericStopFinderLocation.sortStops(model.recentStops)
        if (recentStops.isNotEmpty()) {
            item(key = "stop_recents") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = History,
                        contentDescription = "Recent",
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(16.dp)
                    )
                    Text(text = "Recents", fontSize = 16.sp)
                }
            }
        }
        items(recentStops.size) {
            RecentStopItem(
                stop = recentStops[it],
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
                focusRequester.requestFocus()
            }
        }
    }
}

@Composable
fun StopItem(
    stop: GenericStopFinderLocation,
    onSelect: (stop: GenericStopFinderLocation) -> Unit
) {
    Chip(
        modifier = Modifier.fillMaxWidth(),
        colors = ChipDefaults.chipColors(backgroundColor = getStationColor(stop.transportModes)),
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
    onSelect: (stop: GenericStopFinderLocation) -> Unit,
    onStar: (stop: GenericStopFinderLocation) -> Unit,
) {
    SplitChip(
        modifier = Modifier.fillMaxWidth(),
        colors = ToggleChipDefaults.splitToggleChipColors(backgroundColor = getStationColor(stop.transportModes)),
        onClick = { onSelect(stop) },
        label = { StopItemLabel(stop) },
        secondaryLabel = stop.simpleNameParts().second?.let {
            { StopItemSecondaryLabel(it) }
        },
        secondaryControl = {
            Icon(
                imageVector = if (stop.isStarred) Icons.Default.Star else OutlinedStar,
                contentDescription = "Favourite",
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
        label = { Text(text = "Clear recents") },
        icon = {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Clear"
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
            onSelect = { },
            onValueEnter = { },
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
            onSelect = { },
            onValueEnter = { },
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
            onSelect = { },
            onValueEnter = { },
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
            onSelect = { },
            onValueEnter = { },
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
            onSelect = { },
            onValueEnter = { },
        )
    }
}
