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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import androidx.wear.remote.interactions.RemoteActivityHelper
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.Wearable
import com.samleatherdale.tripwatch.common.data.AppContainer
import com.samleatherdale.tripwatch.common.data.DefaultAppContainer
import com.samleatherdale.tripwatch.common.icons.*
import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.model.MessagePayload
import com.samleatherdale.tripwatch.common.model.getTransportMode
import com.samleatherdale.tripwatch.common.theme.Orange850
import com.samleatherdale.tripwatch.phone.BuildConfig
import com.samleatherdale.tripwatch.phone.ui.components.TransportIcon
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme
import kotlinx.coroutines.*
import kotlinx.coroutines.guava.await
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
        model = PhoneSettingsModel(repo = container.apiRepository, sendRequest = ::sendRequest)
        setContent {
            TripWatchTheme {
                MainScreen(
                    model = model,
                    sendRequest = ::sendRequest,
                    onRemoteInstall = ::openPlayStoreOnWearable,
                    onLocalStore = ::openPlayStoreOnPhone,
                )
            }
        }
    }

    private fun sendRequest(path: String, byteArray: ByteArray) {
        lifecycleScope.launch {
            try {
                model.syncsInProgress++
                val nodes = capabilityClient
                    .getCapability(
                        MessagePayload.CAPABILITY_WEAR,
                        CapabilityClient.FILTER_REACHABLE
                    )
                    .await()
                    .nodes

                if (nodes.isEmpty()) {
                    throw CancellationException()
                } else {
                    // Send a message to all nodes in parallel
                    withTimeout(2000L) {
                        nodes.map { node ->
                            async {
                                try {
                                    messageClient.sendRequest(node.id, path, byteArray).await()
                                } catch (e: ApiException) {
                                    // Probably a timeout
                                    throw CancellationException()
                                }

                            }
                        }.awaitAll()
                    }

                    Log.d(TAG, "Phone sent $path")
                }

            } catch (cancellationException: CancellationException) {
                if (model.wearableConnected is ConnectedState.Initial) {
                    Toast.makeText(
                        applicationContext,
                        "Unable to connect to watch, check app is installed",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                model.wearableConnected = ConnectedState.Disconnected
                Log.w(TAG, "Sending RPC request to watch timed out: $cancellationException")
                throw cancellationException

            } catch (exception: Exception) {
                Log.e(TAG, "Sending RPC request to watch failed: $exception")
            } finally {
                model.syncsInProgress--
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
    sendRequest: (path: String, byteArray: ByteArray) -> Unit,
    onRemoteInstall: () -> Unit,
    onLocalStore: () -> Unit,
) {
    fun onConnect() {
        sendRequest(
            MessagePayload.START_ACTIVITY_PATH,
            byteArrayOf()
        )
    }
    // A surface container using the 'background' color from the theme
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (model.wearableConnected is ConnectedState.Connected) {
            ConnectedSettings(
                model = model,
                onConnect = ::onConnect,
            )
        } else {
            InitialMessage(
                model = model,
                onConnect = ::onConnect,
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
                imageVector = AppIcon,
                contentDescription = "App icon",
                tint = Orange850,
                modifier = Modifier.size(72.dp)
            )
        }

        Text(text = "Welcome to the TripWatch companion app.")
        Text(text = "This app allows you to remotely control settings of your watch app, such as searching for your origin and destination, right from your phone.")
        Text(text = "Get started by opening the TripWatch app on your WearOS watch, and then open the settings menu.")
        Button(modifier = Modifier.fillMaxWidth(), onClick = onConnect) {
            if (model.syncsInProgress > 0) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 1.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Icon(
                    imageVector = if (disconnected) WatchOff else Watch,
                    contentDescription = "Reverse",
                    modifier = buttonIconModifier
                )
            }

            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text(text = if (disconnected) "Reconnect to watch" else "Connect to watch")
        }
        OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = onRemoteInstall) {
            Icon(
                imageVector = Download,
                contentDescription = "Install app",
                modifier = buttonIconModifier
            )
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text(text = "Install app on watch")
        }
        OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = onLocalStore) {
            Icon(
                imageVector = Shop,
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
    onConnect: () -> Unit,
) {
    val wearableConnected = model.wearableConnected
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



        Text(text = "Watch settings", fontSize = 32.sp)

        StopSelection(
            state = model.fromState,
            placeholder = model.originStopName,
            onChange = { model.selectOrigin(it) },
            onSearch = { model.getStops(true, it) },
            label = "Origin"
        )
        StopSelection(
            state = model.toState,
            placeholder = model.destinationStopName,
            onChange = { model.selectDestination(it) },
            onSearch = { model.getStops(false, it) },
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun StopSelection(
    state: StopFinderState,
    placeholder: String,
    onChange: (stop: GenericStopFinderLocation) -> Unit,
    onSearch: (search: String) -> Unit,
    label: String
) {
    var value by remember { mutableStateOf(TextFieldValue("")) }
    var expanded by remember { mutableStateOf(false) }
    val doSearch = {
        onSearch(value.text)
        expanded = true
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
        ExposedDropdownMenuBox(
            modifier = Modifier.fillMaxWidth(),
            expanded = expanded,
            onExpandedChange = {
                expanded = it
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
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.exposedDropdownSize(matchTextFieldWidth = true)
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
                                        expanded = false
                                    },
                                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                                    leadingIcon = {
                                        val mode = getTransportMode(it.transportModes)
                                        if (mode != null) {
                                            TransportIcon(mode = mode)
                                        } else {
                                            Icon(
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
            }
        }
    }
}

const val previewDevice = Devices.NEXUS_5

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun InitialPreview() {
    TripWatchTheme(darkTheme = true) {
        MainScreen(
            model = MockPhoneSettingsModel(),
            sendRequest = { _, _ -> },
            onRemoteInstall = {},
            onLocalStore = {}
        )
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun ConnectedPreview() {
    TripWatchTheme(darkTheme = true) {
        MainScreen(
            model = MockPhoneSettingsModel(wearableConnected = ConnectedState.Connected()),
            sendRequest = { _, _ -> },
            onRemoteInstall = {},
            onLocalStore = {}
        )
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun SyncingPreview() {
    TripWatchTheme(darkTheme = true) {
        MainScreen(
            model = MockPhoneSettingsModel(
                wearableConnected = ConnectedState.Connected(),
                syncsInProgress = 1
            ),
            sendRequest = { _, _ -> },
            onRemoteInstall = {},
            onLocalStore = {}
        )
    }
}