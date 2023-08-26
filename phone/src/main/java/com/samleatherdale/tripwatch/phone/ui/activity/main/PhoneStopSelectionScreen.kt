package com.samleatherdale.tripwatch.phone.ui.activity.main

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.common.icons.LocationOff
import com.samleatherdale.tripwatch.common.icons.PinLocation
import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.model.getTransportMode
import com.samleatherdale.tripwatch.phone.ui.components.TransportIcon
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StopSelection(
    model: PhoneSettingsModelInterface,
    state: StopFinderState,
    expanded: Boolean,
    placeholder: String,
    onToggleExpanded: (expanded: Boolean) -> Unit,
    onChange: (stop: GenericStopFinderLocation) -> Unit,
    onSearch: (search: String) -> Unit,
    onSearchByLocation: () -> Unit,
    label: String
) {
    var value by remember { mutableStateOf(TextFieldValue("")) }
    val doSearch = {
        onSearch(value.text)
        onToggleExpanded(true)
    }

    LaunchedEffect(key1 = value) {
        if (value.text.isNotBlank()) {
            delay(1000)
            onSearch(value.text)
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Text(text = "$label: ", fontWeight = FontWeight.Bold)
            Text(text = placeholder)
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExposedDropdownMenuBox(
                modifier = Modifier.weight(weight = 1f),
                expanded = expanded,
                onExpandedChange = {
                    onToggleExpanded(it)
                },
            ) {
                TextField(
                    // The `menuAnchor` modifier must be passed to the text field for correctness.
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                        .onKeyEvent {
                            if (it.key == Key.Enter) {
                                doSearch()
                                true
                            } else {
                                false
                            }
                        },
                    value = value,
                    label = { Text(text = label) },
                    onValueChange = {
                        value = it
                    },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions {
                        doSearch()
                    },
                    singleLine = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    colors = ExposedDropdownMenuDefaults.textFieldColors(),
                )
                if (state !is StopFinderState.Initial) {
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { onToggleExpanded(false) },
                        modifier = Modifier.exposedDropdownSize(matchTextFieldWidth = true)
                    ) {
                        DropdownMenuContents(
                            state = state,
                            onChange = onChange,
                            onToggleExpanded = onToggleExpanded
                        )
                    }
                }
            }
            if (state is StopFinderState.Loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(40.dp),
                    strokeWidth = 4.dp
                )
            } else if (model.checkGps()) {
                FilledIconButton(onClick = onSearchByLocation) {
                    val icon = if (model.permissionDenied) LocationOff else Icons.Default.LocationOn
                    Icon(
                        imageVector = icon,
                        contentDescription = icon.name
                    )
                }
            }
        }

    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownMenuContents(
    state: StopFinderState,
    onChange: (stop: GenericStopFinderLocation) -> Unit,
    onToggleExpanded: (expanded: Boolean) -> Unit
) {
    when (state) {
        is StopFinderState.Success -> {
            if (state.response.locations.isEmpty()) {
                DropdownMenuItem(
                    text = { Text("No results found.") },
                    onClick = { },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Info"
                        )
                    }
                )
            }
            state.response.locations.forEach {
                DropdownMenuItem(
                    text = { Text(it.name) },
                    onClick = {
                        onChange(it)
                        onToggleExpanded(false)
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                    leadingIcon = {
                        val mode = getTransportMode(it.transportModes)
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
        }

        is StopFinderState.Loading -> {
            DropdownMenuItem(
                text = {
                    Text(text = "Loading...")
                },
                onClick = { },
                leadingIcon = {
                    CircularProgressIndicator()
                }
            )
        }

        else -> {
            DropdownMenuItem(
                text = {
                    Text(text = "Loading failed.")
                },
                onClick = { },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Loading failed"
                    )
                }
            )
        }
    }
}