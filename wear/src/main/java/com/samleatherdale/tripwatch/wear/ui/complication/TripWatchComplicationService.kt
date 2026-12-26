package com.samleatherdale.tripwatch.wear.ui.complication

import android.graphics.drawable.Icon
import android.os.Build
import android.util.Log
import androidx.wear.watchface.complications.data.*
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.SuspendingComplicationDataSourceService
import com.samleatherdale.tripwatch.common.R
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.common.model.getFirst
import com.samleatherdale.tripwatch.wear.R.drawable.complication
import com.samleatherdale.tripwatch.wear.R as WearR
import com.samleatherdale.tripwatch.wear.WearApp
import com.samleatherdale.tripwatch.wear.ui.activity.main.JourneyDetails
import com.samleatherdale.tripwatch.wear.ui.activity.main.JourneySource
import com.samleatherdale.tripwatch.wear.ui.activity.main.getJourneyDetails
import com.samleatherdale.tripwatch.wear.ui.complication.helper.ComplicationTapBroadcastReceiver
import com.samleatherdale.tripwatch.wear.util.Preferences
import com.samleatherdale.tripwatch.wear.util.dataStore
import com.samleatherdale.tripwatch.wear.util.getCachedTrips
import com.samleatherdale.tripwatch.wear.util.getSelectedTrip
import java.time.Duration
import java.time.ZonedDateTime

abstract class TripWatchComplicationService : SuspendingComplicationDataSourceService() {
    protected lateinit var trip: TripPlannerJourney
    protected lateinit var details: JourneyDetails
    protected lateinit var time: ZonedDateTime
    protected var isUpcoming: Boolean = false
    private var isNow: Boolean = false
    private var tripTitle: String = WearApp.getInstance().getString(WearR.string.complication_title_next_trip)
    private var tripTitleShort: String = WearApp.getInstance().getString(WearR.string.complication_title_next)
    protected var tripSource: JourneySource = JourneySource.NotFound


    private fun getTripTransportType() =
        details.fromInfo.transport?.getTransportMode()?.getLabel(WearApp.getInstance())
    fun getLongTripTitle() = getTripTransportType() ?: tripTitle
    fun getShortTripTitle() = getTripTransportType() ?: tripTitleShort

    fun getIntent() = ComplicationTapBroadcastReceiver.getLauncherIntent(this)

    private suspend fun getCurrentTrip(): TripPlannerJourney? {
        val dataStore = WearApp.getInstance().dataStore
        val selectedTrip = dataStore.getSelectedTrip()
        if (selectedTrip != null) {
            tripSource = JourneySource.Selected
            tripTitle = WearApp.getInstance().getString(WearR.string.complication_title_watched_trip)
            tripTitleShort = WearApp.getInstance().getString(WearR.string.complication_title_watch)
            return selectedTrip
        }
        val cachedTrips = dataStore.getCachedTrips()?.journeys ?: listOf()
        val trip = cachedTrips.getFirst(true)
        tripSource = if (trip != null) JourneySource.NoneSelected else JourneySource.NotFound
        return trip
    }

    protected suspend fun getCurrentTripDetails(includeChangeover: Boolean): JourneyDetails? {
        val tempTrip = getCurrentTrip()
        return tempTrip?.let {
            trip = tempTrip
            getJourneyDetails(
                journey = tempTrip,
                isNavigation = Preferences().getIsNavigation(),
                includeChangeover = includeChangeover
            )
        }
    }

    fun getIcon(): SmallImage {
        val mode = details.fromInfo.transport?.getTransportMode()
        return if (mode == null) getMissingDataIcon() else SmallImage.Builder(
            Icon.createWithResource(
                WearApp.getInstance(),
                mode.drawable
            ),
            type = SmallImageType.ICON
        )
            .setAmbientImage(Icon.createWithResource(WearApp.getInstance(), mode.drawableAmbient))
            .build()
    }

    fun getMonoIcon(): MonochromaticImage {
        val mode = details.fromInfo.transport?.getTransportMode()
        return if (mode == null) getMissingDataMonoIcon() else MonochromaticImage.Builder(
            Icon.createWithResource(
                WearApp.getInstance(),
                mode.drawableAmbient
            ),
        )
            .build()
    }

