package com.samleatherdale.tripwatch.common.network

import android.content.Context

class AppContainer(context: Context) : IAppContainer {
    override val tripPlanner: TripPlannerRepository by lazy {
        MapsTripPlannerRepository(context)
    }
    override val realtime: RealtimeRepository by lazy {
        NoopRealtimeRepository()
    }
}