package com.samleatherdale.tripwatch.wear.ui.complication

import android.util.Log
import androidx.wear.watchface.complications.data.*
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import com.samleatherdale.tripwatch.common.model.getTransportMode

class TransportTypeComplicationService : TripWatchComplicationService() {
    override fun getPreviewData(type: ComplicationType): ComplicationData {
        return when (type) {
            ComplicationType.SMALL_IMAGE -> SmallImageComplicationData.Builder(
                getPreviewIcon(),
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
                .build()
            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = PlainComplicationText.Builder("T1 Western Line").build(),
                contentDescription = PlainComplicationText.Builder(
                    DESCRIPTION
                )
                    .build()
            )
                .setSmallImage(getPreviewIcon())
                .build()
            else -> {
                if (Log.isLoggable(TAG, Log.WARN)) {
                    Log.w(TAG, "Unexpected preview complication type $type")
                }
                NoDataComplicationData()
            }
        }
    }

    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData? {
        val result = super.onComplicationRequest(request)
        if (result != null) {
            return result
        }
        val transport = details.fromInfo.transport ?: return getMissingDataComplication(request)
        val mode = getTransportMode(transport)

        return when (request.complicationType) {
            ComplicationType.SMALL_IMAGE -> SmallImageComplicationData.Builder(
                getIcon(),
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
                .setTitle(PlainComplicationText.Builder(mode?.niceName ?: "Trip").build())
                .setSmallImage(getIcon())
                .build()
            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = PlainComplicationText.Builder(transport.number ?: transport.getLineName())
                    .build(),
                contentDescription = PlainComplicationText.Builder(
                    DESCRIPTION
                ).build()
            )
                .setTapAction(getIntent())
                .setTitle(PlainComplicationText.Builder(mode?.niceName ?: "Trip").build())
                .setSmallImage(getIcon())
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
