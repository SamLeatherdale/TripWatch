package com.samleatherdale.tripwatch.common.network

interface IAppContainer {
    val tripPlanner: TripPlannerRepository
    val realtime: RealtimeRepository
}