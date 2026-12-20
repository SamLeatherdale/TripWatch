package com.samleatherdale.tripwatch.phone

import android.app.Application
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.PermissionInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [34])
class AndroidManifestTest {
    private val context
        get() = RuntimeEnvironment.getApplication()

    @Test
    fun mergedManifest_declaresLocationButtonPermissionsAndFlags() {
        val pkgInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS
        )
        val permissions = pkgInfo.requestedPermissions?.toList().orEmpty()
        assertTrue(
            "Expected ACCESS_COARSE_LOCATION in $permissions",
            permissions.contains(android.Manifest.permission.ACCESS_COARSE_LOCATION)
        )
        assertTrue(
            "Expected ACCESS_FINE_LOCATION in $permissions",
            permissions.contains(android.Manifest.permission.ACCESS_FINE_LOCATION)
        )
        assertTrue(
            "Expected USE_LOCATION_BUTTON in $permissions",
            permissions.contains("android.permission.USE_LOCATION_BUTTON")
        )
    }

    @Test
    fun wearCapabilitiesResource_keepsRequiredEntries() {
        val capabilities = context.resources.getStringArray(R.array.android_wear_capabilities).toList()
        assertEquals(
            listOf("mobile", "data_layer_app_helper_device_phone"),
            capabilities
        )
    }

    @Test
    fun importIntentFilter_resolvesMainActivity() {
        val intent = Intent("com.samleatherdale.tripwatch.action.IMPORT").apply {
            addCategory(Intent.CATEGORY_DEFAULT)
            addCategory(Intent.CATEGORY_BROWSABLE)
        }
        val matches = context.packageManager.queryIntentActivities(intent, 0)
        assertTrue(
            "Expected MainActivity to handle ACTION_IMPORT, got $matches",
            matches.any { it.activityInfo.name.endsWith(".MainActivity") }
        )
    }
}
