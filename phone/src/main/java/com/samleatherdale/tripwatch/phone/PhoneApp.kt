package com.samleatherdale.tripwatch.phone

import android.app.Application
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings

/**
 * @see <a href="https://stackoverflow.com/questions/17441295/android-context-without-being-in-an-activity-and-other-activity-less-programmin">StackOverflow</a>
 */
class PhoneApp : Application() {
    companion object {
        private lateinit var instance: PhoneApp

        fun getInstance(): PhoneApp {
            return instance
        }

        fun isDebug(): Boolean {
            return BuildConfig.DEBUG
        }
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    fun openPermissionSettings() {
        startActivity(Intent().apply {
            action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }

    fun supportsGps(): Boolean {
        return packageManager.hasSystemFeature(PackageManager.FEATURE_LOCATION_GPS)
    }
}