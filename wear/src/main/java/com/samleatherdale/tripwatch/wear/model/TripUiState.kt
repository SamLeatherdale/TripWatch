package com.samleatherdale.tripwatch.wear.model

import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.common.util.ZonedDateTimeSerializer
import com.samleatherdale.tripwatch.wear.ui.activity.main.REFRESH_INTERVAL_MS
import kotlinx.serialization.Serializable
import java.time.Duration
import java.time.ZonedDateTime

sealed interface TripUiState {
    @Serializable
    data class Success(
        val journeys: List<TripPlannerJourney>,
        @Serializable(with = ZonedDateTimeSerializer::class)
        val fetchTime: ZonedDateTime = ZonedDateTime.now(),
    ) : TripUiState {
        fun isFresh(buffer: Duration) =
            Duration.between(fetchTime, ZonedDateTime.now()) < (Duration.ofMillis(
                REFRESH_INTERVAL_MS
            ) + buffer)
    }

    data object Initial : TripUiState
}