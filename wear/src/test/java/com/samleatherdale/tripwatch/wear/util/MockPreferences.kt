package com.samleatherdale.tripwatch.wear.util

import android.content.SharedPreferences
import com.samleatherdale.tripwatch.common.model.AlarmSettings
import com.samleatherdale.tripwatch.common.model.SavedTrip
import com.samleatherdale.tripwatch.common.model.SavedTripPlannerJourney
import com.samleatherdale.tripwatch.common.model.ScheduledTripSettings

class MockPreferences(
    private val selectedTrip: SavedTripPlannerJourney? = null,
    private val scheduledTrip: ScheduledTripSettings? = null,
    private val currentTrip: SavedTrip = DEFAULT_TRIP,
    private val alarms: List<AlarmSettings> = emptyList()
) : PreferencesInterface {
    override fun getEditor(invalidate: Boolean): SharedPreferences.Editor =
        throw NotImplementedError()

    override fun getSelectedTrip(): SavedTripPlannerJourney? = selectedTrip

    override fun getScheduledTrip(): ScheduledTripSettings? = scheduledTrip

    override fun getCurrentTrip(): SavedTrip = currentTrip

    override fun getAlarms(): List<AlarmSettings> = alarms

    override fun setAlarms(alarms: List<AlarmSettings>) {

    }

    override fun selectTrip(savedTripPlannerJourney: SavedTripPlannerJourney?) {
        
    }
}