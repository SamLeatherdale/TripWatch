package com.samleatherdale.tripwatch.phone.ui.activity.main

import com.google.android.horologist.data.AppHelperResultCode
import org.junit.Assert.assertEquals
import org.junit.Test

class PlayStoreOnWatchLaunchTest {
    @Test
    fun noConnectedNodes_reportsNoWatchConnected() {
        assertEquals(
            PlayStoreOnWatchToast.NoWatchConnected,
            playStoreOnWatchToast(connectedNodeCount = 0, installResults = emptyList()),
        )
    }

    @Test
    fun anySuccessfulInstall_reportsOpening() {
        assertEquals(
            PlayStoreOnWatchToast.Opening,
            playStoreOnWatchToast(
                connectedNodeCount = 2,
                installResults = listOf(
                    AppHelperResultCode.APP_HELPER_RESULT_ERROR_STARTING_ACTIVITY,
                    AppHelperResultCode.APP_HELPER_RESULT_SUCCESS,
                ),
            ),
        )
    }

    @Test
    fun connectedNodesWithoutSuccess_reportsUnableToLaunch() {
        assertEquals(
            PlayStoreOnWatchToast.UnableToLaunch,
            playStoreOnWatchToast(
                connectedNodeCount = 1,
                installResults = listOf(
                    AppHelperResultCode.APP_HELPER_RESULT_ERROR_STARTING_ACTIVITY,
                ),
            ),
        )
    }
}
