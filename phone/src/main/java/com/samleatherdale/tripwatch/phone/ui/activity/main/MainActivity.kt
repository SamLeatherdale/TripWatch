package com.samleatherdale.tripwatch.phone.ui.activity.main

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.Wearable
import com.google.android.horologist.annotations.ExperimentalHorologistApi
import com.google.android.horologist.data.WearDataLayerRegistry
import com.google.android.horologist.datalayer.phone.PhoneDataLayerAppHelper
import com.samleatherdale.tripwatch.common.data.AppContainer
import com.samleatherdale.tripwatch.common.model.MessagePayload
import com.samleatherdale.tripwatch.common.util.getPermissionStatus
import com.samleatherdale.tripwatch.phone.BuildConfig
import com.samleatherdale.tripwatch.phone.PhoneApp
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme
import kotlinx.coroutines.*
import kotlinx.coroutines.tasks.await
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.coroutines.cancellation.CancellationException

@OptIn(ExperimentalHorologistApi::class)
class MainActivity : ComponentActivity() {
    private lateinit var container: AppContainer
    private lateinit var model: PhoneSettingsModel
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var navController: NavController
    private val messageClient by lazy { Wearable.getMessageClient(this) }
    private val capabilityClient by lazy { Wearable.getCapabilityClient(this) }

    private var startDestination = PhoneRoute.LandingScreen.route
    private var pingWatchJob: Job? = null

    @OptIn(ExperimentalHorologistApi::class)
    private val appHelper by lazy {
        PhoneDataLayerAppHelper(
            this,
            WearDataLayerRegistry.fromContext(this, lifecycleScope)
        )
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "Resuming...")
        messageClient.addListener(model)
        schedulePingWatch()
    }

    private fun schedulePingWatch() {
        pingWatchJob?.cancel()
        pingWatchJob = lifecycleScope.launch {
            delay(5000)
            if (model.wearableConnected is ConnectedState.Connected) {
                sendRequest(MessagePayload.PATH_PHONE_PING, byteArrayOf(), false)
            }
            schedulePingWatch()
        }
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "Pausing...")
        messageClient.removeListener(model)
        pingWatchJob?.cancel()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        intent?.let {
            handleIntent(it, false)
        }
    }

    private fun handleIntent(intent: Intent, initial: Boolean) {
        if (intent.action == "com.samleatherdale.tripwatch.action.IMPORT") {
            val url = intent.getStringExtra("url")
            if (url != null) {
                handleRemoteImport(url, initial)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        this.installSplashScreen()
        super.onCreate(savedInstanceState)

        container = AppContainer(BuildConfig.API_KEY)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        val locationPermissionRequest = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            when {
                permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false) -> {
                    model.permissionResult(true)
                }

                permissions.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false) -> {
                    model.permissionResult(true)
                }

                else -> {
                    Toast.makeText(this, "Location permission denied!", Toast.LENGTH_SHORT).show()
                    model.permissionResult(false)
                }
            }
        }

        val openFileRequest = registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->
            if (uri != null) {
                handleLocalImport(uri)
            }
        }

        val checkGps = { PhoneApp.getInstance().supportsGps() }
        val checkLocationPermission = {
            getPermissionStatus(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        }

        model = PhoneSettingsModel(
            container = container,
            sendRequest = { path, byteArray, callback ->
                sendRequest(path, byteArray, true, callback)
            },
            checkGps = checkGps,
            checkLocationPermission = checkLocationPermission,
            locationProvider = fusedLocationClient,
            locationPermissionRequest = locationPermissionRequest,
            onConnectedStateChange = { connectedState ->
                if (connectedState is ConnectedState.Disconnected) {
                    navController.navigate(route = PhoneRoute.LandingScreen.route)
                } else if (navController.currentDestination?.route == PhoneRoute.LandingScreen.route) {
                    navController.navigate(route = PhoneRoute.ManageTrips.route)
                }
            },
        )

        handleIntent(intent, true)

        setContent {
            val localNavController = rememberNavController()
            navController = localNavController
            TripWatchTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CheckSupportsWear(
                        doCheck = suspend {
                            capabilityClient.getAllCapabilities(
                                CapabilityClient.FILTER_REACHABLE
                            ).await()
                        },
                        onExit = { this@MainActivity.finish() }
                    ) {
                        WhatsNewModal()
                        PhoneRouter(
                            startDestination = startDestination,
                            navController = localNavController,
                            model = model,
                            sendRequest = ::sendRequest,
                            onRemoteInstall = ::openPlayStoreOnWearable,
                            appHelper = appHelper,
                            onPickFileLocal = {
                                // Dropbox doesn't support specific MIME types, so we'll just use */*
                                openFileRequest.launch("*/*")
                            },
                            onPickFileWeb = {
                                val url =
                                    "https://tripwatch.samleatherdale.com/import" + ("?debug".takeIf {
                                        BuildConfig.DEBUG
                                    } ?: "")
                                val customTabIntent = CustomTabsIntent.Builder()
                                    .setShareState(CustomTabsIntent.SHARE_STATE_OFF)
                                    .build()
                                customTabIntent.launchUrl(this, Uri.parse(url))
                            }
                        )
                    }
                }
            }
        }
    }

    private fun handleLocalImport(uri: Uri) {
        val stringBuilder = StringBuilder()
        contentResolver.openInputStream(uri)?.use { inputStream ->
            BufferedReader(InputStreamReader(inputStream)).use { reader ->
                var line: String? = reader.readLine()
                while (line != null) {
                    stringBuilder.append(line)
                    line = reader.readLine()
                }
            }
        }
        if (model.importFile(stringBuilder.toString())) {
            navController.navigate(route = PhoneRoute.ImportTripsSelect.route)
        }
    }

    private fun handleRemoteImport(uri: String, initial: Boolean) {
        if (initial) {
            startDestination = PhoneRoute.ImportTripsSelect.route
        } else {
            navController.navigate(route = PhoneRoute.ImportTripsStart.route)
        }
        model.importRemoteFile(uri)
    }

    private fun sendRequest(
        path: String,
        byteArray: ByteArray,
        showSyncInProgress: Boolean = true,
        callback: ((bytes: ByteArray) -> Unit)? = null
    ) {
        lifecycleScope.launch {
            try {
                if (showSyncInProgress) {
                    model.syncsInProgress++
                }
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
                                    val response =
                                        messageClient.sendRequest(node.id, path, byteArray).await()
                                    callback?.invoke(response)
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
                if (model.wearableConnected !is ConnectedState.Disconnected) {
                    Toast.makeText(
                        applicationContext,
                        "Unable to connect to watch, check app is installed".takeIf {
                            model.wearableConnected is ConnectedState.Initial
                        } ?: "App disconnected from watch",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                model.setConnectedState(ConnectedState.Disconnected)
                Log.w(TAG, "Sending RPC request to watch timed out: $cancellationException")
                throw cancellationException

            } catch (exception: Exception) {
                Log.e(TAG, "Sending RPC request to watch failed: $exception")
            } finally {
                if (showSyncInProgress) {
                    model.syncsInProgress--
                }
            }
        }
    }

    private fun openPlayStoreOnWearable() {
        @Suppress("DeferredResultUnused") // Exception handling is done in the async block
        lifecycleScope.async {
            try {
                val connectedNodes = appHelper.connectedNodes()
                connectedNodes.forEach { node -> appHelper.installOnNode(node.id) }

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
    }
}

