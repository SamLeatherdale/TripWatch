package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
sealed class MainActivityRoute {
    companion object {
        fun showInAmbient(destination: NavDestination?): Boolean {
            return destination?.hasRoute<RingAlarm>() == true
        }

        fun serialize(route: MainActivityRoute): String {
            return Json.encodeToString(route)
        }

        fun deserialize(json: String): MainActivityRoute {
            return Json.decodeFromString(json)
        }
    }

    @Serializable
    data object Main : MainActivityRoute()

    @Serializable
    data object TripList : MainActivityRoute()

    @Serializable
    data class TripDetails(val tripId: String) : MainActivityRoute()

    @Serializable
    data class LegDetails(val tripId: String, val legIdx: Int) : MainActivityRoute()

    @Serializable
    data class StopList(val tripId: String, val legIdx: Int) : MainActivityRoute()

    @Serializable
    data class StopDetails(val tripId: String, val legIdx: Int, val stopId: String) :
        MainActivityRoute()

    @Serializable
    data class AlertList(val tripId: String, val legIdx: Int) : MainActivityRoute()

    @Serializable
    data class AlertDetails(val tripId: String, val legIdx: Int, val alertId: String) :
        MainActivityRoute()

    @Serializable
    data class ScheduleAlarm(val tripId: String, val legIdx: String?) :
        MainActivityRoute()

    @Serializable
    data class SetAlarmTime(val tripId: String, val legIdx: String?) :
        MainActivityRoute()

    @Serializable
    data class RingAlarm(val alarmId: String) : MainActivityRoute()

}