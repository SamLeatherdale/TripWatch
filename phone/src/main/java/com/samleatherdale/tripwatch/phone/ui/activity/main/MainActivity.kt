package com.samleatherdale.tripwatch.phone.ui.activity.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.common.data.AppContainer
import com.samleatherdale.tripwatch.common.data.DefaultAppContainer
import com.samleatherdale.tripwatch.phone.BuildConfig
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme

class MainActivity : ComponentActivity() {
    private lateinit var container: AppContainer
    private lateinit var model: PhoneSettingsModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        container = DefaultAppContainer(BuildConfig.API_KEY)
        model = PhoneSettingsModel(container.apiRepository)
        setContent {
            TripWatchTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StopSelection(model = model, onChange = { }, label = "Origin")
                        StopSelection(model = model, onChange = { }, label = "Destination")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StopSelection(
    model: PhoneSettingsModel,
    onChange: (id: String) -> Unit,
    label: String
) {
    val state = model.stopFinderState
    var value by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    Column {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
        ) {
            TextField(
                // The `menuAnchor` modifier must be passed to the text field for correctness.
                modifier = Modifier.menuAnchor(),
                value = value,
                label = { Text(text = label) },
                onValueChange = {
                    value = it
                },
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        model.getStops(value)
                        expanded = true
                    }
                ),
                singleLine = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                colors = ExposedDropdownMenuDefaults.textFieldColors(),
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                if (state is StopFinderState.Success) {
                    state.response.locations.forEach {
                        DropdownMenuItem(
                            text = { Text(it.name) },
                            onClick = {
                                onChange(it.id)
                                expanded = false
                            },
                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "Stop"
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    TripWatchTheme {
    }
}