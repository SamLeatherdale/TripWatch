package com.samleatherdale.tripwatch.wear.ui.complication

import android.util.Log
import androidx.wear.watchface.complications.data.*
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.Temporal

class AbsoluteDepartureTimeComplicationService : TripWatchComplicationService() {
    override fun getPreviewData(type: ComplicationType): ComplicationData {
        val time = formatComplicationTime(LocalTime.of(10, 6))
        return when (type) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(
                text = PlainComplicationText.Builder(time).build(),
                contentDescription = PlainComplicationText.Builder(DESCRIPTION)
                    .build()
            ).build()
            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = PlainComplicationText.Builder("departing at $time").build(),
                contentDescription = PlainComplicationText.Builder(DESCRIPTION)
                    .build()
            ).build()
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
        Log.v(TAG, "Received complication request")

        val intent = ComplicationTapBroadcastReceiver.getLauncherIntent(
            this,
            javaClass.name,
            request.complicationInstanceId
        )

        return when (request.complicationType) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(
                text = PlainComplicationText.Builder(
                    formatComplicationTime(time)
                ).build(),
                contentDescription = PlainComplicationText.Builder(DESCRIPTION)
                    .build()
            )
                .setTapAction(intent)
                .setTitle(PlainComplicationText.Builder(getShortTripTitle()).build())
                .setSmallImage(getIcon())
                .build()
            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = PlainComplicationText.Builder(
                    "${details.verb} at ${formatComplicationTime(details.timeEst)}"
                ).build(),
                contentDescription = PlainComplicationText.Builder(DESCRIPTION).build()
            )
                .setTapAction(intent)
                .setTitle(PlainComplicationText.Builder(tripTitle).build())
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
        private const val TAG = "AbsoluteComplication"
        private const val DESCRIPTION =
            "Absolute departure time of upcoming or selected service."

        fun formatComplicationTime(time: Temporal): String {
            return DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).format(time)
        }
    }
}
