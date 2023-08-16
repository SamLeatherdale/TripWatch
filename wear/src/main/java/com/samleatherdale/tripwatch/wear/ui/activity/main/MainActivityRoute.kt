package com.samleatherdale.tripwatch.wear.ui.activity.main

sealed class MainActivityRoute(val route: String) {
    companion object {
        fun showInAmbient(route: String?): Boolean {
            if (route == null) return false
            // Loop through all the routes and find the matching one
            return listOf(
                RingAlarm
            ).any { route.startsWith(it.route) }
        }
    }

    object Main : MainActivityRoute("main")
    object TripList : MainActivityRoute("tripList")
    object TripDetails : MainActivityRoute("tripDetails")
    object LegDetails : MainActivityRoute("legDetails")
    object StopList : MainActivityRoute("stopList")
    object StopDetails : MainActivityRoute("stopDetails")
    object AlertList : MainActivityRoute("alertList")
    object AlertDetails : MainActivityRoute("alertDetails")
    object ScheduleAlarm : MainActivityRoute("scheduleAlarm")
    object SetAlarmTime : MainActivityRoute("setAlarmTime")
    object RingAlarm : MainActivityRoute("ringAlarm")
}
