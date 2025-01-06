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
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.Wearable
import com.samleatherdale.tripwatch.common.network.AppContainer
import com.samleatherdale.tripwatch.common.util.getPermissionStatus
import com.samleatherdale.tripwatch.wear.RpcService
import com.samleatherdale.tripwatch.wear.WearApp
import com.samleatherdale.tripwatch.wear.ui.state.LocalRoute
import com.samleatherdale.tripwatch.wear.util.Preferences

class SettingsActivity : ComponentActivity() {
    private val preferences: Preferences by lazy { Preferences() }
    private lateinit var navController: NavHostController
    private lateinit var container: AppContainer
    private lateinit var model: SettingsViewModel
    private val fusedLocationClient: FusedLocationProviderClient by lazy {
        LocationServices.getFusedLocationProviderClient(this)
    }
    private val messageClient: MessageClient by lazy { Wearable.getMessageClient(this) }
    private val capabilityClient by lazy { Wearable.getCapabilityClient(this) }
    private val rpcService by lazy {
        RpcService(
            capabilityClient,
            messageClient,
            preferences,
            lifecycleScope,
            "Settings",
        ) { model.refreshPreferences() }
    }

    companion object {
        const val TAG = "WearSettingsActivity"
        const val EXTRA_START_DESTINATION = "startDestination"
        var createdInstances = 0
        var resumedInstances = 0
    }

    override fun onDestroy() {
        super.onDestroy()
        createdInstances--
        Log.v(TAG, "onDestroy ($createdInstances instances active)")

        messageClient.removeRpcService(rpcService)
        rpcService.sendCloseMessage()
    }

    override fun onPause() {
        super.onPause()
        resumedInstances--
        Log.v(TAG, "onPause ($resumedInstances instances active)")
    }

    override fun onResume() {
        super.onResume()
        resumedInstances++
        Log.v(TAG, "onResume ($resumedInstances instances active)")
    }

    private fun navigateFromIntent(intent: Intent, navigate: Boolean = false): SettingsScreenRoute {
        val start = intent.getStringExtra(EXTRA_START_DESTINATION)
        return start?.let {
            val route = SettingsScreenRoute.deserialize(it)
            if (navigate) {
                navController.navigate(route = route)
            }
            route
        } ?: SettingsScreenRoute.Landing
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createdInstances++
        Log.v(TAG, "onCreate ($createdInstances instances active)")

        val startRoute = navigateFromIntent(intent)
        container = AppContainer(this)

        addOnNewIntentListener { intent -> navigateFromIntent(intent, true) }
        messageClient.addRpcService(rpcService, "/")
        rpcService.sendWearHello(null)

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
            container = container,
            preferences = preferences,
            multiPermissionRequest = multiPermissionRequest,
            checkGps = { WearApp.getInstance().supportsGps() },
            checkLocationPermission = checkLocationPermission,
            notifyRpcUpdate = { rpcService.sendWearHello(null) },
            locationProvider = fusedLocationClient
        )


        setContent {
            navController = rememberSwipeDismissableNavController()
            LaunchedEffect(Unit) {
                navController.addOnDestinationChangedListener { _, _, _ ->
                    model.clearSearchedStops()
                }
            }
            CompositionLocalProvider(
                LocalRoute provides (navController.currentDestination?.route
                    ?: SettingsScreenRoute.Landing::class.qualifiedName.toString())
            ) {
                SettingsRouter(
                    navController = navController,
                    model = model,
                    startRoute = startRoute
                )
            }
        }
    }
}


