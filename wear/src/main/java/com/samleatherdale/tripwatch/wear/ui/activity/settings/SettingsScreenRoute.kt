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
    object ManageTrips : SettingsScreenRoute("manageTrips")
    object Modes : SettingsScreenRoute("modes")
    object ScheduleTrip : SettingsScreenRoute("scheduleTrip")
    object ScheduleDate : SettingsScreenRoute("scheduleDate")
    object ScheduleTime : SettingsScreenRoute("scheduleTime")
}
