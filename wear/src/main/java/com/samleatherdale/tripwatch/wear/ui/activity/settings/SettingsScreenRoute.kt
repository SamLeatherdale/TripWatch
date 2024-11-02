package com.samleatherdale.tripwatch.wear.ui.activity.settings

import com.samleatherdale.tripwatch.common.model.StopSelectType
import com.samleatherdale.tripwatch.common.model.TripStopType
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Represent all SettingsScreens (Composables) in the app.
 */
@Serializable
sealed class SettingsScreenRoute {
    companion object {
        fun serialize(route: SettingsScreenRoute): String {
            return Json.encodeToString(route)
        }

        fun deserialize(json: String): SettingsScreenRoute {
            return Json.decodeFromString(json)
        }
    }

    @Serializable
    data object Landing : SettingsScreenRoute()

    @Serializable
    data object ManageTrips : SettingsScreenRoute()

    @Serializable
    data class SelectStop(
        val selectType: StopSelectType,
        val stopIdx: Int,
        val stopType: TripStopType
    ) : SettingsScreenRoute()

    @Serializable
    data object ScheduleTrip : SettingsScreenRoute()

    @Serializable
    data object ScheduleDate : SettingsScreenRoute()

    @Serializable
    data object ScheduleTime : SettingsScreenRoute()

    @Serializable
    data object Modes : SettingsScreenRoute()

    @Serializable
    data object Refresh : SettingsScreenRoute()

    @Serializable
    data object Fare : SettingsScreenRoute()

    @Serializable
    data object DeveloperSettings : SettingsScreenRoute()
}
