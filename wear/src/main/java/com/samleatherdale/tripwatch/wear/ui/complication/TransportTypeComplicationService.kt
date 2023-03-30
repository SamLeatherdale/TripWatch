package com.samleatherdale.tripwatch.wear.ui.complication

import android.util.Log
import androidx.wear.watchface.complications.data.*
import androidx.wear.watchface.complications.datasource.ComplicationRequest

class TransportTypeComplicationService : TripWatchComplicationService() {
    override fun getPreviewData(type: ComplicationType): ComplicationData {
        return when (type) {
            ComplicationType.MONOCHROMATIC_IMAGE -> MonochromaticImageComplicationData.Builder(
                monochromaticImage = getMonoPreviewIcon(),
                contentDescription = PlainComplicationText.Builder(ICON_DESCRIPTION).build()
            )
                .build()
            ComplicationType.SMALL_IMAGE -> SmallImageComplicationData.Builder(
                smallImage = getPreviewIcon(),
                contentDescription = PlainComplicationText.Builder(ICON_DESCRIPTION).build()
            )
                .build()
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(
                text = PlainComplicationText.Builder("T1").build(),
                contentDescription = PlainComplicationText.Builder(
                    DESCRIPTION
                )
                    .build()
            )
                .setSmallImage(getPreviewIcon())
                .setMonochromaticImage(getMonoPreviewIcon())
                .setTitle(PlainComplicationText.Builder("Train").build())
                .build()
            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = PlainComplicationText.Builder("T1 Western Line").build(),
                contentDescription = PlainComplicationText.Builder(
                    DESCRIPTION
                )
                    .build()
            )
                .setSmallImage(getPreviewIcon())
                .setMonochromaticImage(getMonoPreviewIcon())
                .setTitle(PlainComplicationText.Builder("Train").build())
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
        val transport = details.fromInfo.transport ?: return getMissingDataComplication(request)

        return when (request.complicationType) {
            ComplicationType.MONOCHROMATIC_IMAGE -> MonochromaticImageComplicationData.Builder(
                monochromaticImage = getMonoIcon(),
                contentDescription = PlainComplicationText.Builder(ICON_DESCRIPTION).build()
            )
                .setTapAction(getIntent())
                .build()
            ComplicationType.SMALL_IMAGE -> SmallImageComplicationData.Builder(
                smallImage = getIcon(),
                contentDescription = PlainComplicationText.Builder(ICON_DESCRIPTION).build()
            )
                .setTapAction(getIntent())
                .build()
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(
                text = PlainComplicationText.Builder(transport.getLineName()).build(),
                contentDescription = PlainComplicationText.Builder(
                    DESCRIPTION
                )
                    .build()
            )
                .setTapAction(getIntent())
                .setTitle(PlainComplicationText.Builder(getShortTripTitle()).build())
                .setSmallImage(getIcon())
                .setMonochromaticImage(getMonoIcon())
                .build()
            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = PlainComplicationText.Builder(transport.number ?: transport.getLineName())
                    .build(),
                contentDescription = PlainComplicationText.Builder(
                    DESCRIPTION
                ).build()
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
        private const val TAG = "TransportType"
        private const val DESCRIPTION =
            "Transport type of the next leg of your journey."
    }
}
