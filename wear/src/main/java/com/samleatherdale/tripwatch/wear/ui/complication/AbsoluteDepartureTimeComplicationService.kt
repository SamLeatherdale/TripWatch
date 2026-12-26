package com.samleatherdale.tripwatch.wear.ui.complication

import android.text.format.DateFormat
import android.util.Log
import androidx.wear.watchface.complications.data.*
import androidx.wear.watchface.complications.data.formatting.ComplicationTextFormatting
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import com.samleatherdale.tripwatch.common.util.formatUserTime
import com.samleatherdale.tripwatch.wear.R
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
                        formatComplicationTime(sampleTime)
                    )
                ).build(),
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
        return when (request.complicationType) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(
                text = PlainComplicationText.Builder(
                    formatShortComplicationTime(time)
                ).build(),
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
                    WearApp.getInstance().getString(
                        R.string.complication_verb_time,
                        details.verbTitle(WearApp.getInstance()),
                        formatComplicationTime(details.timeEst)
                    )
                ).build(),
                contentDescription = PlainComplicationText.Builder(description()).build()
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
        private fun description() =
            WearApp.getInstance().getString(R.string.complication_desc_absolute_departure)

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
