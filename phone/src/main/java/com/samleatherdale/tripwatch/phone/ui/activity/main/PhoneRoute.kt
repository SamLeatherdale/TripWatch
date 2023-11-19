package com.samleatherdale.tripwatch.phone.ui.activity.main

import com.samleatherdale.tripwatch.common.model.StopSelectType

sealed class PhoneRoute(val route: String) {
    data object LandingScreen : PhoneRoute("landingScreen")
    data object ManageTrips : PhoneRoute("manageTrips")
    data object ImportTripsStart : PhoneRoute("importTripsStart")
    data object ImportTripsSelect : PhoneRoute("importTripsSelect")
    data object SelectStop : PhoneRoute("selectStop") {
        fun getRoute(stopType: StopSelectType, stopIdx: Int, tripId: String?) =
            "$route/$stopType/$stopIdx${if (tripId != null) "?tripId=$tripId" else ""}"
    }
}
