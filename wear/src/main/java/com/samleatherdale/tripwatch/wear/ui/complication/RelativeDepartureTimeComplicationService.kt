package com.samleatherdale.tripwatch.wear.ui.complication

import android.util.Log
import androidx.wear.watchface.complications.data.*
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.WearApp

class RelativeDepartureTimeComplicationService : TripWatchComplicationService() {
    override fun getPreviewData(type: ComplicationType): ComplicationData {
        return when (type) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(
                text = PlainComplicationText.Builder("5m")
                    .build(),
                contentDescription = PlainComplicationText.Builder(description())
                    .build()
            )
                .setTitle(PlainComplicationText.Builder(WearApp.getInstance().getString(R.string.complication_title_depart)).build())
                .setSmallImage(getPreviewIcon())
                .setMonochromaticImage(getMonoPreviewIcon())
                .build()
            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = PlainComplicationText.Builder(
                    WearApp.getInstance().getString(
                        R.string.complication_verb_time,
                        WearApp.getInstance().getString(R.string.complication_title_depart),
                        "5m"
                    )
                )
                    .build(),
                contentDescription = PlainComplicationText.Builder(description())
                    .build()
            )
                .setTitle(PlainComplicationText.Builder(WearApp.getInstance().getString(R.string.complication_title_next)).build())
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
                contentDescription = PlainComplicationText.Builder(description())
                    .build()
            )
                .setTapAction(getIntent())
                .setTitle(PlainComplicationText.Builder(details.verbTitle(WearApp.getInstance())).build())
                .setSmallImage(getIcon())
                .setMonochromaticImage(getMonoIcon())
                .build()
            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = builder
                    .setText(
                        WearApp.getInstance().getString(
                            if (isUpcoming) R.string.complication_relative_upcoming
                            else R.string.complication_relative_ago,
                            details.verbTitle(WearApp.getInstance())
                        )
                    )
                    .build(),
                contentDescription = PlainComplicationText.Builder(description()).build()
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
        private fun description() =
            WearApp.getInstance().getString(R.string.complication_desc_relative_departure)
    }
}
