package com.samleatherdale.tripwatch.wear.ui.complication

import android.graphics.drawable.Icon
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.NoDataComplicationData
import androidx.wear.watchface.complications.data.SmallImage
import androidx.wear.watchface.complications.data.SmallImageType
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.SuspendingComplicationDataSourceService
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.common.model.getTransportMode
import com.samleatherdale.tripwatch.wear.App
import com.samleatherdale.tripwatch.wear.ui.activity.main.JourneyDetails
import com.samleatherdale.tripwatch.wear.ui.activity.main.getJourneyDetails
import com.samleatherdale.tripwatch.wear.util.Preferences
import com.samleatherdale.tripwatch.wear.util.dataStore
import com.samleatherdale.tripwatch.wear.util.getCachedTrips
import com.samleatherdale.tripwatch.wear.util.getSelectedTrip
import java.time.Duration
import java.time.ZonedDateTime

abstract class TripWatchComplicationService : SuspendingComplicationDataSourceService() {
    protected lateinit var details: JourneyDetails
    protected lateinit var time: ZonedDateTime
    protected var isUpcoming: Boolean = false
    protected var isNow: Boolean = false
    protected var tripTitle: String = "Next trip"
    protected var tripTitleShort: String = "Next"

    fun getShortTripTitle() = tripTitleShort

    private suspend fun getCurrentTrip(): TripPlannerJourney? {
        val dataStore = App.getInstance().dataStore
        val selectedTrip = dataStore.getSelectedTrip()
        if (selectedTrip != null) {
            val isNavigation = Preferences().getIsNavigation()
            if (isNavigation || selectedTrip.isDepartureInFuture()) {
                tripTitle = if (isNavigation) "Navigating trip" else "Watching trip"
                tripTitleShort = if (isNavigation) "Nav" else "Watched"
                return selectedTrip
            }
        }
        val cachedTrips = dataStore.getCachedTrips()?.journeys ?: listOf()
        return cachedTrips.firstOrNull { it.isDepartureInFuture() }
    }

    private suspend fun getCurrentTripDetails(): JourneyDetails? {
        val trip = getCurrentTrip()
        return trip?.let {
            getJourneyDetails(
                trip,
                Preferences().getIsNavigation()
            )
        }
    }

    fun getIcon(): SmallImage {
        val mode = details.fromInfo.transport
        val drawable = mode?.let { getTransportMode(it)?.drawable }
        return if (drawable == null) SmallImage.PLACEHOLDER else SmallImage.Builder(
            Icon.createWithResource(
                App.getInstance(),
                drawable
            ),
            type = SmallImageType.ICON
        ).build()
    }

    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData? {
        details = getCurrentTripDetails()
            ?: return NoDataComplicationData()
        time = details.timeEst
        isUpcoming = time.isAfter(ZonedDateTime.now())
        isNow = Duration.between(time, ZonedDateTime.now()).toMinutes() == 0L
        return null
    }
}