package com.samleatherdale.tripwatch.common.model

import kotlinx.serialization.Serializable

class MessagePayload {
    companion object {
        const val START_ACTIVITY_PATH = "/start-activity"
        const val PATH_WEAR_HELLO = "/wear-hello"
        const val PATH_WEAR_CLOSE = "/wear-close"
        const val PATH_PHONE_PING = "/phone-ping"
        const val PATH_SELECT_TRIP = "/select-trip"
        const val PATH_ADD_TRIP = "/add-trip"
        const val PATH_UPDATE_TRIP = "/update-trip"
        const val PATH_DELETE_TRIP = "/delete-trip"
        const val PATH_IMPORT_TRIPS = "/import-trips"
        const val PATH_UPDATE_SCHEDULE = "/update-schedule"

        const val CAPABILITY_WEAR = "wear"
        const val CAPABILITY_MOBILE = "mobile"
    }
}

@Serializable
data class WearHelloPayload(
    val currentTrip: SavedTrip,
    val savedTrips: List<SavedTrip>,
    val recentStops: List<GenericStopFinderLocation>,
    // Added in version 1096 (1.26.0)
    val scheduledTrip: ScheduledTripSettings? = null
)
