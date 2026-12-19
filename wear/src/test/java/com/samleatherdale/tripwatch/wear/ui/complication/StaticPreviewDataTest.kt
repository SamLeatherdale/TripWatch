package com.samleatherdale.tripwatch.wear.ui.complication

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.icu.util.TimeZone
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.formatting.ComplicationTextFormatting
import androidx.wear.watchface.complications.data.parser.StaticPreviewDataParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [34])
class StaticPreviewDataTest {
    private val context: Context
        get() = RuntimeEnvironment.getApplication()

    @Test
    fun allComplicationStaticPreviewsParseAllSupportedTypes() {
        val expectations = listOf(
            AbsoluteDepartureTimeComplicationService::class.java to listOf(
                ComplicationType.SHORT_TEXT,
                ComplicationType.LONG_TEXT,
            ),
            PlatformComplicationService::class.java to listOf(
                ComplicationType.SHORT_TEXT,
                ComplicationType.LONG_TEXT,
            ),
            RelativeDepartureTimeComplicationService::class.java to listOf(
                ComplicationType.SHORT_TEXT,
                ComplicationType.LONG_TEXT,
            ),
            TransportTypeComplicationService::class.java to listOf(
                ComplicationType.MONOCHROMATIC_IMAGE,
                ComplicationType.SMALL_IMAGE,
                ComplicationType.SHORT_TEXT,
                ComplicationType.LONG_TEXT,
            ),
            TripProgressComplicationService::class.java to listOf(
                ComplicationType.SHORT_TEXT,
                ComplicationType.LONG_TEXT,
                ComplicationType.RANGED_VALUE,
            ),
        )

        expectations.forEach { (serviceClass, types) ->
            val component = ComponentName(context, serviceClass)
            val previewData = StaticPreviewDataParser.parsePreviewData(context, component)
            assertNotNull("Static preview failed to parse for ${serviceClass.simpleName}", previewData)
            types.forEach { type ->
                assertNotNull(
                    "Missing static preview type $type for ${serviceClass.simpleName}",
                    previewData!![type]
                )
            }
        }
    }

    @Test
    fun icuTimeZoneNormalizationProducesMatchingShortText() {
        val instant = Instant.parse("2026-07-15T00:06:00Z") // 10:06 AEST (+10:00)
        val regionTime = ZonedDateTime.ofInstant(instant, ZoneId.of("Australia/Sydney"))
        val offsetTime = ZonedDateTime.ofInstant(instant, ZoneOffset.ofHours(10))
        val formatting = ComplicationTextFormatting(Locale.US)

        listOf(false, true).forEach { use24Hour ->
            val regionText = formatting.getFormattedTimeForShortText(
                regionTime.toInstant().toEpochMilli(),
                TimeZone.getTimeZone(AbsoluteDepartureTimeComplicationService.toIcuTimeZoneId(regionTime.zone)),
                use24Hour
            )
            val offsetText = formatting.getFormattedTimeForShortText(
                offsetTime.toInstant().toEpochMilli(),
                TimeZone.getTimeZone(AbsoluteDepartureTimeComplicationService.toIcuTimeZoneId(offsetTime.zone)),
                use24Hour
            )
            assertNotNull(regionText)
            assertEquals(regionText, offsetText)
            assertTrue("Expected short text <= 7 chars, got '$regionText'", regionText!!.length <= 7)
            assertTrue("Expected local 10:06 hour, got '$regionText'", regionText.startsWith("10:06"))
        }
    }
}
