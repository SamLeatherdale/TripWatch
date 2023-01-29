package com.samleatherdale.tripwatch.wear.ui.activity.settings

// Used as a Navigation Argument for the WatchDetail Screen.
const val WATCH_ID_NAV_ARGUMENT = "watchId"

// Navigation Argument for Screens with scrollable types:
// 1. WatchList -> ScalingLazyColumn
// 2. WatchDetail -> Column (with scaling enabled)
const val SCROLL_TYPE_NAV_ARGUMENT = "scrollType"

/**
 * Represent all SettingsScreens (Composables) in the app.
 */
sealed class SettingsScreenRoute(
    val route: String
) {
    object Landing : SettingsScreenRoute("landing")
    object Origin : SettingsScreenRoute("origin")
    object Destination : SettingsScreenRoute("destination")
    object Modes : SettingsScreenRoute("modes")
}
