package com.samleatherdale.tripwatch.wear.ui.util

import android.content.Context
import androidx.annotation.StringRes
import com.samleatherdale.tripwatch.common.model.TripStatus
import com.samleatherdale.tripwatch.common.model.TripStopType
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.ui.activity.main.NavigationType
import com.samleatherdale.tripwatch.wear.ui.activity.main.StopType

fun Context.stopLabelLower(stopType: TripStopType, stopIdx: Int): String {
    return when (stopType) {
        TripStopType.ORIGIN -> getString(R.string.stop_origin_lower)
        TripStopType.DESTINATION -> getString(R.string.stop_destination_lower)
        TripStopType.STOP -> getString(R.string.stop_index_lower, stopIdx)
    }
}

@StringRes
fun NavigationType.contentDescriptionRes(): Int {
    return when (this) {
        NavigationType.START -> R.string.cd_nav_start
        NavigationType.CHANGE -> R.string.cd_nav_change
        NavigationType.END -> R.string.cd_nav_end
    }
}

@StringRes
fun StopType.contentDescriptionRes(): Int? {
    return when (this) {
        StopType.ORIGIN -> R.string.cd_nav_start
        StopType.CHANGE -> R.string.cd_nav_change
        StopType.DESTINATION -> R.string.cd_nav_end
        StopType.NONE -> null
    }
}

fun Context.tripStatusLabel(status: TripStatus): String {
    return when (status) {
        TripStatus.Cancelled -> getString(R.string.status_cancelled)
        TripStatus.Skipped -> getString(R.string.status_stop_skipped)
        TripStatus.None -> ""
    }
}

enum class JourneyVerb(
    @StringRes val titleRes: Int,
    @StringRes val inlineRes: Int,
) {
    DEPART(R.string.complication_title_depart, R.string.trip_verb_depart_lower),
    ARRIVE(R.string.complication_title_arrive, R.string.trip_verb_arrive_lower),
    ARRIVED(R.string.trip_verb_arrived, R.string.trip_verb_arrived_lower),
    CHANGE(
        com.samleatherdale.tripwatch.common.R.string.common_mode_change,
        R.string.trip_verb_change_lower
    );

    fun title(context: Context): String = context.getString(titleRes)
    fun inline(context: Context): String = context.getString(inlineRes)

    companion object {
        fun of(depart: Boolean, arrived: Boolean = false, change: Boolean = false): JourneyVerb {
            return when {
                change -> CHANGE
                arrived -> ARRIVED
                depart -> DEPART
                else -> ARRIVE
            }
        }
    }
}
