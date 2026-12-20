/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter and
 * https://github.com/android/wear-os-samples/tree/main/ComposeAdvanced to find the most up to date
 * changes to the libraries and their usages.
 */

package com.samleatherdale.tripwatch.wear.ui.activity.main

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavHostController
import androidx.wear.ambient.AmbientLifecycleObserver
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.Wearable
import com.google.android.horologist.compose.ambient.AmbientAware
import com.google.android.horologist.data.WearDataLayerRegistry
import com.google.android.horologist.datalayer.watch.WearDataLayerAppHelper
import com.samleatherdale.tripwatch.common.network.AppContainer
import com.samleatherdale.tripwatch.common.util.getPermissionStatus
import com.samleatherdale.tripwatch.wear.AlarmBroadcastReceiver
import com.samleatherdale.tripwatch.wear.BackgroundRefreshWorker
import com.samleatherdale.tripwatch.wear.RpcService
import com.samleatherdale.tripwatch.wear.ui.state.LocalRoute
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.util.Preferences
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    private val ambientObserver =
        AmbientLifecycleObserver(this, object : AmbientLifecycleObserver.AmbientLifecycleCallback {
            override fun onEnterAmbient(ambientDetails: AmbientLifecycleObserver.AmbientDetails) {
                model.disableTimer()
            }

            override fun onExitAmbient() {
                model.enableTimerAndFetch(force = false)
            }
        })

    private val preferences: Preferences by lazy { Preferences() }
    private lateinit var container: AppContainer
    private lateinit var navController: NavHostController
    private lateinit var model: TripViewModel
    private var pendingRoute by mutableStateOf<MainActivityRoute?>(null)

    private val messageClient: MessageClient by lazy { Wearable.getMessageClient(this) }
    private val capabilityClient by lazy { Wearable.getCapabilityClient(this) }

    private val wearAppHelper by lazy {
        WearDataLayerAppHelper(
            this,
            WearDataLayerRegistry.fromContext(this, lifecycleScope),
            lifecycleScope
        )
    }
    private val rpcService by lazy {
        RpcService(
            capabilityClient,
            messageClient,
            preferences,
            lifecycleScope,
            "Main"
        ) {
            if (model.refreshPreferences()) {
                model.getTrips()
            }
        }
    }

    companion object {
        const val TAG = "MainActivity"
        const val EXTRA_START_DESTINATION = "startDestination"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        this.installSplashScreen()
        super.onCreate(savedInstanceState)

        // Global app init
        AlarmBroadcastReceiver.createAlarmChannel(this)
        BackgroundRefreshWorker.scheduleOrCancel(preferences.getRefreshInterval())
        lifecycleScope.launch {
            wearAppHelper.markActivityLaunchedOnce()
        }

        // Local activity init
        addOnNewIntentListener { intent -> navigateFromIntent(intent, true) }

        val singlePermissionRequest =
            registerForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { isGranted: Boolean ->
                model.permissionResult(isGranted)
            }

        messageClient.addRpcService(rpcService, "/")
        rpcService.sendWearHello(null)

        lifecycle.addObserver(ambientObserver)
        container = AppContainer(this)

        val checkPermission = { permission: String ->
            getPermissionStatus(
                this,
                permission
            )
        }
        model = TripViewModel(
            container = container,
            preferences = preferences,
            singlePermissionRequest = singlePermissionRequest,
            checkPermission = checkPermission,
            notifyRpcUpdate = { rpcService.sendWearHello(null) }
        )
        setContent {
            navController = rememberSwipeDismissableNavController()
            AppTheme {
                CompositionLocalProvider(
                    LocalRoute provides (navController.currentDestination?.route
                        ?: MainActivityRoute.Main::class.qualifiedName.toString())
                ) {
                    AmbientAware { ambientUpdate ->
                        WhatsNewModal()
                        WearAppRouter(
                            startRoute = navigateFromIntent(intent),
                            model = model,
                            navHostController = navController
                        )
                        LaunchedEffect(pendingRoute) {
                            val route = pendingRoute ?: return@LaunchedEffect
                            pendingRoute = null
                            navController.navigate(route) {
                                launchSingleTop = true
                            }
                        }
                    }
                }
            }
        }
    }

    private fun navigateFromIntent(intent: Intent, navigate: Boolean = false): MainActivityRoute? {
        val start = intent.getStringExtra(EXTRA_START_DESTINATION)
        return start?.let {
            val route = MainActivityRoute.deserialize(it)
            if (navigate) {
                pendingRoute = route
            }
            route
        }
    }

    override fun onResume() {
        super.onResume()

        val refreshed = model.refreshPreferences()
        val didClearTrip = model.clearStaleTrip()
        model.enableTimerAndFetch(force = refreshed || didClearTrip)
    }

    override fun onPause() {
        super.onPause()

        model.disableTimer()
    }

    override fun onDestroy() {
        super.onDestroy()

        messageClient.removeRpcService(rpcService)
    }
}


