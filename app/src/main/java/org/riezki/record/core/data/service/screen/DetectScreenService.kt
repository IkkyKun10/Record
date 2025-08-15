package org.riezki.record.core.data.service.screen

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import org.riezki.record.R
import org.riezki.record.core.data.receiver.screen.ScreenDetectReceiver

/**
 * @author riezky maisyar
 */

class DetectScreenService : Service() {

    private lateinit var screenDetectionReceiver: ScreenDetectReceiver

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val intentFilter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SHUTDOWN)
        }
        screenDetectionReceiver = ScreenDetectReceiver()
        registerReceiver(screenDetectionReceiver, intentFilter)
        Log.d("DetectScreenService","Screen Detection Service Started")
        startForeground(30, createNotification().build())
        return START_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            SCREEN_DETECT_CHANNEL_ID,
            "SCREEN_DETECT",
            NotificationManager.IMPORTANCE_LOW
        )
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }

    private fun createNotification(): NotificationCompat.Builder {
        return NotificationCompat.Builder(this, SCREEN_DETECT_CHANNEL_ID)
            .setContentTitle("Screen Detection")
            .setSmallIcon(R.drawable.ic_sentuh_app)
            .setPriority(NotificationCompat.PRIORITY_LOW)
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(screenDetectionReceiver)
    }

    companion object {
        const val SCREEN_DETECT_CHANNEL_ID = "SCREEN_DETECT_CHANNEL_ID"
    }
}