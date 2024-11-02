package com.samleatherdale.tripwatch.wear

import android.content.Context
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContract
import androidx.core.app.ActivityOptionsCompat
import androidx.work.*
import com.samleatherdale.tripwatch.common.network.AppContainer
import com.samleatherdale.tripwatch.wear.ui.activity.main.TripViewModel
import com.samleatherdale.tripwatch.wear.util.Preferences
import java.time.Duration

class BackgroundRefreshWorker(
    context: Context,
    workerParams: WorkerParameters
) :
    CoroutineWorker(context, workerParams) {

    private val viewModel = TripViewModel(
        container = AppContainer(context),
        preferences = Preferences(),
        singlePermissionRequest = MockActivityResultLauncher(),
        checkPermission = {
            throw NotImplementedError("Mock never called")
        },
    )

    override suspend fun doWork(): Result {
        Log.d(TAG, "Starting background refresh")
        val result = viewModel.getTripsInner(null)

        return if (result.isFailure) {
            Log.e(TAG, "Error fetching", result.exceptionOrNull())
            Result.failure()
        } else if (viewModel.hasConnectionError(viewModel.error)) {
            Log.w(TAG, "Connection error fetching", viewModel.error)
            Result.retry()
        } else {
            Log.d(TAG, "Background refresh complete")
            Result.success()
        }
    }

    companion object {
        const val TAG = "BackgroundRefreshWorker"
        const val UNIQUE_WORK_NAME = "backgroundTripRefresh"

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

class MockActivityResultLauncher : ActivityResultLauncher<String>() {
    fun launch() {
        throw NotImplementedError("Mock never called")
    }

    override val contract: ActivityResultContract<String, *>
        get() = throw NotImplementedError("Mock never called")


    override fun unregister() {
        throw NotImplementedError("Mock never called")
    }

    override fun launch(input: String, options: ActivityOptionsCompat?) {
        throw NotImplementedError("Mock never called")
    }
}