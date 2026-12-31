package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R

/**
 * Foreground service skeleton for maintaining BLE telemetry notifications and
 * Wi-Fi microSD batch transfers from the Black Box ESP32-S3 Mini locket.
 *
 * Compliant with Android 14+ foregroundServiceType="connectedDevice|dataSync".
 */
class LocketSyncService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ensureChannels(this)
        val notification = buildSyncNotification("Connected to BlackBox-S3-01 · Local Hub Ready")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        if (intent?.action == ACTION_STOP) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
        return START_NOT_STICKY
    }

    private fun buildSyncNotification(statusText: String): Notification {
        val launchIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        return NotificationCompat.Builder(this, CHANNEL_SYNC_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(statusText)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .build()
    }

    companion object {
        const val CHANNEL_SYNC_ID = "black_box_sync_channel"
        const val CHANNEL_SOS_ID = "black_box_sos_channel"
        const val NOTIFICATION_ID = 4201
        const val ACTION_START = "com.example.action.START_SYNC_SERVICE"
        const val ACTION_STOP = "com.example.action.STOP_SYNC_SERVICE"

        fun ensureChannels(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(NotificationManager::class.java) ?: return
                val syncChannel = NotificationChannel(
                    CHANNEL_SYNC_ID,
                    context.getString(R.string.notif_channel_sync_name),
                    NotificationManager.IMPORTANCE_LOW,
                ).apply {
                    description = context.getString(R.string.notif_channel_sync_desc)
                }
                val sosChannel = NotificationChannel(
                    CHANNEL_SOS_ID,
                    context.getString(R.string.notif_channel_sos_name),
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = context.getString(R.string.notif_channel_sos_desc)
                    enableVibration(true)
                }
                manager.createNotificationChannel(syncChannel)
                manager.createNotificationChannel(sosChannel)
            }
        }
    }
}
