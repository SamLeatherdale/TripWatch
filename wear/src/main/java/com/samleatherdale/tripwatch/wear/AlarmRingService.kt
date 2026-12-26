package com.samleatherdale.tripwatch.wear

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import com.samleatherdale.tripwatch.common.R as CommonR
import com.samleatherdale.tripwatch.wear.ui.activity.main.MainActivity
import com.samleatherdale.tripwatch.wear.ui.util.infiniteVibrate

/**
 * Keeps a scheduled trip alarm audible and visible after the receiver returns.
 * The same notification the receiver used to post is the foreground-service
 * notification, so there is one TripWatch alarm the user can tap or dismiss.
 */
class AlarmRingService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private val stopRunnable = Runnable { stopRinging() }
    private var mediaPlayer: MediaPlayer? = null
    private var cancelVibration: (() -> Unit)? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopRinging()
            return START_NOT_STICKY
        }

        val alarmId = intent?.getStringExtra(AlarmBroadcastReceiver.EXTRA_ALARM_ID).orEmpty()
        val message = intent?.getStringExtra(AlarmBroadcastReceiver.EXTRA_ALARM_MESSAGE)
            ?: getString(R.string.alarm_fallback_message)
        val destination = intent?.getStringExtra(MainActivity.EXTRA_START_DESTINATION)
        AlarmBroadcastReceiver.createAlarmChannel(this)
        val notification = buildNotification(alarmId, message, destination)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        startRinging()
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        releaseRinging()
        super.onDestroy()
    }

    private fun buildNotification(
        alarmId: String,
        message: String,
        destination: String?,
    ): Notification {
        val dismissIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, AlarmRingService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return buildBaseNotificationBuilder(this, alarmId, message, destination)
            .setOngoing(true)
            .setDeleteIntent(dismissIntent)
            .addAction(0, getString(R.string.alarm_notification_stop), dismissIntent)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
            .apply {
                // Repeat the channel alarm sound until the notification is cancelled.
                flags = flags or Notification.FLAG_INSISTENT
            }
    }

    private fun startRinging() {
        releaseRinging()
        isRinging = true

        // AudioFlinger (AudioMix) and VibratorManagerService (*vibrator*) hold
        // system-managed partial wake locks while playback/vibration runs.
        cancelVibration = infiniteVibrate(this)

        val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        if (alarmUri != null) {
            try {
                mediaPlayer = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    setDataSource(this@AlarmRingService, alarmUri)
                    isLooping = true
                    setOnErrorListener { mp, what, extra ->
                        Log.w(TAG, "Alarm MediaPlayer error: what=$what extra=$extra")
                        mp.release()
                        if (mediaPlayer === mp) {
                            mediaPlayer = null
                        }
                        true
                    }
                    prepare()
                    start()
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to play alarm ringtone", e)
                mediaPlayer?.release()
                mediaPlayer = null
            }
        } else {
            Log.w(TAG, "No alarm ringtone URI is available")
        }
        handler.postDelayed(stopRunnable, RING_TIMEOUT_MS)
    }

    private fun stopRinging() {
        releaseRinging()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun releaseRinging() {
        isRinging = false
        handler.removeCallbacks(stopRunnable)
        mediaPlayer?.run {
            try {
                if (isPlaying) {
                    stop()
                }
            } catch (_: IllegalStateException) {
            }
            release()
        }
        mediaPlayer = null
        cancelVibration?.invoke()
        cancelVibration = null
    }

    companion object {
        private const val TAG = "AlarmRingService"
        const val ACTION_STOP = "com.samleatherdale.tripwatch.wear.action.STOP_ALARM"
        const val NOTIFICATION_ID = 1001
        private const val RING_TIMEOUT_MS = 5 * 60 * 1000L

        @Volatile
        var isRinging: Boolean = false
            private set

        fun buildBaseNotificationBuilder(
            context: Context,
            alarmId: String,
            message: String,
            destination: String?,
        ): NotificationCompat.Builder {
            val launch = Intent(context, MainActivity::class.java)
                .setData(AlarmBroadcastReceiver.createAlarmLaunchUri(alarmId).toUri())
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .putExtra(MainActivity.EXTRA_START_DESTINATION, destination)
            val contentIntent = PendingIntent.getActivity(
                context,
                0,
                launch,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            return NotificationCompat.Builder(context, AlarmBroadcastReceiver.ALARM_CHANNEL_ID)
                .setSmallIcon(CommonR.drawable.ic_notification)
                .setContentTitle(context.getString(R.string.alarm_notification_title))
                .setContentText(message)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(contentIntent)
        }

        fun start(
            context: Context,
            alarmId: String,
            message: String?,
            destination: String?,
        ): Boolean {
            val intent = Intent(context, AlarmRingService::class.java)
                .putExtra(AlarmBroadcastReceiver.EXTRA_ALARM_ID, alarmId)
                .putExtra(AlarmBroadcastReceiver.EXTRA_ALARM_MESSAGE, message)
                .putExtra(MainActivity.EXTRA_START_DESTINATION, destination)
            return try {
                androidx.core.content.ContextCompat.startForegroundService(context, intent)
                true
            } catch (e: Exception) {
                Log.w(TAG, "Could not start the alarm foreground service", e)
                false
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, AlarmRingService::class.java))
        }
    }
}
