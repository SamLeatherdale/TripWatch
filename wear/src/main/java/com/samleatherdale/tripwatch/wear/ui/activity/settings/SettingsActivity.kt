package com.samleatherdale.tripwatch.wear.ui.activity.settings

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavHostController
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.Wearable
import com.samleatherdale.tripwatch.common.data.AppContainer
import com.samleatherdale.tripwatch.common.data.DefaultAppContainer
import com.samleatherdale.tripwatch.common.model.MessagePayload
import com.samleatherdale.tripwatch.common.util.getPermissionStatus
import com.samleatherdale.tripwatch.wear.WearApp
import com.samleatherdale.tripwatch.wear.BuildConfig
import com.samleatherdale.tripwatch.wear.ui.components.LocalRoute
import com.samleatherdale.tripwatch.wear.util.Preferences
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.cancellation.CancellationException

class SettingsActivity : ComponentActivity() {
    private lateinit var preferences: Preferences
    private lateinit var navController: NavHostController
    private lateinit var container: AppContainer
    private lateinit var model: SettingsViewModel
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var messageClient: MessageClient
    private val capabilityClient by lazy { Wearable.getCapabilityClient(this) }

    companion object {
        const val TAG = "WearSettingsActivity"
        const val EXTRA_START_DESTINATION = "startDestination"
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        intent?.let { navigateFromIntent(it, true) }
    }

    override fun onDestroy() {
        super.onDestroy()
        messageClient.removeRpcService(model)
        Log.v(TAG, "onDestroy")
        sendMessage(MessagePayload.PATH_WEAR_CLOSE, byteArrayOf(), null)
    }

    private fun navigateFromIntent(intent: Intent, navigate: Boolean = false): String {
        val start = intent.getStringExtra(EXTRA_START_DESTINATION)
        if (start != null) {
            if (navigate) {
                navController.navigate(route = start)
            }
            return start
        }
        return SettingsScreenRoute.Landing.route
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val startRoute = navigateFromIntent(intent)
        container = DefaultAppContainer(BuildConfig.API_KEY)
        preferences = Preferences()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        messageClient = Wearable.getMessageClient(this)

        val multiPermissionRequest = registerForActivityResult(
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

        val checkLocationPermission = {
            getPermissionStatus(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        }

        model = SettingsViewModel(
            startRoute = startRoute,
            repo = container.apiRepository,
            preferences = preferences,
            multiPermissionRequest = multiPermissionRequest,
            checkGps = { WearApp.getInstance().supportsGps() },
            checkLocationPermission = checkLocationPermission,
            sendMessage = ::sendMessage,
            locationProvider = fusedLocationClient
        )
        messageClient.addRpcService(model, "/")
        model.sendWearHello(null)


        setContent {
            navController = rememberSwipeDismissableNavController()
            LaunchedEffect(Unit) {
                navController.addOnDestinationChangedListener { _, _, _ ->
                    model.clearSearchedStops()
                }
            }
            CompositionLocalProvider(
                LocalRoute provides (navController.currentDestination?.route
                    ?: SettingsScreenRoute.Landing.route)
            ) {
                SettingsRouter(
                    navController = navController,
                    model = model,
                    onClose = {
                        finish()
                    }
                )
            }
        }
    }

    private fun sendMessage(path: String, byteArray: ByteArray, nodeId: String?) {
        lifecycleScope.launch {
            try {
                val nodeIds = if (nodeId != null) listOf(nodeId) else {
                    capabilityClient
                        .getCapability(
                            MessagePayload.CAPABILITY_MOBILE,
                            CapabilityClient.FILTER_REACHABLE
                        )
                        .await()
                        .nodes.map { node -> node.id }
                }
                Log.d(TAG, nodeIds.toString())

                if (nodeIds.isNotEmpty()) {
                    // Send a message to all nodes in parallel
                    nodeIds.map { id ->
                        async {
                            messageClient.sendMessage(id, path, byteArray)
                                .await()
                        }
                    }.awaitAll()

                    Log.d(TAG, "Watch hello requests sent successfully")
                }
            } catch (cancellationException: CancellationException) {
                throw cancellationException
            } catch (exception: Exception) {
                Log.d(TAG, "Starting activity failed: $exception")
            }
        }
    }
}


