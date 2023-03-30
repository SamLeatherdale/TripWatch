package com.samleatherdale.tripwatch.wear.ui.complication

import android.util.Log
import androidx.wear.watchface.complications.data.*
import androidx.wear.watchface.complications.datasource.ComplicationRequest

class RelativeDepartureTimeComplicationService : TripWatchComplicationService() {
    override fun getPreviewData(type: ComplicationType): ComplicationData {
        return when (type) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(
                text = PlainComplicationText.Builder("5m")
                    .build(),
                contentDescription = PlainComplicationText.Builder(DESCRIPTION)
                    .build()
            )
                .setTitle(PlainComplicationText.Builder("Depart").build())
                .setSmallImage(getPreviewIcon())
                .setMonochromaticImage(getMonoPreviewIcon())
                .build()
            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = PlainComplicationText.Builder("departing: 5m")
                    .build(),
                contentDescription = PlainComplicationText.Builder(DESCRIPTION)
                    .build()
            )
                .setTitle(PlainComplicationText.Builder("Next").build())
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
        val builder = if (isUpcoming) {
            TimeDifferenceComplicationText.Builder(
                style,
                countDownTimeReference = CountDownTimeReference(time.toInstant())
            )
        } else {
            TimeDifferenceComplicationText.Builder(
                style,
                countUpTimeReference = CountUpTimeReference(time.toInstant())
            )
        }

        return when (request.complicationType) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(
                text = builder.build(),
                contentDescription = PlainComplicationText.Builder(DESCRIPTION)
                    .build()
            )
                .setTapAction(getIntent())
                .setTitle(PlainComplicationText.Builder(details.verb).build())
                .setSmallImage(getIcon())
                .setMonochromaticImage(getMonoIcon())
                .build()
            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = builder
                    .setText("${details.verb}${if (isUpcoming) ": ^1" else " ^1 ago"}")
                    .build(),
                contentDescription = PlainComplicationText.Builder(DESCRIPTION).build()
            )
                .setTapAction(getIntent())
                .setTitle(PlainComplicationText.Builder(getLongTripTitle()).build())
                .setSmallImage(getIcon())
                .setMonochromaticImage(getMonoIcon())
                .build()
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
        private const val TAG = "RelativeComplication"
        private const val DESCRIPTION =
            "Relative departure time of upcoming or selected service."
    }
}
