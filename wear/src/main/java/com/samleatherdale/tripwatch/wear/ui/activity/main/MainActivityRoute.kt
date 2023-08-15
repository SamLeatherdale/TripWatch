package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.common.model.TripPlannerLeg
import com.samleatherdale.tripwatch.common.model.TripPlannerStop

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

data class MainActivityParams(
    val tripId: String? = null,
    val trip: TripPlannerJourney? = null,
    val legIdx: Int? = null,
    val leg: TripPlannerLeg? = null,
    val stopId: String? = null,
    val stop: TripPlannerStop? = null,
) {
    companion object {
        val tripId = navArgument("tripId") { type = NavType.StringType }
        val legIdx = navArgument("legIdx") { type = NavType.IntType }
        val stopId = navArgument("stopId") { type = NavType.StringType }
        val alertId = navArgument("alertId") { type = NavType.StringType }
    }
}