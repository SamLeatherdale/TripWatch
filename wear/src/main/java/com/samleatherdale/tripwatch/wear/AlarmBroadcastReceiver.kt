package com.samleatherdale.tripwatch.wear

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.samleatherdale.tripwatch.common.model.AlarmSettings
import com.samleatherdale.tripwatch.wear.ui.activity.main.MainActivity
import com.samleatherdale.tripwatch.wear.ui.activity.main.MainActivityRoute
import com.samleatherdale.tripwatch.wear.ui.activity.main.TripViewModel
import com.samleatherdale.tripwatch.wear.util.Preferences

class AlarmBroadcastReceiver : BroadcastReceiver() {
    companion object {
        private const val TAG = "AlarmBroadcastReceiver"
        const val ALARM_CHANNEL_ID = "alarm"
        private const val ALARM_CHANNEL_NAME = "Alarms"
        private const val ALARM_CHANNEL_DESCRIPTION = "Alarms for before a trip departs or arrives."
        const val EXTRA_ALARM_ID = "alarmId"
        const val EXTRA_ALARM_MESSAGE = "alarmMessage"
        private const val BASE_URI = "https://samleatherdale.com/tripwatch"

        fun createAlarmChannel(context: Context) {
            val channel = NotificationChannel(
                ALARM_CHANNEL_ID,
                ALARM_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = ALARM_CHANNEL_DESCRIPTION
            }
            // Register the channel with the system
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }

        fun createAlarmBroadcastUri(alarmId: String) = "$BASE_URI/alarm/broadcast/$alarmId"
        fun createAlarmEditUri(alarmId: String) = "$BASE_URI/alarm/edit/$alarmId"
        fun createAlarmLaunchUri(alarmId: String) = "$BASE_URI/alarm/launch/$alarmId"
        fun createAlarmNotificationUri(alarmId: String) = "$BASE_URI/alarm/notify/$alarmId"


        private fun getAlarmIntent(alarm: AlarmSettings): PendingIntent {
            val context = WearApp.getInstance().applicationContext
            val handleAlarmIntent = Intent(context, AlarmBroadcastReceiver::class.java)
                .setData(Uri.parse(createAlarmBroadcastUri(alarm.alarmId)))
                .putExtra(EXTRA_ALARM_ID, alarm.alarmId)
                .putExtra(
                    EXTRA_ALARM_MESSAGE,
                    alarm.getNotificationMessage(context)
                )
                .putExtra(
                    MainActivity.EXTRA_START_DESTINATION,
                    MainActivityRoute.serialize(MainActivityRoute.RingAlarm(alarm.alarmId))
                )
            return PendingIntent.getBroadcast(
                context,
                0,
                handleAlarmIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        /**
         * Handles scheduling the alarm with the system alarm manager.
         */
        fun scheduleAlarm(
            alarm: AlarmSettings,
        ) {
            val context = WearApp.getInstance().applicationContext
            val alarmManager = WearApp.getInstance().getAlarmManager()
            val pendingHandleAlarm = getAlarmIntent(alarm)
            val alarmId = alarm.alarmId
            val alarmTime = alarm.getAlarmTime()
            val epochMillis = alarmTime.toInstant().toEpochMilli()

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                WearApp.getInstance().getAlarmManager().canScheduleExactAlarms()
            ) {
                Log.v(TripViewModel.TAG, "Setting alarm for $alarmTime ($alarmId)")
                val editAlarmIntent = Intent(context, MainActivity::class.java)
                    .setData(Uri.parse(createAlarmEditUri(alarmId)))
                    .putExtra(
                        MainActivity.EXTRA_START_DESTINATION,
                        MainActivityRoute.serialize(
                            MainActivityRoute.ScheduleAlarm(
                                alarm.tripId,
                                alarm.legIdx?.toString()
                            )
                        )
                    )
                val pendingEditAlarm = PendingIntent.getActivity(
                    context, 0, editAlarmIntent,
                    PendingIntent.FLAG_IMMUTABLE
                )
                alarmManager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(
                        epochMillis,
                        pendingEditAlarm
                    ), pendingHandleAlarm
                )
            } else {
                Log.v(TripViewModel.TAG, "Setting idle wakeup for $alarmTime ($alarmId)")
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    epochMillis,
                    pendingHandleAlarm
                )
            }
        }

        fun cancelAlarm(alarm: AlarmSettings) {
            WearApp.getInstance().getAlarmManager().cancel(getAlarmIntent(alarm))
        }
    }

    private fun createLaunchIntent(
        context: Context,
        intent: Intent,
        uri: String,
        goToDestination: Boolean
    ): Intent {
        val launchIntent = Intent(context, MainActivity::class.java)
            .setData(Uri.parse(uri))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        if (goToDestination) {
            val destination = intent.getStringExtra(MainActivity.EXTRA_START_DESTINATION)
            launchIntent.putExtra(MainActivity.EXTRA_START_DESTINATION, destination)
        }
        return launchIntent
    }

    override fun onReceive(context: Context, intent: Intent) {
        Log.v(TAG, "Received alarm broadcast")

        val alarmId = intent.getStringExtra(EXTRA_ALARM_ID)
        if (alarmId.isNullOrEmpty()) {
            Log.e(TAG, "Alarm ID was null or empty")
            return
        }

        // First, clear out the alarm
        val preferences = Preferences()
        val alarms = preferences.getAlarms()
        val alarm = alarms.firstOrNull { it.alarmId == alarmId }
        if (alarm == null) {
            Log.e(TAG, "Alarm was not found, was it already cleared?")
            return
        }
        preferences.setAlarms(alarm.removeFromList(alarms) + listOf(alarm.setHasAlerted(true)))

        // Send a notification if the app is not running
        // https://developer.android.com/training/notify-user/build-notification
        val message = intent.getStringExtra(EXTRA_ALARM_MESSAGE)
        val builder = NotificationCompat.Builder(context, ALARM_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("TripWatch Alarm")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(
                PendingIntent.getActivity(
                    context,
                    0,
                    createLaunchIntent(context, intent, createAlarmNotificationUri(alarmId), false),
                    PendingIntent.FLAG_IMMUTABLE
                )
            )
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(context)) {
            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                notify(System.currentTimeMillis().toInt(), builder.build())
            }
        }

        // Try to launch the main activity, only works if the app is running
        // https://developer.android.com/guide/components/activities/background-starts
        context.startActivity(
            createLaunchIntent(
                context,
                intent,
                createAlarmLaunchUri(alarmId),
                true
            )
        )
    }
}