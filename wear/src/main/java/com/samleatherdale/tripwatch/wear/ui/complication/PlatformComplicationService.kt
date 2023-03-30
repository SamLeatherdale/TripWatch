package com.samleatherdale.tripwatch.wear.ui.complication

import android.util.Log
import androidx.wear.watchface.complications.data.*
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import com.samleatherdale.tripwatch.common.util.getPlatformName
import com.samleatherdale.tripwatch.common.util.getStationName

class PlatformComplicationService : TripWatchComplicationService() {
    override fun getPreviewData(type: ComplicationType): ComplicationData {
        return when (type) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(
                text = PlainComplicationText.Builder("P1").build(),
                contentDescription = PlainComplicationText.Builder(DESCRIPTION)
                    .build()
            )
                .setTitle(PlainComplicationText.Builder("Depart").build())
                .setSmallImage(getPreviewIcon())
                .setMonochromaticImage(getMonoPreviewIcon())
                .build()
            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = PlainComplicationText.Builder("P1 - Central").build(),
                contentDescription = PlainComplicationText.Builder(DESCRIPTION)
                    .build()
            )
                .setTitle(PlainComplicationText.Builder("Depart").build())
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
        val platformInfo = if (details.onFinalLeg) details.toInfo else details.fromInfo

        return when (request.complicationType) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(
                text = PlainComplicationText.Builder(getPlatformName(platformInfo.name)).build(),
                contentDescription = PlainComplicationText.Builder(DESCRIPTION)
                    .build()
            )
                .setTapAction(getIntent())
                .setTitle(PlainComplicationText.Builder(details.verb).build())
                .setSmallImage(getIcon())
                .setMonochromaticImage(getMonoIcon())
                .build()
            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = PlainComplicationText.Builder(
                    "${getPlatformName(platformInfo.name)} - ${
                        getStationName(
                            platformInfo.name
                        )
                    }"
                ).build(),
                contentDescription = PlainComplicationText.Builder(DESCRIPTION).build()
            )
                .setTapAction(getIntent())
                .setTitle(PlainComplicationText.Builder(details.verb).build())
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
        private const val TAG = "PlatformComplication"
        private const val DESCRIPTION =
            "Departure platform of upcoming or selected service."
    }
}
