package com.samleatherdale.tripwatch.wear.ui.complication

import android.util.Log
import androidx.wear.watchface.complications.data.*
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import com.samleatherdale.tripwatch.common.util.formatStationName
import com.samleatherdale.tripwatch.common.util.getNameParts
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.WearApp

class PlatformComplicationService : TripWatchComplicationService() {
    override fun getPreviewData(type: ComplicationType): ComplicationData {
        return when (type) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(
                text = PlainComplicationText.Builder("P1").build(),
                contentDescription = PlainComplicationText.Builder(description())
                    .build()
            )
                .setTitle(PlainComplicationText.Builder(WearApp.getInstance().getString(R.string.complication_title_depart)).build())
                .setSmallImage(getPreviewIcon())
                .setMonochromaticImage(getMonoPreviewIcon())
                .build()

            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = PlainComplicationText.Builder("P1 - Central").build(),
                contentDescription = PlainComplicationText.Builder(description())
                    .build()
            )
                .setTitle(PlainComplicationText.Builder(WearApp.getInstance().getString(R.string.complication_title_depart)).build())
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
        val details = this.getCurrentTripDetails(includeChangeover = false)
            ?: return getMissingDataComplication(request)
        val platformInfo = if (details.onFinalLeg) details.toInfo else details.fromInfo
        val nameParts = getNameParts(platformInfo.name)
        val platform = nameParts.platform

        return when (request.complicationType) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(
                text = PlainComplicationText.Builder(platform.ifBlank { nameParts.station })
                    .build(),
                contentDescription = PlainComplicationText.Builder(description())
                    .build()
            )
                .setTapAction(getIntent())
                .setTitle(PlainComplicationText.Builder(details.verbTitle(WearApp.getInstance())).build())
                .setSmallImage(getIcon())
                .setMonochromaticImage(getMonoIcon())
                .build()

            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = PlainComplicationText.Builder(
                    listOf(
                        platform,
                        formatStationName(nameParts.getStationAndDetail())
                    ).filter { it.isNotBlank() }.joinToString(" - ")
                ).build(),
                contentDescription = PlainComplicationText.Builder(description()).build()
            )
                .setTapAction(getIntent())
                .setTitle(PlainComplicationText.Builder(details.verbTitle(WearApp.getInstance())).build())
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
        private fun description() =
            WearApp.getInstance().getString(R.string.complication_desc_platform)
    }
}
