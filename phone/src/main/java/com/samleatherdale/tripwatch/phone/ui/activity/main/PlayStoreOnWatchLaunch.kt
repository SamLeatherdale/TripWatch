package com.samleatherdale.tripwatch.phone.ui.activity.main

import com.google.android.horologist.data.AppHelperResultCode

internal enum class PlayStoreOnWatchToast {
    NoWatchConnected,
    Opening,
    UnableToLaunch,
}

internal fun playStoreOnWatchToast(
    connectedNodeCount: Int,
    installResults: Collection<AppHelperResultCode>,
): PlayStoreOnWatchToast = when {
    connectedNodeCount <= 0 -> PlayStoreOnWatchToast.NoWatchConnected
    installResults.any { it == AppHelperResultCode.APP_HELPER_RESULT_SUCCESS } ->
        PlayStoreOnWatchToast.Opening
    else -> PlayStoreOnWatchToast.UnableToLaunch
}
