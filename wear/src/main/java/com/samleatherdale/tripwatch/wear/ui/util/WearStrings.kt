package com.samleatherdale.tripwatch.wear.ui.util

import android.content.Context
import com.samleatherdale.tripwatch.common.model.TripStatus
import com.samleatherdale.tripwatch.common.model.TripStopType
import com.samleatherdale.tripwatch.wear.R

fun Context.stopLabelLower(stopType: TripStopType, stopIdx: Int): String {
    return when (stopType) {
        TripStopType.ORIGIN -> getString(R.string.stop_origin_lower)
        TripStopType.DESTINATION -> getString(R.string.stop_destination_lower)
        TripStopType.STOP -> getString(R.string.stop_index_lower, stopIdx)
    }
}

fun Context.tripStatusLabel(status: TripStatus): String {
    return when (status) {
        TripStatus.Cancelled -> getString(R.string.status_cancelled)
        TripStatus.Skipped -> getString(R.string.status_stop_skipped)
        TripStatus.None -> ""
    }
}

fun journeyVerbRes(depart: Boolean, arrived: Boolean = false, change: Boolean = false): Pair<Int, Int> {
    return when {
        change -> com.samleatherdale.tripwatch.common.R.string.common_mode_change to
            R.string.trip_verb_change_lower
        arrived -> R.string.trip_verb_arrived to R.string.trip_verb_arrived_lower
        depart -> R.string.complication_title_depart to R.string.trip_verb_depart_lower
        else -> R.string.complication_title_arrive to R.string.trip_verb_arrive_lower
    }
}
