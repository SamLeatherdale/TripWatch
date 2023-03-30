package com.samleatherdale.tripwatch.wear.ui.complication.helper

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.util.Log
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester
import com.samleatherdale.tripwatch.wear.App
import com.samleatherdale.tripwatch.wear.ui.activity.main.MainActivity
import com.samleatherdale.tripwatch.wear.ui.complication.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ComplicationTapBroadcastReceiver : BroadcastReceiver() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onReceive(context: Context, intent: Intent) {
        Log.v(TAG, "Received update broadcast")
        // Retrieve complication values from Intent's extras.
        val extras = intent.extras ?: return
        val dataSource = extras.getString(EXTRA_DATA_SOURCE_COMPONENT) ?: return

        // Required when using async code in onReceive().
        val result = goAsync()

        // Launches coroutine to update the DataStore counter value.
        scope.launch {
            try {
                // Open the app
                context.startActivity(
                    Intent(
                        context,
                        MainActivity::class.java
                    ).addFlags(FLAG_ACTIVITY_NEW_TASK)
                )

                // TODO Get the new data

                // Request an update for the complication that has just been tapped, that is,
                // the system call onComplicationUpdate on the specified complication data
                // source.
                val updateRequester =
                    ComplicationDataSourceUpdateRequester.create(
                        context = context,
                        complicationDataSourceComponent = ComponentName(context, dataSource)
                    )
                Log.v(TAG, "Update all complications")
                updateRequester.requestUpdateAll()

//                Log.v(TAG, "Update complication $complicationId")
//                updateRequester.requestUpdate(complicationId)
            } finally {
                // Always call finish, even if cancelled
                result.finish()
            }
        }
    }

    companion object {
        private const val TAG = "ComplicationBroadcastReceiver"
        private const val EXTRA_DATA_SOURCE_COMPONENT =
            "com.samleatherdale.tripwatch.complication.action.DATA_SOURCE_COMPONENT"
        private const val EXTRA_COMPLICATION_ID =
            "com.samleatherdale.tripwatch.complication.action.COMPLICATION_ID"

        fun getLauncherIntent(
            context: Context,
        ): PendingIntent {
            val intent = Intent(context, MainActivity::class.java)

            return PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        /**
         * Returns a pending intent, suitable for use as a tap intent, that causes a complication to be
         * toggled and updated.
         */
        fun getTapIntent(
            context: Context,
            dataSource: String,
            complicationId: Int
        ): PendingIntent {

            val intent = Intent(context, ComplicationTapBroadcastReceiver::class.java)
            intent.putExtra(EXTRA_DATA_SOURCE_COMPONENT, dataSource)
            intent.putExtra(EXTRA_COMPLICATION_ID, complicationId)

            // Pass complicationId as the requestCode to ensure that different complications get
            // different intents.
            return PendingIntent.getBroadcast(
                context,
                complicationId,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
        }

        /**
         * Broadcast intents to update all complications that we manage.
         */
        fun updateAll() {
            val complications = listOf(
                AbsoluteDepartureTimeComplicationService::class.java,
                PlatformComplicationService::class.java,
                RelativeDepartureTimeComplicationService::class.java,
                TransportTypeComplicationService::class.java,
                TripProgressComplicationService::class.java
            )
            complications.forEach {
                val updateRequester =
                    ComplicationDataSourceUpdateRequester.create(
                        context = App.getInstance(),
                        complicationDataSourceComponent = ComponentName(App.getInstance(), it)
                    )
                updateRequester.requestUpdateAll()
            }
        }
    }
}
