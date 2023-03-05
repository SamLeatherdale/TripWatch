package com.samleatherdale.tripwatch.common.model

import kotlinx.serialization.Serializable

class MessagePayload {
    companion object {
        const val START_ACTIVITY_PATH = "/start-activity"
        const val PATH_WEAR_HELLO = "/wear-hello"
        const val PATH_WEAR_CLOSE = "/wear-close"
        const val PATH_SET_ORIGIN = "/set-origin"
        const val PATH_SET_DESTINATION = "/set-destination"
        const val PATH_REVERSE_STOPS = "/reverse-stops"

        const val CAPABILITY_WEAR = "wear"
        const val CAPABILITY_MOBILE = "mobile"
    }
}

@Serializable
data class WearHelloPayload(
    val originName: String,
    val destinationName: String
)