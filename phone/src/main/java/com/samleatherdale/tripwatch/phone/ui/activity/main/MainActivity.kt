package com.samleatherdale.tripwatch.phone.ui.activity.main

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.Wearable
import com.google.android.horologist.data.WearDataLayerRegistry
import com.google.android.horologist.datalayer.phone.PhoneDataLayerAppHelper
import com.samleatherdale.tripwatch.common.model.MessagePayload
import com.samleatherdale.tripwatch.common.network.AppContainer
import com.samleatherdale.tripwatch.phone.BuildConfig
import com.samleatherdale.tripwatch.phone.PhoneApp
import com.samleatherdale.tripwatch.phone.R
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme
import com.samleatherdale.tripwatch.phone.util.PhoneAppUpdateHelper
import com.samleatherdale.tripwatch.phone.util.recordException
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.seconds

class MainActivity : ComponentActivity() {
    private lateinit var container: AppContainer
    private lateinit var model: PhoneSettingsModel
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var navController: NavController
    private val messageClient by lazy { Wearable.getMessageClient(this) }
    private val capabilityClient by lazy { Wearable.getCapabilityClient(this) }

    private var pingWatchJob: Job? = null
    private val sendRequestMutex = Mutex()
    private val appUpdateHelper by lazy {
        PhoneAppUpdateHelper(
            context = this,
            onUpdateDownloaded = {
                Toast.makeText(
                    this,
                    getString(R.string.toast_update_downloaded),
                    Toast.LENGTH_LONG,
                ).show()
            },
        )
    }
    private val appUpdateLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode != RESULT_OK) {
            Log.d(TAG, "In-app update flow ended with resultCode=${result.resultCode}")
        }
    }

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
        appUpdateHelper.registerListener()
        pingWatch()
        lifecycleScope.launch {
            appUpdateHelper.checkForUpdate(appUpdateLauncher)
        }
    }

    private fun pingWatch() {
        pingWatchJob?.cancel()
        pingWatchJob = lifecycleScope.launch {
            if (model.wearableConnected is ConnectedState.Connected) {
                sendRequest(MessagePayload.PhonePing.path, byteArrayOf(), false)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "Pausing...")
        messageClient.removeListener(model)
        appUpdateHelper.unregisterListener()
        pingWatchJob?.cancel()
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
        WindowCompat.enableEdgeToEdge(window)

        addOnNewIntentListener { intent -> handleIntent(intent, false) }

        container = AppContainer(this)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        val openFileRequest = registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->
            if (uri != null) {
                handleLocalImport(uri)
            }
        }

        val checkGps = { PhoneApp.getInstance().supportsGps() }

        model = PhoneSettingsModel(
            container = container,
            sendRequest = { path, byteArray, callback ->
                sendRequest(path, byteArray, true, callback = callback)
            },
            checkGps = checkGps,
            locationProvider = fusedLocationClient,
            onConnectedStateChange = { connectedState ->
                if (connectedState !is ConnectedState.Connected) {
                    // If we disconnect, go back to the landing screen
                    navController.goBackToLandingScreen()
                }
                // Otherwise, if we're connected, and still on the landing screen, go to manage trips
                else if (navController.currentDestination?.hasRoute<PhoneRoute.LandingScreen>() == true) {
                    navController.navigate(route = PhoneRoute.ManageTrips)
                }
            },
            sendAutoConnectRequest = { path, byteArray, callback ->
                sendRequest(
                    path = path,
                    byteArray = byteArray,
                    showSyncInProgress = true,
                    silentOnTimeout = true,
                    callback = callback,
                )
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
                    // Need padding one level down so the background colour from above fills under the padding
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .safeDrawingPadding()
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
                                navController = localNavController,
                                model = model,
                                onRemoteInstall = ::openPlayStoreOnWearable,
                                isPhoneUpdateAvailable = appUpdateHelper.isUpdateAvailable,
                                isPhoneUpdateDownloaded = appUpdateHelper.isUpdateDownloaded,
                                onUpdatePhone = {
                                    appUpdateHelper.startUpdateOrOpenPlayStore(appUpdateLauncher)
                                },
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
                                    customTabIntent.launchUrl(this@MainActivity, Uri.parse(url))
                                }
                            )
                        }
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
            navController.navigate(route = PhoneRoute.ImportTripsSelect)
        }
    }

    private fun handleRemoteImport(uri: String, initial: Boolean) {
        if (initial) {
            model.startDestination = PhoneRoute.ImportTripsSelect
        } else {
            navController.navigate(route = PhoneRoute.ImportTripsStart)
        }
        model.importRemoteFile(uri)
    }

    private fun sendRequest(
        path: String,
        byteArray: ByteArray,
        showSyncInProgress: Boolean = true,
        silentOnTimeout: Boolean = false,
        callback: ((bytes: ByteArray) -> Unit)? = null
    ): Job {
        return lifecycleScope.launch {
            try {
                if (showSyncInProgress) {
                    model.syncsInProgress++
                }
                sendRequestMutex.withLock {
                    val nodes = capabilityClient
                        .getCapability(
                            MessagePayload.Capability.WEAR,
                            CapabilityClient.FILTER_REACHABLE
                        )
                        .await()
                        .nodes

                    if (nodes.isEmpty()) {
                        Log.w(TAG, "No nodes available to send request to")
                        throw RequestTimeoutException("No nodes available")
                    } else {
                        Log.d(TAG, "Phone sent $path")
                        // Send a message to all nodes in parallel
                        withTimeout(10.seconds) {
                            nodes.map { node ->
                                async {
                                    try {
                                        val response =
                                            messageClient.sendRequest(node.id, path, byteArray).await()
                                        Log.d(TAG, "Phone received response for $path")
                                        callback?.invoke(response)
                                    } catch (e: ApiException) {
                                        throw if (e.status.statusCode == Status.RESULT_TIMEOUT.statusCode) {
                                            RequestTimeoutException("Watch request timed out")
                                        } else e
                                    }

                                }
                            }.awaitAll()
                        }
                    }
                }

            } catch (cancellationException: TimeoutCancellationException) {
                handleWatchTimeout(cancellationException, silentOnTimeout)
            } catch (requestTimeout: RequestTimeoutException) {
                handleWatchTimeout(requestTimeout, silentOnTimeout)
            } catch (cancellationException: CancellationException) {
                Log.d(TAG, "Cancelled RPC request $path: $cancellationException")
                throw cancellationException
            } catch (exception: Exception) {
                recordException(exception)
                Log.e(TAG, "Sending RPC request to watch failed: $exception")
            } finally {
                if (showSyncInProgress) {
                    model.syncsInProgress = (model.syncsInProgress - 1).coerceAtLeast(0)
                }
            }
        }
    }

    private fun handleWatchTimeout(cause: Exception, silentOnTimeout: Boolean = false) {
        if (silentOnTimeout && model.wearableConnected is ConnectedState.Initial) {
            Log.w(TAG, "Auto-connect RPC request to watch timed out silently: $cause")
            return
        }
        if (model.wearableConnected !is ConnectedState.Disconnected) {
            Toast.makeText(
                applicationContext,
                getString(R.string.toast_unable_to_connect_watch).takeIf {
                    model.wearableConnected is ConnectedState.Initial
                } ?: getString(R.string.toast_app_disconnected_watch),
                Toast.LENGTH_SHORT
            ).show()
        }
        model.setConnectedState(ConnectedState.Disconnected)
        Log.w(TAG, "Sending RPC request to watch timed out: $cause")
    }

    private class RequestTimeoutException(message: String) : Exception(message)

    private fun openPlayStoreOnWearable() {
        lifecycleScope.async {
            try {
                val connectedNodes = appHelper.connectedNodes()
                val installResults = connectedNodes.map { node ->
                    appHelper.installOnNode(node.id)
                }
                when (playStoreOnWatchToast(connectedNodes.size, installResults)) {
                    PlayStoreOnWatchToast.NoWatchConnected -> Toast.makeText(
                        this@MainActivity,
                        getString(R.string.toast_no_watch_connected),
                        Toast.LENGTH_SHORT
                    ).show()

                    PlayStoreOnWatchToast.Opening -> Toast.makeText(
                        this@MainActivity,
                        getString(R.string.toast_opening_play_store_watch),
                        Toast.LENGTH_SHORT
                    ).show()

                    PlayStoreOnWatchToast.UnableToLaunch -> Toast.makeText(
                        this@MainActivity,
                        getString(R.string.toast_unable_to_launch_play_store_watch),
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (_: CancellationException) {
                // Request was cancelled normally
            } catch (e: Throwable) {
                recordException(e)
                Log.e(TAG, "Error opening Play Store on watch", e)
                Toast.makeText(
                    this@MainActivity,
                    getString(R.string.toast_unable_to_launch_play_store_watch),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    companion object {
        const val TAG = "PhoneMainActivity"
    }
}

