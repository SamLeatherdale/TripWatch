package com.samleatherdale.tripwatch.wear.ui.complication

import android.text.format.DateFormat
import android.util.Log
import androidx.wear.watchface.complications.data.*
import androidx.wear.watchface.complications.data.formatting.ComplicationTextFormatting
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import com.samleatherdale.tripwatch.common.util.formatUserTime
import com.samleatherdale.tripwatch.wear.WearApp
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale

class AbsoluteDepartureTimeComplicationService : TripWatchComplicationService() {
    override fun getPreviewData(type: ComplicationType): ComplicationData {
        val sampleTime = LocalTime.of(10, 6).atDate(LocalDate.now()).atZone(ZoneId.systemDefault())
        return when (type) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(
                text = PlainComplicationText.Builder(formatShortComplicationTime(sampleTime)).build(),
                contentDescription = PlainComplicationText.Builder(DESCRIPTION)
                    .build()
            )
                .setTitle(PlainComplicationText.Builder("Depart").build())
                .setSmallImage(getPreviewIcon())
                .setMonochromaticImage(getMonoPreviewIcon())
                .build()
            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = PlainComplicationText.Builder("Depart: ${formatComplicationTime(sampleTime)}").build(),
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
        return when (request.complicationType) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(
                text = PlainComplicationText.Builder(
                    formatShortComplicationTime(time)
                ).build(),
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
                    "${details.verb}: ${formatComplicationTime(details.timeEst)}"
                ).build(),
                contentDescription = PlainComplicationText.Builder(DESCRIPTION).build()
            )
                .setTapAction(getIntent())
                .setTitle(
                    PlainComplicationText.Builder(getLongTripTitle()).build()
                )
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
        private const val TAG = "AbsoluteComplication"
        private const val DESCRIPTION =
            "Absolute departure time of upcoming or selected service."

        fun toIcuTimeZoneId(zone: ZoneId): String = when (zone) {
            is java.time.ZoneOffset -> if (zone.totalSeconds == 0) "UTC" else "GMT${zone.id}"
            else -> zone.id
        }

        fun formatShortComplicationTime(time: ZonedDateTime): String {
            val context = WearApp.getInstance()
            val formatting = ComplicationTextFormatting(Locale.getDefault())
            return formatting.getFormattedTimeForShortText(
                time.toInstant().toEpochMilli(),
                android.icu.util.TimeZone.getTimeZone(toIcuTimeZoneId(time.zone)),
                DateFormat.is24HourFormat(context)
            ) ?: formatComplicationTime(time)
        }

        fun formatComplicationTime(time: ZonedDateTime): String {
            return formatUserTime(context = WearApp.getInstance(), time = time, suffix = false)
        }
    }
}
