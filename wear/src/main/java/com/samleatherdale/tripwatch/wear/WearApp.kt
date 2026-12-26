package com.samleatherdale.tripwatch.wear

import android.app.AlarmManager
import android.app.Application
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import android.widget.Toast

/**
 * @see <a href="https://stackoverflow.com/questions/17441295/android-context-without-being-in-an-activity-and-other-activity-less-programmin">StackOverflow</a>
 */
class WearApp : Application() {
    companion object {
        private lateinit var instance: WearApp

        fun getInstance(): WearApp {
            return instance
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

    /**
     * Only works if the app has previously had notification permission granted.
     */
    fun openNotificationSettings() {
        try {
            startActivity(Intent().apply {
                action = Settings.ACTION_APP_NOTIFICATION_SETTINGS
                putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        } catch (e: ActivityNotFoundException) {
            Log.w("WearApp", "Failed to open notification settings", e)
            openPermissionSettings()
        }
    }

    fun openAlarmSettings() {
        if (supportsExactAlarm()) {
            return
        }
        try {
            // Wear OS 7.1 settings calls Uri.getQueryParameter on the intent data.
            // Uri.fromParts("package", id, null) is opaque, so that call crashes
            // the settings activity and the user is bounced straight back.
            startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
            // Display this after starting activity so we only see it if the activity launch succeeds
            Toast.makeText(
                applicationContext,
                applicationContext.getString(
                    R.string.alarm_enable_for_app,
                    applicationContext.getString(R.string.app_name)
                ),
                Toast.LENGTH_SHORT
            ).show()
        } catch (e: ActivityNotFoundException) {
            Log.w("WearApp", "Failed to open alarm settings", e)
        }
    }

    fun supportsExactAlarm(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S || getAlarmManager().canScheduleExactAlarms()
    }

    fun getAlarmManager() = getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun supportsGps(): Boolean {
        return packageManager.hasSystemFeature(PackageManager.FEATURE_LOCATION)
    }
}