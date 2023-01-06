package com.samleatherdale.trainwatch.presentation

import android.app.Activity
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.PermissionChecker

/**
 * [Get Permission Status](https://stackoverflow.com/questions/30719047/android-m-check-runtime-permission-how-to-determine-if-the-user-checked-nev)
 */
fun getPermissionStatus(activity: Activity, androidPermissionName: String): Int {
    if (ContextCompat.checkSelfPermission(
            activity,
            androidPermissionName
        ) == PackageManager.PERMISSION_GRANTED
    ) {
        return PermissionChecker.PERMISSION_GRANTED
    }
    if (ActivityCompat.shouldShowRequestPermissionRationale(
            activity,
            androidPermissionName
        )
    ) {
        return PermissionChecker.PERMISSION_DENIED
    } else {
        return PermissionChecker.PERMISSION_DENIED_APP_OP
    }
}
