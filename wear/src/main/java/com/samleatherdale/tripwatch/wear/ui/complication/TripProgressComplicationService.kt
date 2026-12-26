package com.samleatherdale.tripwatch.wear.ui.complication

import android.os.Build
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.wear.watchface.complications.data.*
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.theme.maybeGetLineColor
import com.samleatherdale.tripwatch.common.util.getHoursMinutesDiff
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.WearApp
import com.samleatherdale.tripwatch.wear.ui.activity.main.JourneySource
import com.samleatherdale.tripwatch.wear.ui.util.JourneyVerb
import java.time.Duration
import java.time.ZonedDateTime

class TripProgressComplicationService : TripWatchComplicationService() {
    override fun getPreviewData(type: ComplicationType): ComplicationData {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && type == ComplicationType.WEIGHTED_ELEMENTS) {
            return WeightedElementsComplicationData.Builder(
                elements = listOf(
                    TransportMode.TRAIN,
                    TransportMode.BUS,
                    TransportMode.LIGHT_RAIL
                ).map {
                    WeightedElementsComplicationData.Element(
                        weight = 1 / 3f,
                        color = it.color.toArgb()
                    )
                },
                contentDescription = PlainComplicationText.Builder(description())
                    .build()
            )
                .setText(PlainComplicationText.Builder("25m").build())
                .setTitle(PlainComplicationText.Builder(WearApp.getInstance().getString(R.string.complication_title_arrive)).build())
                .setSmallImage(getPreviewIcon())
                .setMonochromaticImage(getMonoPreviewIcon())
                .build()
        }
        return when (type) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(
                text = PlainComplicationText.Builder("25m")
                    .build(),
                contentDescription = PlainComplicationText.Builder(description())
                    .build()
            )
                .setTitle(PlainComplicationText.Builder(WearApp.getInstance().getString(R.string.complication_title_arrive)).build())
                .setSmallImage(getPreviewIcon())
                .setMonochromaticImage(getMonoPreviewIcon())
                .build()

            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = PlainComplicationText.Builder("25m / 45m")
                    .build(),
                contentDescription = PlainComplicationText.Builder(description())
                    .build()
            )
                .setTitle(PlainComplicationText.Builder(WearApp.getInstance().getString(R.string.complication_title_arrive)).build())
                .setSmallImage(getPreviewIcon())
                .setMonochromaticImage(getMonoPreviewIcon())
                .build()

            ComplicationType.RANGED_VALUE -> RangedValueComplicationData.Builder(
                min = 0f,
                value = 25f,
                max = 45f,
                contentDescription = PlainComplicationText.Builder(description())
                    .build()
            )
                .setText(PlainComplicationText.Builder("25m").build())
                .setTitle(PlainComplicationText.Builder(WearApp.getInstance().getString(R.string.complication_title_arrive)).build())
                .setSmallImage(getPreviewIcon())
                .setMonochromaticImage(getMonoPreviewIcon())
                .build()

            else -> {
                if (Log.isLoggable(TAG, Log.WARN)) {
                    Log.w(TAG, "Unexpected preview complication type $type")
                }
                NoDataComplicationData()
            }
        }
    }

    override suspend fun getComplicationData(request: ComplicationRequest): ComplicationData? {
        if (tripSource !is JourneySource.Selected) {
            return getMissingDataComplication(
                request,
                WearApp.getInstance().getString(R.string.complication_no_trip)
            )
        }

        val start = trip.getDepartureEst()
        val end = trip.getArrivalEst()
        val verb = JourneyVerb.of(
            depart = false,
            arrived = trip.getHasArrived()
        ).title(WearApp.getInstance())
        val minsTotal = Duration.between(start, end).toMinutes().toFloat()
        val minsElapsed =
            Duration.between(start, ZonedDateTime.now()).toMinutes().toFloat()
                .coerceAtLeast(0f)
                .coerceAtMost(minsTotal)
        val totalLength = getHoursMinutesDiff(from = start, to = end)

        val tripElapsedText = TimeDifferenceComplicationText.Builder(
            style,
            countUpTimeReference = CountUpTimeReference(start.toInstant())
        ).setDisplayAsNow(false)
        val tripRemainText = TimeDifferenceComplicationText.Builder(
            style,
            countDownTimeReference = CountDownTimeReference(end.toInstant())
        ).setDisplayAsNow(false)



        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            request.complicationType == ComplicationType.WEIGHTED_ELEMENTS
        ) {
            return WeightedElementsComplicationData.Builder(
                elements = trip.legs.map { leg ->
                    val legLength =
                        Duration.between(leg.getDepartureEst(), leg.getArrivalEst()).toMinutes()
                            .toFloat()
                    val fraction = legLength / minsTotal
                    val color = maybeGetLineColor(leg.transportation) ?: Color.Unspecified
                    WeightedElementsComplicationData.Element(
                        fraction,
                        color.toArgb()
                    )
                },
                contentDescription = PlainComplicationText.Builder(description()).build()
            )
                .setText(tripRemainText.build())
                .setTitle(PlainComplicationText.Builder(verb).build())
                .setTapAction(getIntent())
                .setSmallImage(getIcon())
                .setMonochromaticImage(getMonoIcon())
                .build()
        }

        return when (request.complicationType) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(
                text = tripRemainText.build(),
                contentDescription = PlainComplicationText.Builder(description())
                    .build()
            )
                .setTapAction(getIntent())
                .setTitle(PlainComplicationText.Builder(verb).build())
                .setSmallImage(getIcon())
                .setMonochromaticImage(getMonoIcon())
                .build()

            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = tripElapsedText
                    .setText(
                        if (trip.getHasArrived()) {
                            JourneyVerb.ARRIVED.title(WearApp.getInstance())
                        } else WearApp.getInstance().getString(
                            R.string.complication_progress_remaining,
                            totalLength
                        )
                    )
                    .build(),
                contentDescription = PlainComplicationText.Builder(description()).build()
            )
                .setTapAction(getIntent())
                .setSmallImage(getIcon())
                .setMonochromaticImage(getMonoIcon())
                .build()

            ComplicationType.RANGED_VALUE -> {
                if (minsTotal < 0 || minsElapsed < 0) {
                    // Validate to prevent IllegalArgumentException: min must be lower than or equal to max
                    Log.e(TAG, "Trip duration is negative")
                    return getMissingDataComplication(
                        request,
                        WearApp.getInstance().getString(R.string.complication_error)
                    )
                }
                val colors =
                    trip.legs.mapNotNull { it.transportation.getTransportMode()?.color?.toArgb() }
                        .toIntArray()
                val builder = RangedValueComplicationData.Builder(
                    min = 0f,
                    value = minsElapsed,
                    max = minsTotal,
                    contentDescription = PlainComplicationText.Builder(description())
                        .build()
                )
                    .setText(tripRemainText.build())
                    .setTitle(PlainComplicationText.Builder(verb).build())
                    .setTapAction(getIntent())
                    .setSmallImage(getIcon())
                    .setMonochromaticImage(getMonoIcon())
                if (colors.isNotEmpty()) {
                    builder.setColorRamp(ColorRamp(colors, false))
                }
                builder.build()
            }

            else -> {
                if (Log.isLoggable(TAG, Log.WARN)) {
                    Log.w(TAG, "Unexpected complication type ${request.complicationType}")
                }
                null
            }
        }
    }

    companion object {
        private val style: TimeDifferenceStyle = TimeDifferenceStyle.SHORT_DUAL_UNIT
        private const val TAG = "ProgressComplication"
        private fun description() =
            WearApp.getInstance().getString(R.string.complication_desc_trip_progress)
    }
}
