package com.samleatherdale.tripwatch.common.util

import androidx.annotation.StringRes

data class WhatsNewItem(
    val title: String,
    val subtitle: String? = null,
)

/** Resource-backed What's New entry shared by `:phone` and `:wear`. */
data class WhatsNewResItem(
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int? = null,
)

/**
 * For new app users, the last viewed version will be null.
 * Only if we're on the first version of the app that stores the version, we show what's new.
 * Otherwise, we set to the current version, which will show nothing.
 *
 * @param lastViewedVersion The stored last viewed version of the app
 * @param currentVersion The current version of the app from BuildConfig.VERSION_CODE
 * @param firstStoredVersion The first version of the app that started storing the version code
 */
fun getLastViewedVersion(
    lastViewedVersion: Int?,
    currentVersion: Int,
    firstStoredVersion: Int
): Int {
    return lastViewedVersion ?: if (currentVersion == firstStoredVersion) 0 else currentVersion
}

/**
 * Get the messages for versions newer than the last viewed version.
 * Does not include the current version, since we've already seen it.
 *
 * @param lastViewedVersion The last viewed version of the app
 * @param messages The messages for each version
 */
fun <T> getNewVersionMessages(
    lastViewedVersion: Int,
    messages: Map<Int, List<T>>
): Map<Int, List<T>> =
    messages.filterKeys { it > lastViewedVersion }
