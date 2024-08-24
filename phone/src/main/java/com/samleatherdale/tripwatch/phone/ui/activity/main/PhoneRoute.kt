package com.samleatherdale.tripwatch.phone.ui.activity.main

import com.samleatherdale.tripwatch.common.model.StopSelectType
import kotlinx.serialization.Serializable

@Serializable
sealed class PhoneRoute {
    @Serializable
    data object LandingScreen : PhoneRoute()

    @Serializable
    data object ManageTrips : PhoneRoute()

    @Serializable
    data object ImportTripsStart : PhoneRoute()

    @Serializable
    data object ImportTripsSelect : PhoneRoute()

    @Serializable
    data class SelectStop(val stopType: StopSelectType, val stopIdx: Int, val tripId: String?) :
        PhoneRoute()
}
