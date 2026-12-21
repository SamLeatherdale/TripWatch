package com.samleatherdale.tripwatch.phone.util

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.gms.tasks.Tasks
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallState
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35])
class PhoneAppUpdateHelperTest {
    private lateinit var context: Context
    private lateinit var appUpdateManager: AppUpdateManager
    private lateinit var launcher: ActivityResultLauncher<IntentSenderRequest>

    @Before
    fun setUp() {
        mockkStatic(Log::class)
        every { Log.d(any(), any()) } returns 0
        every { Log.w(any(), any<String>()) } returns 0
        context = mockk(relaxed = true)
        appUpdateManager = mockk(relaxed = true)
        launcher = mockk(relaxed = true)
    }

    @After
    fun tearDown() {
        unmockkStatic(Log::class)
    }

    @Test
    fun checkForUpdate_whenDownloaded_setsFlagsAndCompletesWithoutRelaunchingFlow() = runTest {
        val info = mockk<AppUpdateInfo> {
            every { updateAvailability() } returns UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
            every { installStatus() } returns InstallStatus.DOWNLOADED
            every { isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) } returns true
        }
        every { appUpdateManager.appUpdateInfo } returns Tasks.forResult(info)
        every { appUpdateManager.completeUpdate() } returns Tasks.forResult(null)

        val helper = PhoneAppUpdateHelper(context, appUpdateManager)
        helper.checkForUpdate(launcher)

        assertTrue(helper.isUpdateDownloaded)
        assertTrue(helper.isUpdateAvailable)
        verify(exactly = 0) { appUpdateManager.startUpdateFlowForResult(any(), any<ActivityResultLauncher<IntentSenderRequest>>(), any()) }

        helper.startUpdateOrOpenPlayStore(launcher)
        verify(exactly = 1) { appUpdateManager.completeUpdate() }
        verify(exactly = 0) { context.startActivity(any()) }
    }

    @Test
    fun registerListener_whenFlexibleUpdateDownloads_marksDownloadedAndInvokesCallback() {
        val listenerSlot = slot<InstallStateUpdatedListener>()
        every { appUpdateManager.registerListener(capture(listenerSlot)) } returns Unit
        every { appUpdateManager.completeUpdate() } returns Tasks.forResult(null)
        var callbackCount = 0

        val helper = PhoneAppUpdateHelper(
            context = context,
            appUpdateManager = appUpdateManager,
            onUpdateDownloaded = { callbackCount++ },
        )
        helper.registerListener()
        helper.registerListener()
        verify(exactly = 1) { appUpdateManager.registerListener(any()) }

        val downloadedState = mockk<InstallState> {
            every { installStatus() } returns InstallStatus.DOWNLOADED
        }
        listenerSlot.captured.onStateUpdate(downloadedState)

        assertTrue(helper.isUpdateDownloaded)
        assertTrue(helper.isUpdateAvailable)
        assertTrue(callbackCount == 1)

        helper.startUpdateOrOpenPlayStore(launcher)
        verify(exactly = 1) { appUpdateManager.completeUpdate() }

        helper.unregisterListener()
        helper.unregisterListener()
        verify(exactly = 1) { appUpdateManager.unregisterListener(listenerSlot.captured) }
    }

    @Test
    fun startUpdateOrOpenPlayStore_prefersImmediateAndFallsBackToFlexibleAndStore() = runTest {
        val optionsSlot = slot<AppUpdateOptions>()
        val info = mockk<AppUpdateInfo> {
            every { updateAvailability() } returns UpdateAvailability.UPDATE_AVAILABLE
            every { installStatus() } returns InstallStatus.UNKNOWN
            every { isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) } returns false
            every { isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) } returns true
        }
        every { appUpdateManager.appUpdateInfo } returns Tasks.forResult(info)
        every {
            appUpdateManager.startUpdateFlowForResult(info, launcher, capture(optionsSlot))
        } returns true

        val helper = PhoneAppUpdateHelper(context, appUpdateManager)
        helper.checkForUpdate(launcher)
        assertFalse(helper.isUpdateDownloaded)
        assertTrue(helper.isUpdateAvailable)

        helper.startUpdateOrOpenPlayStore(launcher)
        assertTrue(optionsSlot.captured.appUpdateType() == AppUpdateType.FLEXIBLE)

        every { info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) } returns true
        helper.startUpdateOrOpenPlayStore(launcher)
        assertTrue(optionsSlot.captured.appUpdateType() == AppUpdateType.IMMEDIATE)

        every { info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) } returns false
        every { info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) } returns false
        helper.startUpdateOrOpenPlayStore(launcher)
        verify(exactly = 1) { context.startActivity(any()) }
    }
}
