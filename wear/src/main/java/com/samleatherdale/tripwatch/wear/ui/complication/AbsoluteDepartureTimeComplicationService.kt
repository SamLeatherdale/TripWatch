package com.samleatherdale.tripwatch.wear.ui.complication

import android.util.Log
import androidx.wear.watchface.complications.data.*
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.SuspendingComplicationDataSourceService
import com.samleatherdale.tripwatch.wear.App
import com.samleatherdale.tripwatch.wear.util.dataStore
import com.samleatherdale.tripwatch.wear.util.getCurrentTripDetails
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.Temporal

class AbsoluteDepartureTimeComplicationService : SuspendingComplicationDataSourceService() {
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
        Log.v(TAG, "Received complication request")
        val details = App.getInstance().dataStore.getCurrentTripDetails()
            ?: return NoDataComplicationData()
        val time = details.timeEst

        val intent = ComplicationTapBroadcastReceiver.getToggleIntent(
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
                .build()
            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = PlainComplicationText.Builder(
                    "${details.verb} at ${formatComplicationTime(details.timeEst)}"
                ).build(),
                contentDescription = PlainComplicationText.Builder(DESCRIPTION).build()
            )
                .setTapAction(intent)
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
