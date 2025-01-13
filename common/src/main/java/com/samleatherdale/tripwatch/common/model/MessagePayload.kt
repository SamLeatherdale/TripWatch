package com.samleatherdale.tripwatch.common.model

import kotlinx.serialization.Serializable

sealed class MessagePayload(val path: String, val requiresRefresh: Boolean = false) {
    object WearHello : MessagePayload("/wear-hello")
    object WearClose : MessagePayload("/wear-close")
    object PhoneHello : MessagePayload("/start-activity")
    object PhonePing : MessagePayload("/phone-ping")
    object SelectTrip : MessagePayload("/select-trip", true)
    object AddTrip : MessagePayload("/add-trip")
    object UpdateTrip : MessagePayload("/update-trip", true)
    object DeleteTrip : MessagePayload("/delete-trip")
    object ImportTrips : MessagePayload("/import-trips")
    object UpdateSchedule : MessagePayload("/update-schedule", true)

    object Capability {
        const val WEAR = "wear"
        const val MOBILE = "mobile"
    }

    companion object {
        // Objects may not be initialized when the companion object is initialized
        // https://www.reddit.com/r/androiddev/comments/wpng29/companion_object_initialized_list_gives_npe_when/
        private val all
            get() = listOf(
                WearHello,
                WearClose,
                PhoneHello,
                PhonePing,
                SelectTrip,
                AddTrip,
                UpdateTrip,
                DeleteTrip,
                ImportTrips,
                UpdateSchedule
            )

        fun findPath(path: String) = all.find { path.startsWith(it.path) }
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
