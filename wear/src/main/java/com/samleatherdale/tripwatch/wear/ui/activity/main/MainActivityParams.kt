package com.samleatherdale.tripwatch.wear.ui.activity.main

import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.common.model.TripPlannerLeg
import com.samleatherdale.tripwatch.common.model.TripPlannerStop

data class MainActivityParams(
    val tripId: String? = null,
    val trip: TripPlannerJourney? = null,
    val legIdx: Int? = null,
    val leg: TripPlannerLeg? = null,
    val stopId: String? = null,
    val stop: TripPlannerStop? = null,
)