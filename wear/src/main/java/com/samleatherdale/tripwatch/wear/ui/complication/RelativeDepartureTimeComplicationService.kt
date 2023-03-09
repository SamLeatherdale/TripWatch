package com.samleatherdale.tripwatch.wear.ui.complication

import android.util.Log
import androidx.wear.watchface.complications.data.*
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.SuspendingComplicationDataSourceService
import com.samleatherdale.tripwatch.wear.App
import com.samleatherdale.tripwatch.wear.util.dataStore
import com.samleatherdale.tripwatch.wear.util.getCurrentTripDetails
import java.time.ZonedDateTime

class RelativeDepartureTimeComplicationService : SuspendingComplicationDataSourceService() {
    override fun getPreviewData(type: ComplicationType): ComplicationData {
        return when (type) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(
                text = PlainComplicationText.Builder("5m")
                    .build(),
                contentDescription = PlainComplicationText.Builder(DESCRIPTION)
                    .build()
            ).build()
            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = PlainComplicationText.Builder("departing in 5m")
                    .build(),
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
        val isUpcoming = time.isAfter(ZonedDateTime.now())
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

        val intent = ComplicationTapBroadcastReceiver.getToggleIntent(
            this,
            javaClass.name,
            request.complicationInstanceId
        )

        return when (request.complicationType) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(
                text = builder.build(),
                contentDescription = PlainComplicationText.Builder(DESCRIPTION)
                    .build()
            )
                .setTapAction(intent)
                .build()
            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = builder
                    .setText("${details.verb} ${if (isUpcoming) "in ^1" else "^1 ago"}")
                    .build(),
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
        private val style: TimeDifferenceStyle = TimeDifferenceStyle.SHORT_DUAL_UNIT
        private const val TAG = "RelativeComplication"
        private const val DESCRIPTION =
            "Relative departure time of upcoming or selected service."
    }
}
