package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.common.model.TripPlannerLeg
import com.samleatherdale.tripwatch.common.model.TripPlannerStop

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
        val legIdx = navArgument("legIdx") { type = NavType.StringType }
        val legIdxOptional = navArgument("legIdx") {
            type = NavType.StringType
            nullable = true
        }
        val stopId = navArgument("stopId") { type = NavType.StringType }
        val alertId = navArgument("alertId") { type = NavType.StringType }
        val alarmId = navArgument("alarmId") { type = NavType.StringType }
    }
}