package com.samleatherdale.tripwatch.wear.network

import android.util.Log
import com.samleatherdale.tripwatch.common.exception.TransportApiException
import com.samleatherdale.tripwatch.common.model.getTripPlannerResponseExample
import com.samleatherdale.tripwatch.common.network.IAppContainer
import com.samleatherdale.tripwatch.common.network.RealtimeRepository
import com.samleatherdale.tripwatch.common.network.TripPlannerRepository
import com.samleatherdale.tripwatch.wear.util.MockPreferences
import com.samleatherdale.tripwatch.wear.util.PreferencesInterface
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import java.net.UnknownHostException

class FetchTripServiceTest {
    private val tripPlannerRepository = mockk<TripPlannerRepository>()
    private val realtimeRepository = mockk<RealtimeRepository>()
    private val container = object : IAppContainer {
        override val tripPlanner: TripPlannerRepository = tripPlannerRepository
        override val realtime: RealtimeRepository = realtimeRepository
    }

    @Before
    fun setUp() {
        mockkStatic(Log::class)
        every { Log.d(any(), any()) } returns 0
        every { Log.e(any(), any()) } returns 0
        every { Log.i(any(), any()) } returns 0
        every { Log.v(any(), any()) } returns 0
        every { Log.w(any(), any<String>()) } returns 0
        every { Log.w(any(), any<Throwable>()) } returns 0
    }

    @Test
    fun handlesNetworkFailure() = runTest {
        coEvery {
            tripPlannerRepository.getTrips(any(), any(), any(), any(), any())
        } throws UnknownHostException("No network")
        val fetchTripService = FetchTripService(container, MockPreferences())

        var result: Result<FetchTripService.TripResult>? = null
        launch {
            result = fetchTripService.getTrips(null, listOf())
        }.join()
        assert(result?.exceptionOrNull() is UnknownHostException)
    }

    @Test
    fun throwsOnUnexpectedApiError() = runTest {
        coEvery {
            tripPlannerRepository.getTrips(any(), any(), any(), any(), any())
        } throws RuntimeException("Unexpected error")
        val fetchTripService = FetchTripService(container, MockPreferences())

        assertThrows(RuntimeException::class.java) {
            runTest {
                launch {
                    fetchTripService.getTrips(null, listOf())
                }.join()
            }
        }
    }

    @Test
    fun throwsOnUnexpectedInternalError() = runTest {
        val preferences = mockk<PreferencesInterface>()
        every {
            preferences.getCurrentTrip()
        } throws RuntimeException("Unexpected error")
        val fetchTripService = FetchTripService(container, preferences)

        assertThrows(RuntimeException::class.java) {
            runTest {
                launch {
                    fetchTripService.getTrips(null, listOf())
                }.join()
            }
        }
    }

    @Test
    fun recoversTripResultsIfRealtimeThrows() = runTest {
        coEvery {
            tripPlannerRepository.getTrips(any(), any(), any(), any(), any())
        } returns getTripPlannerResponseExample()
        coEvery {
            realtimeRepository.getRealtimeForTrips(any())
        } throws UnknownHostException("No network")

        val fetchTripService = FetchTripService(container, MockPreferences())

        var result: Result<FetchTripService.InnerResult>? = null
        launch {
            result = fetchTripService.getTripsInner(null, null, listOf())
        }.join()

        val tripResult = result?.getOrThrow() ?: throw RuntimeException("No result")
        assert(tripResult.state.journeys.isNotEmpty())
        assert(tripResult.error is UnknownHostException)
    }

    @Test
    fun returnsErrorIfTripsEmpty() = runTest {
        coEvery {
            tripPlannerRepository.getTrips(any(), any(), any(), any(), any())
        } returns listOf()

        val fetchTripService = FetchTripService(container, MockPreferences())

        var result: Result<FetchTripService.TripResult>? = null
        launch {
            result = fetchTripService.getTrips(null, listOf())
        }.join()

        assert(result?.exceptionOrNull() is TransportApiException)
    }

    @Test
    fun returnsNoErrorIfSuccessful() = runTest {
        coEvery {
            tripPlannerRepository.getTrips(any(), any(), any(), any(), any())
        } returns getTripPlannerResponseExample()
        coEvery {
            realtimeRepository.getRealtimeForTrips(any())
        } returns getTripPlannerResponseExample()

        val fetchTripService = FetchTripService(container, MockPreferences())

        var result: Result<FetchTripService.InnerResult>? = null
        launch {
            result = fetchTripService.getTripsInner(null, null, listOf())
        }.join()

        val tripResult = result?.getOrThrow() ?: throw RuntimeException("No result")
        assert(tripResult.state.journeys.isNotEmpty())
        assert(tripResult.error == null)
    }
}