    fun getPreviewIcon(): SmallImage = SmallImage.Builder(
        Icon.createWithResource(WearApp.getInstance(), R.drawable.train),
        type = SmallImageType.ICON
    )
        .setAmbientImage(Icon.createWithResource(WearApp.getInstance(), R.drawable.ambient_train))
        .build()

    fun getMonoPreviewIcon(): MonochromaticImage = MonochromaticImage.Builder(
        Icon.createWithResource(
            WearApp.getInstance(),
            R.drawable.ambient_train
        )
    )
        .build()

    private fun getMissingDataIcon() = SmallImage.Builder(
        Icon.createWithResource(
            WearApp.getInstance(),
            complication
        ),
        type = SmallImageType.ICON
    ).setAmbientImage(
        Icon.createWithResource(
            WearApp.getInstance(),
            R.drawable.ambient_tripwatch
        )
    ).build()

    private fun getMissingDataMonoIcon() = MonochromaticImage.Builder(
        Icon.createWithResource(
            WearApp.getInstance(),
            R.drawable.ambient_tripwatch
        )
    ).build()

    /**
     * See all [ComplicationTypes](https://developer.android.com/training/wearables/watch-faces/adding-complications#types-fields)
     */
    fun getMissingDataComplication(
        request: ComplicationRequest,
        message: String = WearApp.getInstance().getString(WearR.string.complication_none)
    ): ComplicationData {
        val placeholderDescription = PlainComplicationText.Builder(message).build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && request.complicationType == ComplicationType.WEIGHTED_ELEMENTS) {
            return WeightedElementsComplicationData.Builder(
                elements = listOf(),
                contentDescription = placeholderDescription
            )
                .setText(PlainComplicationText.Builder(message).build())
                .setTapAction(getIntent())
                .setSmallImage(getMissingDataIcon())
                .setMonochromaticImage(getMissingDataMonoIcon())
                .build()
        }

        return when (request.complicationType) {
            ComplicationType.MONOCHROMATIC_IMAGE -> MonochromaticImageComplicationData.Builder(
                monochromaticImage = getMissingDataMonoIcon(),
                contentDescription = placeholderDescription
            )
                .setTapAction(getIntent())
                .build()

            ComplicationType.SMALL_IMAGE -> SmallImageComplicationData.Builder(
                smallImage = getMissingDataIcon(),
                contentDescription = placeholderDescription
            )
                .setTapAction(getIntent())
                .build()

            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(
                text = PlainComplicationText.Builder(message).build(),
                contentDescription = placeholderDescription
            )
                .setTapAction(getIntent())
                .setSmallImage(getMissingDataIcon())
                .build()

            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = PlainComplicationText.Builder(message).build(),
                contentDescription = placeholderDescription
            )
                .setTapAction(getIntent())
                .setSmallImage(getMissingDataIcon())
                .build()

            ComplicationType.RANGED_VALUE -> RangedValueComplicationData.Builder(
                min = 0f,
                value = 0f,
                max = 100f,
                contentDescription = placeholderDescription
            )
                .setText(PlainComplicationText.Builder(message).build())
                .setTapAction(getIntent())
                .setSmallImage(getMissingDataIcon())
                .build()

            else -> {
                Log.w(
                    javaClass.simpleName,
                    "Unexpected complication type ${request.complicationType}"
                )
                NoDataComplicationData()
            }
        }
    }

    abstract suspend fun getComplicationData(request: ComplicationRequest): ComplicationData?

    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData? {
        Log.v(
            javaClass.simpleName.replace("ComplicationService", ""),
            "Received complication request"
        )
        details = getCurrentTripDetails(true) ?: return getMissingDataComplication(request)
        time = details.timeEst
        isUpcoming = time.isAfter(ZonedDateTime.now())
        isNow = Duration.between(time, ZonedDateTime.now()).toMinutes() == 0L
        return getComplicationData(request)
    }

    companion object {
        fun iconDescription(): String =
            WearApp.getInstance().getString(WearR.string.complication_icon_description)
    }
}