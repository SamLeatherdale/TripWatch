package com.samleatherdale.tripwatch.wear.network

import android.util.Log
import androidx.annotation.VisibleForTesting
import com.samleatherdale.tripwatch.common.exception.TransportApiException
import com.samleatherdale.tripwatch.common.model.*
import com.samleatherdale.tripwatch.common.network.IAppContainer
import com.samleatherdale.tripwatch.wear.AlarmBroadcastReceiver
import com.samleatherdale.tripwatch.wear.WearApp
import com.samleatherdale.tripwatch.wear.model.TripUiState
import com.samleatherdale.tripwatch.wear.util.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import retrofit2.HttpException
import java.io.IOException
import java.time.ZonedDateTime

class FetchTripService(
    private val container: IAppContainer,
    private val preferences: PreferencesInterface,
) {
    companion object {
        private const val TAG = "TripRepository"
        private const val MAX_TRIP_COUNT = 10

        fun hasConnectionError(error: Throwable?) = error is IOException || error is HttpException
    }

    suspend fun getTrips(
        getMore: Int?,
        concatTripList: List<TripPlannerJourney>
    ): Result<TripResult> {
        val selectedTrip = preferences.getSelectedTrip()
        val result = getTripsInner(selectedTrip, getMore, concatTripList)
        return result.map {
            val tempState = it.state

            val scheduledTrip = preferences.getScheduledTrip()
            val journeys = tempState.journeys.sorted(
                scheduledTrip.isScheduleActive() && scheduledTrip?.isDeparture == false,
            )
            logUnknownTripTypes(journeys)

            val tripListState = tempState.copy(
                journeys = journeys
            )

            // Save results to datastore
            WearApp.getInstance().dataStore.setCachedTrips(tripListState)

            WearApp.getInstance().dataStore.setSelectedTrip(selectedTrip?.let {
                journeys.findTrackedTrip(selectedTrip)
            })

            notifyUpdatedServices()

            val alarms = rescheduleAllAlarms(journeys)
            return Result.success(
                TripResult(
                    state = tripListState,
                    alarms = alarms,
                    error = it.error
                )
            )
        }
    }

    @VisibleForTesting
    suspend fun getTripsInner(
        selectedTrip: SavedTripPlannerJourney?,
        getMore: Int?,
        concatTripList: List<TripPlannerJourney>
    ): Result<InnerResult> = coroutineScope {
        val currentTrip = preferences.getCurrentTrip()
        val scheduleSettings = if (getMore != null) {
            (getAnyActiveSchedule(selectedTrip)
                ?: ScheduledTripSettings.fromNow()).applyGetMore(getMore)
        } else getAnyActiveSchedule(selectedTrip)

        fun handleException(
            e: Throwable,
            tempState: TripUiState.Success? = null
        ): Result<InnerResult> {
            val ex = e.cause?.takeIf { e is CancellationException } ?: e
            if (hasConnectionError(ex) || ex is TransportApiException) {
                Log.e(TAG, ex.toString())
                return tempState?.let {
                    Result.success(InnerResult(state = tempState, error = ex))
                } ?: Result.failure(ex)
            } else {
                if (e is CancellationException) {
                    Log.v(TAG, "getTrips cancelled")
                }
                throw e
            }
        }

        val tripLists = try {
            if (currentTrip.isDepartureOnly()) {
                listOf(
                    container.tripPlanner.getStopDepartures(
                        stopId = currentTrip.origin.id,
                        excludedModes = currentTrip.origin.excludedModes
                            ?: preferences.getExcludedModes(),
                        scheduleSettings = scheduleSettings,
                    )
                )
            } else {
                getStopGroups(currentTrip.stops).map { it ->
                    async {
                        // If we don't catch the exception here, it will cancel the parent coroutine
                        // Instead, we want to catch it and return it as a result
                        runCatching {
                            container.tripPlanner.getTrips(
                                tripCount = MAX_TRIP_COUNT,
                                fromStop = it.first.id,
                                toStop = it.second.id,
                                excludedModes = it.first.excludedModes
                                    ?: preferences.getExcludedModes(),
                                scheduleSettings = scheduleSettings,
                            ).sortedBy { it.getDepartureEst() }
                        }
                    }
                }.awaitAll().map {
                    // Now we can throw the exception if there was one
                    it.getOrThrow()
                }
            }
        } catch (e: Throwable) {
            return@coroutineScope handleException(e)
        }

        var journeys = linkTrips(tripLists)
        if (getMore != null) {
            journeys = journeys.concat(concatTripList)
        }
        if (selectedTrip != null && journeys.findTrackedTrip(selectedTrip) == null) {
            journeys = listOf(selectedTrip.journey) + journeys
        }

        // No reason to continue if there are no trips
        if (journeys.isEmpty()) {
            return@coroutineScope Result.failure(TransportApiException("No trips found"))
        }
        val successTrips = TripUiState.Success(
            journeys = journeys
        )

        // Now start realtime augmentation
        val realtimeJourneys = try {
            container.realtime.getRealtimeForTrips(
                journeys = journeys
            )
        } catch (e: Throwable) {
            // We handle the exception here so that we can still return the successful trips
            return@coroutineScope handleException(e, successTrips)
        }

        return@coroutineScope Result.success(
            InnerResult(
                state = successTrips.copy(
                    journeys = realtimeJourneys
                ),
            )
        )
    }

    data class TripResult(
        val state: TripUiState.Success,
        val alarms: List<AlarmSettings>,
        val error: Throwable?,
    )

    @VisibleForTesting
    data class InnerResult(
        val state: TripUiState.Success,
        val error: Throwable? = null,
    )

    private fun logUnknownTripTypes(trips: List<TripPlannerJourney>) {
        trips.forEach { journey ->
            journey.legs.forEach { leg ->
                leg.transportation.parseTripId()?.let {
                    if (it.setType == null) {
                        logEvent("unknown_train_type") {
                            param("trip_id", it.fullTripId)
                            param("train_type", it.setLetter)
                            param("origin", leg.origin.name)
                            param("destination", leg.destination.name)
                        }
                    }
                }
            }
        }
    }

    fun clearStaleTrip(): Boolean {
        val savedTrip = preferences.getSelectedTrip() ?: return false
        if (savedTrip.journey.getArrivalEst().plusHours(1).isBefore(ZonedDateTime.now())) {
            Log.v(TAG, "Clearing stale trip")
            preferences.selectTrip(null)
            return true
        }
        return false
    }

    private fun getAnyActiveSchedule(selectedTrip: SavedTripPlannerJourney?): ScheduledTripSettings? {
        return selectedTrip?.scheduleSettings ?: preferences.getScheduledTrip()
            ?.takeIf { it.isActive }
    }

    private fun linkTrips(tripLists: List<List<TripPlannerJourney>>): List<TripPlannerJourney> {
        val subtrips = getSubtrips(tripLists[0], tripLists.drop(1))
        return subtrips.map { journeys ->
            // Create a new journey from the subtrips
            val first = journeys.first()
            if (journeys.size == 1) {
                return@map first
            }
            // Collapse any consecutive legs with the same ID
            val allLegs = journeys.flatMap { it.legs }
            val legs = mutableListOf(allLegs.first())
            for (i in 1 until allLegs.size) {
                val lastLeg = legs.last()
                val leg = allLegs[i]
                if (leg.getId() == lastLeg.getId() && leg.getId() != null) {
                    legs[legs.lastIndex] = lastLeg.append(leg)
                } else {
                    legs.add(leg)
                }
            }
            return@map first.copy(
                interchanges = legs.size - 1,
                legs = legs
            ).init(first.fetchedWithSchedule)
        }
    }

    private fun getSubtrips(
        subtrips: List<TripPlannerJourney>,
        restLists: List<List<TripPlannerJourney>>,
        parentNext: TripPlannerJourney? = null
    ): List<List<TripPlannerJourney>> {
        return subtrips.mapIndexed { index, trip ->
            val trips = if (restLists.isNotEmpty()) {
                getLinkedTrips(
                    trip,
                    if (subtrips.lastIndex == index) parentNext else subtrips[index + 1],
                    restLists
                ).map { listOf(trip) + it }
            } else {
                listOf(listOf(trip))
            }
            trips
        }.flatten()
    }

    private fun getLinkedTrips(
        current: TripPlannerJourney,
        next: TripPlannerJourney?,
        tripLists: List<List<TripPlannerJourney>>
    ): List<List<TripPlannerJourney>> {
        val list = tripLists[0]
        val restLists = tripLists.drop(1)
        val subtrips = list.filter { trip ->
            trip.getDepartureEst().isAfter(current.getArrivalEst())
                    && (next == null || trip.getDepartureEst().isBefore(next.getArrivalEst()))
        }
        return getSubtrips(subtrips, restLists, next)
    }


    private fun getStopGroups(stops: List<GenericStopFinderLocation>): List<Pair<GenericStopFinderLocation, GenericStopFinderLocation>> {
        return (1 until stops.size).map { Pair(stops[it - 1], stops[it]) }
    }


    private fun rescheduleAllAlarms(trips: List<TripPlannerJourney>): List<AlarmSettings> {
        val tripById = trips.associateBy { it.getId() }
        val alarms = preferences.getAlarms().map {
            // If the alarm has already gone off, don't reschedule it
            if (it.hasAlerted || !it.isActive) {
                return@map it
            }
            // If we can't find the trip, leave the alarm as is
            val trip = tripById[it.tripId] ?: return@map it

            // Cancel the existing alarm
            AlarmBroadcastReceiver.cancelAlarm(it)

            // Create a new alarm with the new time
            val leg = it.legIdx?.let { idx -> trip.legs[idx] }
            val alarm = it.setTrip(trip, leg)

            // Reschedule the alarm at the new time
            AlarmBroadcastReceiver.scheduleAlarm(alarm)
            alarm
        }
        preferences.setAlarms(alarms)
        return alarms
    }
}