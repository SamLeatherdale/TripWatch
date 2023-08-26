package com.samleatherdale.tripwatch.phone.ui.activity.main

import com.samleatherdale.tripwatch.common.model.StopSelectType

sealed class PhoneRoute(val route: String) {
    object ManageTrips : PhoneRoute("manageTrips")
    object SelectStop : PhoneRoute("selectStop") {
        fun getRoute(stopType: StopSelectType, stopIdx: Int, tripId: String?) =
            "$route/$stopType/$stopIdx${if (tripId != null) "?tripId=$tripId" else ""}"
    }
}