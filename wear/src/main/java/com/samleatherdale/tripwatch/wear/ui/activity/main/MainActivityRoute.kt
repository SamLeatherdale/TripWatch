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

    data object Main : MainActivityRoute("main")
    data object TripList : MainActivityRoute("tripList")
    data object TripDetails : MainActivityRoute("tripDetails") {
        fun buildRoute(tripId: String): String {
            return "$route/$tripId"
        }
    }

    data object LegDetails : MainActivityRoute("legDetails") {
        fun buildRoute(tripId: String, legIdx: Int): String {
            return "$route/$tripId/$legIdx"
        }
    }

    data object StopList : MainActivityRoute("stopList") {
        fun buildRoute(tripId: String, legIdx: Int): String {
            return "$route/$tripId/$legIdx"
        }
    }

    data object StopDetails : MainActivityRoute("stopDetails") {
        fun buildRoute(tripId: String, legIdx: Int, stopId: String): String {
            return "$route/$tripId/$legIdx/$stopId"
        }
    }

    data object AlertList : MainActivityRoute("alertList") {
        fun buildRoute(tripId: String, legIdx: Int): String {
            return "$route/$tripId/$legIdx"
        }
    }

    data object AlertDetails : MainActivityRoute("alertDetails") {
        fun buildRoute(tripId: String, legIdx: Int, alertId: String): String {
            return "$route/$tripId/$legIdx/$alertId"
        }
    }

    data object ScheduleAlarm : MainActivityRoute("scheduleAlarm") {
        fun buildRoute(tripId: String, legIdx: Int?): String {
            return "$route/$tripId?legIdx=${legIdx ?: ""}"
        }
    }

    data object SetAlarmTime : MainActivityRoute("setAlarmTime") {
        fun buildRoute(tripId: String, legIdx: Int?): String {
            return "$route/$tripId?legIdx=${legIdx ?: ""}"
        }
    }

    data object RingAlarm : MainActivityRoute("ringAlarm") {
        fun buildRoute(alarmId: String): String {
            return "$route/$alarmId"
        }
    }
}
