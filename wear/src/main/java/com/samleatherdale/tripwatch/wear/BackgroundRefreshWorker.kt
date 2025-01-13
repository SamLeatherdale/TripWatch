package com.samleatherdale.tripwatch.wear

import android.content.Context
import android.util.Log
import androidx.work.*
import com.samleatherdale.tripwatch.common.network.AppContainer
import com.samleatherdale.tripwatch.wear.network.FetchTripService
import com.samleatherdale.tripwatch.wear.util.Preferences
import java.time.Duration

class BackgroundRefreshWorker(
    context: Context,
    workerParams: WorkerParameters
) :
    CoroutineWorker(context, workerParams) {

    private val fetchTripService = FetchTripService(
        container = AppContainer(context),
        preferences = Preferences(),
    )

    override suspend fun doWork(): Result {
        Log.d(TAG, "Starting background refresh")

        fetchTripService.clearStaleTrip()
        val result = fetchTripService.getTrips(null, listOf())

        return if (result.isFailure) {
            Log.w(TAG, "Connection error fetching", result.exceptionOrNull())
            Result.retry()
        } else {
            Log.d(TAG, "Background refresh complete")
            Result.success()
        }
    }

    companion object {
        private const val TAG = "BackgroundRefreshWorker"
        private const val UNIQUE_WORK_NAME = "backgroundTripRefresh"
        private const val UNIQUE_WORK_NAME_IMMEDIATE = "backgroundTripRefreshImmediate"

        fun scheduleOrCancel(interval: Int?) {
            val workManager = WorkManager
                .getInstance(WearApp.getInstance().applicationContext)

            if (interval == null) {
                Log.d(TAG, "Cancelling background refresh")
                workManager.cancelUniqueWork(UNIQUE_WORK_NAME)
                return
            }

            Log.d(TAG, "Scheduling background refresh every $interval minutes")
            val workRequest = PeriodicWorkRequest.Builder(
                BackgroundRefreshWorker::class,
                Duration.ofMinutes(interval.toLong())
            )
                .setConstraints(
                    Constraints.Builder()
                        .setRequiresBatteryNotLow(true)
                        .build()
                )
                .setBackoffCriteria(
                    BackoffPolicy.LINEAR,
                    Duration.ofMinutes(interval.toLong().div(3))
                )
                .build()

            workManager.enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
                workRequest
            )
        }

        fun scheduleImmediate() {
            Log.d(TAG, "Scheduling immediate background refresh")
            val workManager = WorkManager
                .getInstance(WearApp.getInstance().applicationContext)

            val workRequest = OneTimeWorkRequest.Builder(BackgroundRefreshWorker::class.java)
                .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
                .build()

            workManager.enqueueUniqueWork(
                UNIQUE_WORK_NAME_IMMEDIATE,
                ExistingWorkPolicy.REPLACE,
                workRequest
            )
        }

        fun testSchedule() {
            Log.d(TAG, "Scheduling background refresh in 10 seconds")
            val workManager = WorkManager
                .getInstance(WearApp.getInstance().applicationContext)

            val workRequest = OneTimeWorkRequest.Builder(BackgroundRefreshWorker::class.java)
                .setInitialDelay(Duration.ofSeconds(10))
                .build()

            workManager.enqueue(workRequest)
        }
    }
}