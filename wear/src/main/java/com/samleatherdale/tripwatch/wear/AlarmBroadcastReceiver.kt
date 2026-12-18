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
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.samleatherdale.tripwatch.common.model.AlarmSettings
import com.samleatherdale.tripwatch.wear.ui.activity.main.MainActivity
import com.samleatherdale.tripwatch.wear.ui.activity.main.MainActivityRoute
import com.samleatherdale.tripwatch.wear.ui.activity.main.TripViewModel
import com.samleatherdale.tripwatch.wear.util.Preferences

class AlarmBroadcastReceiver : BroadcastReceiver() {
    companion object {
        private const val TAG = "AlarmBroadcastReceiver"
        const val ALARM_CHANNEL_ID = "alarm_alert"
        private val LEGACY_ALARM_CHANNEL_IDS = listOf("alarm", "alarm_ring")
        private const val ALARM_CHANNEL_NAME = "Alarms"
        private const val ALARM_CHANNEL_DESCRIPTION = "Alarms for before a trip departs or arrives."
        const val EXTRA_ALARM_ID = "alarmId"
        const val EXTRA_ALARM_MESSAGE = "alarmMessage"
        private const val BASE_URI = "https://samleatherdale.com/tripwatch"

        fun createAlarmChannel(context: Context) {
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            // Drop the old channel, which played a one-shot sound. Deleting and
            // recreating the same id is asynchronous, so the ringing channel is new.
            LEGACY_ALARM_CHANNEL_IDS.forEach { notificationManager.deleteNotificationChannel(it) }
            if (notificationManager.getNotificationChannel(ALARM_CHANNEL_ID) != null) {
                return
            }
            val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val channel = NotificationChannel(
                ALARM_CHANNEL_ID,
                ALARM_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = ALARM_CHANNEL_DESCRIPTION
                // The system repeats this sound while the notification is insistent.
                // App-played audio is muted on Android 17 when the ringing service
                // is started from the background.
                setSound(
                    alarmUri,
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                enableVibration(false)
            }
            notificationManager.createNotificationChannel(channel)
        }

        fun createAlarmBroadcastUri(alarmId: String) = "$BASE_URI/alarm/broadcast/$alarmId"
        fun createAlarmEditUri(alarmId: String) = "$BASE_URI/alarm/edit/$alarmId"
        fun createAlarmLaunchUri(alarmId: String) = "$BASE_URI/alarm/launch/$alarmId"
        fun createAlarmNotificationUri(alarmId: String) = "$BASE_URI/alarm/notify/$alarmId"


        private fun getAlarmIntent(alarm: AlarmSettings): PendingIntent {
            val context = WearApp.getInstance().applicationContext
            val handleAlarmIntent = Intent(context, AlarmBroadcastReceiver::class.java)
                .setData(createAlarmBroadcastUri(alarm.alarmId).toUri())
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
                    .setData(createAlarmEditUri(alarmId).toUri())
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
            .setData(uri.toUri())
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        if (goToDestination) {
            val destination = intent.getStringExtra(MainActivity.EXTRA_START_DESTINATION)
            launchIntent.putExtra(MainActivity.EXTRA_START_DESTINATION, destination)
        }
        return launchIntent
    }

    private fun postFallbackNotification(
        context: Context,
        alarmId: String,
        message: String,
        destination: String?,
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        createAlarmChannel(context)
        val notification = AlarmRingService
            .buildBaseNotificationBuilder(context, alarmId, message, destination)
            .setAutoCancel(true)
            .build()
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(AlarmRingService.NOTIFICATION_ID, notification)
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

        val message = intent.getStringExtra(EXTRA_ALARM_MESSAGE) ?: "Trip alarm"
        val destination = intent.getStringExtra(MainActivity.EXTRA_START_DESTINATION)
        // One ongoing TripWatch notification, posted by the foreground service.
        // Fall back to a plain notification if an inexact alarm cannot start
        // the foreground service from the background.
        if (!AlarmRingService.start(context, alarmId, message, destination)) {
            postFallbackNotification(context, alarmId, message, destination)
        }

        try {
            context.startActivity(
                createLaunchIntent(
                    context,
                    intent,
                    createAlarmLaunchUri(alarmId),
                    true
                )
            )
        } catch (e: Exception) {
            Log.w(TAG, "Could not open the alarm screen", e)
        }
    }
}