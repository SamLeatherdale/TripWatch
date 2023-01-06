package com.samleatherdale.trainwatch.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.*
import com.google.android.horologist.compose.focus.rememberActiveFocusRequester
import com.samleatherdale.trainwatch.R
import com.samleatherdale.trainwatch.materialicons.History
import com.samleatherdale.trainwatch.materialicons.LocationOff
import com.samleatherdale.trainwatch.model.GenericStopFinderLocation
import com.samleatherdale.trainwatch.model.getStopFinderResponseExample
import com.samleatherdale.trainwatch.presentation.components.LoadingSpinner
import com.samleatherdale.trainwatch.presentation.components.ScalingLazyColumnWithRotary
import com.samleatherdale.trainwatch.presentation.theme.AppTheme
import com.samleatherdale.trainwatch.presentation.theme.getStationColor
import com.samleatherdale.trainwatch.presentation.viewmodel.GenericStopFinderResponse
import com.samleatherdale.trainwatch.presentation.viewmodel.MockSettingsViewModel
import com.samleatherdale.trainwatch.presentation.viewmodel.SettingsViewModelInterface
import com.samleatherdale.trainwatch.presentation.viewmodel.StopFinderState

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun StopSelectionScreen(
    state: ScalingLazyListState = rememberScalingLazyListState(),
    label: String,
    value: String,
    onValueChange: (value: String) -> Unit,
    onValueEnter: () -> Unit,
    onSelect: (stop: GenericStopFinderLocation) -> Unit,
    model: SettingsViewModelInterface
) {
    val stopFinderState = model.stopFinderState
    val focusManager = LocalFocusManager.current
    val focusRequester = rememberActiveFocusRequester()
    val hasGps = model.checkGps()

    var staticListItemCount = 0
    val keyLabel = "stop_label"
    staticListItemCount++
    val keyTextInput = "stop_text_input"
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
            Text(text = "Search for $label")
        }
        item(key = keyTextInput) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = ImeAction.Search
                ),
                textStyle = TextStyle.Default.copy(
                    color = Color.White
                ),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        onValueEnter()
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
        if (hasGps) {
            val keyLocation = "stop_location"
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
                        val flavourText = if (stopFinderState.response.initialLength == 0) {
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
            is StopFinderState.Initial -> {
                if (model.recentStops.isNotEmpty()) {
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
                items(model.recentStops.size) {
                    StopItem(stop = model.recentStops[it], onSelect = onSelect)
                }
            }
            is StopFinderState.Loading ->
                item(key = "stop_results_loading") {
                    LoadingSpinner()
                }
            is StopFinderState.Error ->
                item(key = "stop_results_error") {
                    Text(
                        text = stopFinderState.e.message ?: stringResource(R.string.loading_failed),
                        color = MaterialTheme.colors.error
                    )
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
        label = { Text(text = stop.name) }
    )
}

@Preview(device = Devices.WEAR_OS_LARGE_ROUND, showSystemUi = true)
@Composable
fun StopSelectionPreviewEmpty() {
    AppTheme {
        StopSelectionScreen(
            state = rememberScalingLazyListState(),
            model = MockSettingsViewModel(
                permissionDenied = true
            ),
            label = "Origin",
            onSelect = { },
            onValueChange = { },
            onValueEnter = { },
            value = "",
        )
    }

}

@Preview(device = Devices.WEAR_OS_LARGE_ROUND, showSystemUi = true)
@Composable
fun StopSelectionPreviewLoading() {
    AppTheme {
        StopSelectionScreen(
            state = rememberScalingLazyListState(),
            model = MockSettingsViewModel(
                StopFinderState.Loading
            ),
            label = "Origin",
            onSelect = { },
            onValueChange = { },
            onValueEnter = { },
            value = "",
        )
    }
}

@Preview(device = Devices.WEAR_OS_LARGE_ROUND, showSystemUi = true)
@Composable
fun StopSelectionPreviewResults() {
    AppTheme {
        StopSelectionScreen(
            state = rememberScalingLazyListState(),
            model = MockSettingsViewModel(
                StopFinderState.Success(
                    GenericStopFinderResponse(
                        getStopFinderResponseExample(), 20
                    )
                )
            ),
            label = "Origin",
            onSelect = { },
            onValueChange = { },
            onValueEnter = { },
            value = "Parra",
        )
    }
}