package com.samleatherdale.tripwatch.phone.ui.activity.main

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import androidx.wear.remote.interactions.RemoteActivityHelper
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.Wearable
import com.samleatherdale.tripwatch.common.data.AppContainer
import com.samleatherdale.tripwatch.common.data.DefaultAppContainer
import com.samleatherdale.tripwatch.common.model.MessagePayload
import com.samleatherdale.tripwatch.common.util.getPermissionStatus
import com.samleatherdale.tripwatch.phone.BuildConfig
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme
import kotlinx.coroutines.*
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.cancellation.CancellationException

class MainActivity : ComponentActivity() {
    private lateinit var container: AppContainer
    private lateinit var model: PhoneSettingsModel
    private lateinit var fusedLocationClient: FusedLocationProviderClient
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

        val checkGps = { packageManager.hasSystemFeature(PackageManager.FEATURE_LOCATION_GPS) }
        val checkLocationPermission = {
            getPermissionStatus(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        }
        val openAppOps = {
            startActivity(Intent().apply {
                action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                data = Uri.fromParts("package", packageName, null)
            })
        }

        model = PhoneSettingsModel(
            repo = container.apiRepository,
            sendRequest = ::sendRequest,
            checkGps = checkGps,
            checkLocationPermission = checkLocationPermission,
            locationProvider = fusedLocationClient,
            openAppOps = openAppOps,
            locationPermissionRequest = locationPermissionRequest
        )

        setContent {
            TripWatchTheme {
                PhoneRouter(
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

