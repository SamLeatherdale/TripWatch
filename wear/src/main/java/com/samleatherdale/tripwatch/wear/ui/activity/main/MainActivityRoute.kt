package com.samleatherdale.tripwatch.wear.ui.activity.main

sealed class MainActivityRoute(val route: String) {
    object Main : MainActivityRoute("main")
    object TripList : MainActivityRoute("tripList")
    object TripDetails : MainActivityRoute("tripDetails")
    object LegDetails : MainActivityRoute("legDetails")
    object StopList : MainActivityRoute("stopList")
    object StopDetails : MainActivityRoute("stopDetails")
    object AlertList : MainActivityRoute("alertList")
    object AlertDetails : MainActivityRoute("alertDetails")
}