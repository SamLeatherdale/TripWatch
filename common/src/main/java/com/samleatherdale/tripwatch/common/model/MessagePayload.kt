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

object HandshakeProtocol {
    /** Current wire protocol version spoken by this build. */
    const val CURRENT_PROTOCOL_VERSION = 2

    /** Minimum Wear protocol version accepted by the Phone app. */
    const val MIN_WEAR_PROTOCOL_VERSION = 2

    /** Minimum Phone protocol version accepted by the Wear app. */
    const val MIN_PHONE_PROTOCOL_VERSION = 2
}

sealed interface HandshakeCompatibility {
    data object Compatible : HandshakeCompatibility

    sealed interface Incompatible : HandshakeCompatibility {
        val watchVersionName: String?
        val watchVersionCode: Int?

        data class WatchOutOfDate(
            val watchProtocolVersion: Int?,
            override val watchVersionName: String? = null,
            override val watchVersionCode: Int? = null,
        ) : Incompatible

        data class PhoneOutOfDate(
            val requiredPhoneProtocolVersion: Int,
            override val watchVersionName: String? = null,
            override val watchVersionCode: Int? = null,
        ) : Incompatible
    }
}

fun checkHandshakeCompatibility(
    payload: WearHelloPayload,
    phoneProtocolVersion: Int = HandshakeProtocol.CURRENT_PROTOCOL_VERSION,
    minWearProtocolVersion: Int = HandshakeProtocol.MIN_WEAR_PROTOCOL_VERSION,
): HandshakeCompatibility {
    val watchProtocolVersion = payload.protocolVersion
    if (watchProtocolVersion == null || watchProtocolVersion < minWearProtocolVersion) {
        return HandshakeCompatibility.Incompatible.WatchOutOfDate(
            watchProtocolVersion = watchProtocolVersion,
            watchVersionName = payload.wearVersionName,
            watchVersionCode = payload.wearVersionCode,
        )
    }
    val requiredPhoneProtocolVersion = payload.minPhoneProtocolVersion ?: 0
    if (requiredPhoneProtocolVersion > phoneProtocolVersion) {
        return HandshakeCompatibility.Incompatible.PhoneOutOfDate(
            requiredPhoneProtocolVersion = requiredPhoneProtocolVersion,
            watchVersionName = payload.wearVersionName,
            watchVersionCode = payload.wearVersionCode,
        )
    }
    return HandshakeCompatibility.Compatible
}

/**
 * Compares phone and watch version codes using TripWatch's 1000-offset scheme
 * (e.g. phone 1113 corresponds to wear 113). Returns true if the watch version
 * appears to be behind the phone version as a non-blocking update hint.
 */
fun isWatchVersionLikelyBehind(phoneVersionCode: Int, wearVersionCode: Int?): Boolean {
    if (wearVersionCode == null) return false
    val normalizedPhoneVersion =
        if (phoneVersionCode >= 1000 && wearVersionCode < 1000) {
            phoneVersionCode - 1000
        } else {
            phoneVersionCode
        }
    return wearVersionCode < normalizedPhoneVersion
}

@Serializable
data class WearHelloPayload(
    val currentTrip: SavedTrip,
    val savedTrips: List<SavedTrip>,
    val recentStops: List<GenericStopFinderLocation>,
    // Added in version 1096 (1.26.0)
    val scheduledTrip: ScheduledTripSettings? = null,
    // Added in protocol v2 (after 1.30.1 / 111) to detect incompatible Phone–Wear versions
    val protocolVersion: Int? = null,
    val minPhoneProtocolVersion: Int? = null,
    val wearVersionCode: Int? = null,
    val wearVersionName: String? = null,
)
