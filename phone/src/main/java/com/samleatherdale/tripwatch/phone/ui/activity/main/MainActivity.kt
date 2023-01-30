package com.samleatherdale.tripwatch.phone.ui.activity.main

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.wear.remote.interactions.RemoteActivityHelper
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.Wearable
import com.samleatherdale.tripwatch.common.data.AppContainer
import com.samleatherdale.tripwatch.common.data.DefaultAppContainer
import com.samleatherdale.tripwatch.common.icons.CompareArrowsVert
import com.samleatherdale.tripwatch.common.icons.TripTime
import com.samleatherdale.tripwatch.common.icons.Watch
import com.samleatherdale.tripwatch.common.icons.WatchOff
import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.model.MessagePayload
import com.samleatherdale.tripwatch.common.model.getTransportMode
import com.samleatherdale.tripwatch.common.theme.Orange300
import com.samleatherdale.tripwatch.phone.BuildConfig
import com.samleatherdale.tripwatch.phone.ui.components.TransportIcon
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.cancellation.CancellationException

val buttonIconModifier = Modifier.size(24.dp)

class MainActivity : ComponentActivity() {
    private lateinit var container: AppContainer
    private lateinit var model: PhoneSettingsModel
    private val messageClient by lazy { Wearable.getMessageClient(this) }
    private val capabilityClient by lazy { Wearable.getCapabilityClient(this) }
    private val nodeClient by lazy { Wearable.getNodeClient(this) }
    private val remoteActivityHelper by lazy { RemoteActivityHelper(this) }


    override fun onResume() {
        super.onResume()
        Log.d(TAG, "Resuming...")
        messageClient.addListener(model)
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "Pausing...")
        messageClient.removeListener(model)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        container = DefaultAppContainer(BuildConfig.API_KEY)
        model = PhoneSettingsModel(repo = container.apiRepository, sendMessage = ::sendMessage)
        setContent {
            TripWatchTheme {
                MainScreen(
                    model = model,
                    sendMessage = ::sendMessage,
                    onRemoteInstall = ::openPlayStoreOnWearable,
                    onLocalStore = ::openPlayStoreOnPhone,
                )
            }
        }
    }

    private fun sendMessage(path: String, byteArray: ByteArray) {
        lifecycleScope.launch {
            try {
                val nodes = capabilityClient
                    .getCapability(
                        MessagePayload.CAPABILITY_WEAR,
                        CapabilityClient.FILTER_REACHABLE
                    )
                    .await()
                    .nodes

                if (nodes.isEmpty()) {
                    model.wearableConnected = ConnectedState.Disconnected
                } else {

                    // Send a message to all nodes in parallel
                    nodes.map { node ->
                        async {
                            messageClient.sendMessage(node.id, path, byteArray)
                                .await()
                        }
                    }.awaitAll()

                    Log.d(TAG, "Phone sent $path")
//                    if (path === MessagePayload.PATH_PHONE_HELLO) {
//                        model.wearableConnected === ConnectedState.CONNECTED
//                    }
                }

            } catch (cancellationException: CancellationException) {
                model.wearableConnected = ConnectedState.Disconnected
                throw cancellationException
            } catch (exception: Exception) {
                Log.d(TAG, "Starting activity failed: $exception")
            }
        }
    }

    private fun openPlayStoreOnPhone() {
        val intent = Intent(Intent.ACTION_VIEW)
            .setData(Uri.parse(PLAY_STORE_APP_URI))

        try {
            startActivity(intent)
        } catch (throwable: Throwable) {
            Toast.makeText(
                this@MainActivity,
                "Unable to launch Play Store on phone",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun openPlayStoreOnWearable() {
        val intent = Intent(Intent.ACTION_VIEW)
            .addCategory(Intent.CATEGORY_BROWSABLE)
            .setData(Uri.parse(PLAY_STORE_APP_URI))


        val handler = CoroutineExceptionHandler { _, exception ->
            Log.e(TAG, exception.toString())
        }
        lifecycleScope.launch(handler) {
            try {
                val connectedNodes = nodeClient.connectedNodes.await()

                connectedNodes.map { node ->
                    async {
                        remoteActivityHelper
                            .startRemoteActivity(
                                targetIntent = intent,
                                targetNodeId = node.id
                            )
                            .await()
                    }
                }.awaitAll()

                Toast.makeText(
                    this@MainActivity,
                    "Opening Play Store on watch",
                    Toast.LENGTH_SHORT
                ).show()
            } catch (cancellationException: CancellationException) {
                // Request was cancelled normally
            } catch (throwable: Throwable) {
                Toast.makeText(
                    this@MainActivity,
                    "Unable to launch Play Store on watch",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    companion object {
        const val TAG = "PhoneMainActivity"
        const val PLAY_STORE_APP_URI = "market://details?id=com.samleatherdale.tripwatch"
    }
}

@Composable
fun MainScreen(
    model: PhoneSettingsModelInterface,
    sendMessage: (path: String, byteArray: ByteArray) -> Unit,
    onRemoteInstall: () -> Unit,
    onLocalStore: () -> Unit,
) {
    // A surface container using the 'background' color from the theme
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (model.wearableConnected is ConnectedState.Connected) {
            ConnectedSettings(
                model = model,
                connectedState = model.wearableConnected as ConnectedState.Connected
            )
        } else {
            InitialMessage(
                model = model,
                onConnect = {
                    sendMessage(
                        MessagePayload.PATH_PHONE_HELLO,
                        byteArrayOf()
                    )
                },
                onRemoteInstall = onRemoteInstall,
                onLocalStore = onLocalStore
            )
        }
    }
}

@Composable
fun InitialMessage(
    model: PhoneSettingsModelInterface,
    onConnect: () -> Unit,
    onRemoteInstall: () -> Unit,
    onLocalStore: () -> Unit,
) {
    val disconnected = model.wearableConnected is ConnectedState.Disconnected
    Column(
        modifier = Modifier.padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = TripTime,
                contentDescription = "App icon",
                tint = Orange300,
                modifier = Modifier.size(72.dp)
            )
        }

        Text(text = "Welcome to the TripWatch Companion app.")
        Text(text = "This app allows you to remotely control settings of your watch app, such as searching for your origin and destination, right from your phone.")
        Text(text = "Get started by opening the TripWatch app on your WearOS watch, and then enter the settings menu.")
        Button(modifier = Modifier.fillMaxWidth(), onClick = onConnect) {
            Icon(
                imageVector = if (disconnected) WatchOff else Watch,
                contentDescription = "Reverse",
                modifier = buttonIconModifier
            )
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text(text = if (disconnected) "Reconnect to watch" else "Connect to watch")
        }
        OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = onRemoteInstall) {
            Icon(
                imageVector = Watch,
                contentDescription = "Install app",
                modifier = buttonIconModifier
            )
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text(text = "Install app on watch")
        }
        OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = onLocalStore) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Open Play Store",
                modifier = buttonIconModifier
            )
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text(text = "Open app in Play Store")
        }
    }
}

