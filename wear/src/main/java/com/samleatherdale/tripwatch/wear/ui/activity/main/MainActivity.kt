/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter and
 * https://github.com/android/wear-os-samples/tree/main/ComposeAdvanced to find the most up to date
 * changes to the libraries and their usages.
 */

package com.samleatherdale.tripwatch.wear.ui.activity.main

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.CompositionLocalProvider
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavHostController
import androidx.wear.ambient.AmbientLifecycleObserver
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.Wearable
import com.google.android.horologist.annotations.ExperimentalHorologistApi
import com.google.android.horologist.data.WearDataLayerRegistry
import com.google.android.horologist.datalayer.watch.WearDataLayerAppHelper
import com.samleatherdale.tripwatch.common.data.AppContainer
import com.samleatherdale.tripwatch.common.util.getPermissionStatus
import com.samleatherdale.tripwatch.wear.AlarmBroadcastReceiver
import com.samleatherdale.tripwatch.wear.BuildConfig
import com.samleatherdale.tripwatch.wear.RpcService
import com.samleatherdale.tripwatch.wear.ui.activity.AmbientCallbackState
import com.samleatherdale.tripwatch.wear.ui.components.LocalRoute
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.util.Preferences
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    private val ambientCallbackState = AmbientCallbackState(
        onEnterAmbient = {
            model.disableTimer()
        },
        onExitAmbient = {
            model.enableTimerAndFetch(force = false)
        },
    )
    private val ambientObserver = AmbientLifecycleObserver(this, ambientCallbackState)

    private val preferences: Preferences by lazy { Preferences() }
    private lateinit var container: AppContainer
    private lateinit var navController: NavHostController
    private lateinit var model: TripViewModel

    private val messageClient: MessageClient by lazy { Wearable.getMessageClient(this) }
    private val capabilityClient by lazy { Wearable.getCapabilityClient(this) }

    @OptIn(ExperimentalHorologistApi::class)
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
            lifecycleScope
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

    @OptIn(ExperimentalHorologistApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        this.installSplashScreen()
        super.onCreate(savedInstanceState)

        // Global app init
        AlarmBroadcastReceiver.createAlarmChannel(this)
        lifecycleScope.launch {
            wearAppHelper.markActivityLaunchedOnce()
        }

        // Local activity init
        val singlePermissionRequest =
            registerForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { isGranted: Boolean ->
                model.permissionResult(isGranted)
            }

        messageClient.addRpcService(rpcService, "/")
        rpcService.sendWearHello(null)

        lifecycle.addObserver(ambientObserver)
        container = AppContainer(BuildConfig.API_KEY)

        val checkPermission = { permission: String ->
            getPermissionStatus(
                this,
                permission
            )
        }
        model = TripViewModel(
            container = container,
            preferences = preferences,
            ambientCallbackState = ambientCallbackState,
            singlePermissionRequest = singlePermissionRequest,
            checkPermission = checkPermission,
        )
        setContent {
            navController = rememberSwipeDismissableNavController()
            AppTheme {
                CompositionLocalProvider(
                    LocalRoute provides (navController.currentDestination?.route
                        ?: MainActivityRoute.Main.route)
                ) {
                    WearAppRouter(
                        startRoute = navigateFromIntent(intent),
                        model = model,
                        navHostController = navController
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        intent?.let { navigateFromIntent(it, true) }
    }

    private fun navigateFromIntent(intent: Intent, navigate: Boolean = false): String? {
        val start = intent.getStringExtra(EXTRA_START_DESTINATION)
        if (start != null) {
            if (navigate) {
                navController.navigate(route = start)
                // Manually force an ambient update
                ambientCallbackState.onUpdateAmbient()
            }
            return start
        }
        return null
    }

    override fun onResume() {
        super.onResume()
        Log.v(TAG, "onResume")
        val refreshed = model.refreshPreferences()
        val didClearTrip = model.clearStaleTrip()
        model.enableTimerAndFetch(force = refreshed || didClearTrip)
    }

    override fun onPause() {
        super.onPause()
        Log.v(TAG, "onPause")
        model.disableTimer()
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.v(TAG, "onDestroy")
        messageClient.removeRpcService(rpcService)
        rpcService.sendCloseMessage()
    }
}


