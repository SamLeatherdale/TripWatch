package com.samleatherdale.tripwatch.wear.ui.activity.settings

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
    object PlannerTime : SettingsScreenRoute("plannerTime")
}