@Composable
fun ConnectedSettings(
    model: PhoneSettingsModelInterface,
    connectedState: ConnectedState.Connected,
) {
    Column(
        modifier = Modifier.padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(onClick = { model.reverseStops() }) {
            Icon(
                imageVector = CompareArrowsVert,
                contentDescription = "Reverse",
                modifier = buttonIconModifier
            )
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text(text = "Reverse trip")
        }
        StopSelection(
            state = model.fromState,
            timestamp = connectedState.timestamp,
            placeholder = model.originStopName,
            onChange = { model.selectOrigin(it) },
            onSearch = { model.getStops(true, it) },
            label = "Origin"
        )
        StopSelection(
            state = model.toState,
            timestamp = connectedState.timestamp,
            placeholder = model.destinationStopName,
            onChange = { model.selectDestination(it) },
            onSearch = { model.getStops(false, it) },
            label = "Destination"
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun StopSelection(
    state: StopFinderState,
    placeholder: String,
    timestamp: String,
    onChange: (stop: GenericStopFinderLocation) -> Unit,
    onSearch: (search: String) -> Unit,
    label: String
) {
    var value by remember(timestamp) { mutableStateOf("") }
    var expanded by remember(timestamp) { mutableStateOf(false) }
    var doSearch = {
        onSearch(value)
        expanded = true
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Text(text = "$label: ", fontWeight = FontWeight.Bold)
            Text(text = placeholder)
        }
        ExposedDropdownMenuBox(
            modifier = Modifier.fillMaxWidth(),
            expanded = expanded,
            onExpandedChange = {
                // Only allow us to expand the menu, don't let it be done automatically
                if (!it) {
                    expanded = false
                }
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
            if (state is StopFinderState.Success) {
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                ) {
                    state.response.locations.forEach {
                        DropdownMenuItem(
                            text = { Text(it.name) },
                            onClick = {
                                onChange(it)
                                expanded = false
                            },
                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                            leadingIcon = {
                                val mode = getTransportMode(it.transportModes)
                                if (mode != null) {
                                    TransportIcon(mode = mode)
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = "Stop"
                                    )
                                }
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
private fun InitialPreview() {
    TripWatchTheme(darkTheme = true) {
        MainScreen(
            model = MockPhoneSettingsModel(),
            sendMessage = { _, _ -> },
            onRemoteInstall = {},
            onLocalStore = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ConnectedPreview() {
    TripWatchTheme(darkTheme = true) {
        MainScreen(
            model = MockPhoneSettingsModel(wearableConnected = ConnectedState.Connected()),
            sendMessage = { _, _ -> },
            onRemoteInstall = {},
            onLocalStore = {}
        )
    }
}