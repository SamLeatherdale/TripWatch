package com.samleatherdale.tripwatch.wear.ui.activity.settings

import com.samleatherdale.tripwatch.common.model.StopSelectType
import com.samleatherdale.tripwatch.common.model.TripStopType

/**
 * Represent all SettingsScreens (Composables) in the app.
 */
sealed class SettingsScreenRoute(
    val route: String
) {
    object Landing : SettingsScreenRoute("landing")
    object ManageTrips : SettingsScreenRoute("manageTrips")
    object SelectStop : SettingsScreenRoute("selectStop") {
        fun buildRoute(selectType: StopSelectType, stopIdx: Int, stopType: TripStopType): String {
            return "$route/$selectType/$stopIdx/$stopType"
        }
    }

    object Modes : SettingsScreenRoute("modes")
    object Fare : SettingsScreenRoute("fare")
    object ScheduleTrip : SettingsScreenRoute("scheduleTrip")
    object ScheduleDate : SettingsScreenRoute("scheduleDate")
    object ScheduleTime : SettingsScreenRoute("scheduleTime")
}
