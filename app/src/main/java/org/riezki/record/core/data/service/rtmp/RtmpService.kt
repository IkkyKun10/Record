package org.riezki.record.core.data.service.rtmp

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.github.only52607.compose.window.ComposeFloatingWindow
import com.github.only52607.compose.window.dragFloatingWindow
import com.pedro.common.ConnectChecker
import com.pedro.library.base.DisplayBase
import com.pedro.library.rtmp.RtmpDisplay
import com.pedro.library.rtsp.RtspDisplay
import com.sentuh.spres_robin.data.mapper.pad
import org.riezki.record.R
import org.riezki.record.core.data.service.ServiceHelper
import org.riezki.record.core.data.service.ServiceHelper.RTMP_URL
import org.riezki.record.core.data.service.record.RecordingState
import org.riezki.record.core.data.utils.Constant
import org.riezki.record.main.presenter.MainActivity
import org.riezki.record.main.presenter.ui.component.record.TimerFloatingComponent
import java.util.Timer
import kotlin.concurrent.fixedRateTimer
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * @author riezky maisyar
 */

class RtmpService : Service() /*SurfaceHolder.Callback*/ {

    private val floatingWindow by lazy {
        createFloatingWindow()
    }

    var isStreaming by mutableStateOf(false)
    private var displayBase: DisplayBase? = null
    private var rtmpUrl by mutableStateOf("")
    private var mediaProjectionManager: MediaProjectionManager? by mutableStateOf(null)
    private var mediaProjection: MediaProjection? = null

    private var duration: Duration = Duration.ZERO
    private lateinit var timer: Timer
    private var currentState = mutableStateOf(RecordingState.STOPPED)

    private var seconds = mutableStateOf("00")
    private var minutes = mutableStateOf("00")
    private var hours = mutableStateOf("00")

    private var resultCode = 1
    private var data: Intent? = null

    private val myConnectChecker = object : ConnectChecker {
        override fun onAuthError() {
            Log.e("RTMP Service", "RTMP Auth Error")
            stopStreaming()
        }

        override fun onAuthSuccess() {
            Log.i("RTMP Service", "RTMP Auth Success")
        }

        override fun onConnectionFailed(reason: String) {
            stopStreaming()
        }

        override fun onConnectionStarted(url: String) {
            Log.i("RTMP Service", "RTMP Connection Started")
        }

        override fun onConnectionSuccess() {
            Log.i("RTMP Service", "RTMP Connection Success")
        }

        override fun onDisconnect() {
            stopStreaming()
        }

        override fun onNewBitrate(bitrate: Long) {
            Log.i("RTMP Service", "New Bitrate: $bitrate")
        }

    }

    private val mediaProjectionCallback: MediaProjection.Callback = object : MediaProjection.Callback() {
        override fun onStop() {
            super.onStop()
            // Release resources if necessary
            if (mediaProjection != null) {
                mediaProjection?.unregisterCallback(this)
                mediaProjection = null
            }
        }

        override fun onCapturedContentResize(width: Int, height: Int) {
            super.onCapturedContentResize(width, height)
        }

        override fun onCapturedContentVisibilityChanged(isVisible: Boolean) {
            super.onCapturedContentVisibilityChanged(isVisible)
        }
    }

    private fun createFloatingWindow(): ComposeFloatingWindow =
        ComposeFloatingWindow(applicationContext).apply {
            setContent {
                TimerFloatingComponent(
                    modifier = Modifier
                        .dragFloatingWindow()
                        .padding(30.dp),
                    icon = R.drawable.live_broadcast_window,
                    hours = hours.value,
                    minutes = minutes.value,
                    seconds = seconds.value,
                    onStopClick = {
                        stopRecordingTimer()
                        stopStreaming()
                        resetTimer()
                        hide()
                    }
                )
            }
        }

//    override fun configBubble(): BubbleBuilder {
//        return BubbleBuilder(this)
//            .bubbleCompose {
//                TimerFloatingComponent(
//                    modifier = Modifier,
//                    icon = R.drawable.live_broadcast_window,
//                    hours = hours.value,
//                    minutes = minutes.value,
//                    seconds = seconds.value,
//                    onStopClick = {
//                        stopRecordingTimer()
//                        resetTimer()
//                        stopStreaming()
//                    }
//                )
//            }
//            // set start location for the bubble, (x=0, y=0) is the top-left
//            .startLocation(20, 20)    // in dp
//
//            // enable auto animate bubble to the left/right side when release, true by default
//            .enableAnimateToEdge(true)
//
//            // the more value (dp), the larger closeable-area
//            .distanceToClose(60)
//
//            .addFloatingBubbleListener(object : FloatingBubbleListener {
//                override fun onFingerMove(
//                    x: Float,
//                    y: Float
//                ) {
//                } // The location of the finger on the screen which triggers the movement of the bubble.
//
//                override fun onFingerUp(x: Float, y: Float) {}   // ..., when finger release from bubble
//                override fun onFingerDown(x: Float, y: Float) {} // ..., when finger tap the bubble
//            })
//
//            // set the clickable perimeter of the bubble in pixels (default = 5f)
//            .triggerClickablePerimeterPx(5f)
//    }
//
//    override fun configExpandedBubble(): ExpandedBubbleBuilder? = null

    override fun onBind(intent: Intent?): IBinder {
        return RtmpServiceBinder()
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        if (mediaProjectionManager != null) {
            data?.let {
                mediaProjection = mediaProjectionManager?.getMediaProjection(resultCode, it)
                mediaProjection?.registerCallback(mediaProjectionCallback, null)
            }
        }
    }

    fun initMediaProjectionManager(mediaProjectionManager: MediaProjectionManager) {
        this.mediaProjectionManager = mediaProjectionManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.let {
            rtmpUrl = it.getStringExtra(RTMP_URL) ?: ""
            resultCode = it.getIntExtra(ServiceHelper.RESULT_CODE, -1)
            data = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                it.getParcelableExtra(ServiceHelper.DATA_INTENT, Intent::class.java)
            } else {
                @Suppress("DEPRECATION")
                it.getParcelableExtra(ServiceHelper.DATA_INTENT)
            }
        }

        when (intent?.action) {
            Constant.ACTION_START_STREAMING -> {
                prepareStreamRtmp(rtmpUrl, resultCode, data!!)
                startStreaming(rtmpUrl)
                startRecordingTimer { hour, minute, second ->
                    Log.i("RtmpService", "onStartCommand: timer hour $hour, minute $minute, second $second")
                }
                Log.i("RtmpService", "onStartCommand: streaming start")
                show()
            }

            Constant.ACTION_STOP_STREAMING -> {
                stopRecordingTimer()
                resetTimer()
                stopStreaming()
                Log.i("RtmpService", "onStartCommand: streaming stop")
                hide()
            }
        }
        return super.onStartCommand(intent, flags, startId)
    }

    private fun prepareStreamRtmp(url: String, resultCode: Int, data: Intent) {
        if (url.startsWith("rtmp")) {
            displayBase = RtmpDisplay(applicationContext, true, myConnectChecker)
            displayBase?.setIntentResult(resultCode, data)
        } else {
            displayBase = RtspDisplay(applicationContext, true, myConnectChecker)
            displayBase?.setIntentResult(resultCode, data)
        }
        displayBase?.glInterface?.setForceRender(true)
    }

    private fun startStreaming(rtmpUrl: String) {
        if (data != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                ServiceCompat.startForeground(
                    this,
                    ID_NOTIFICATION,
                    createNotification(),
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION //or ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            } else {
                startForeground(ID_NOTIFICATION, createNotification())
            }
            displayBase?.let {
                if (!it.isStreaming) {
                    if (it.prepareAudio() && it.prepareVideo(
                            widthResolution,
                            heightResolution,
                            bitrate
                        )
                    ) {
                        it.startStream(rtmpUrl)
                        isStreaming = true
                    }
                }
            }
        }
    }

    private fun stopStreaming() {
        displayBase?.stopStream()
        isStreaming = false
        stopSelf()
    }

    private fun startRecordingTimer(onTick: (h: String, m: String, s: String) -> Unit) {
        currentState.value = RecordingState.STARTED
        timer = fixedRateTimer(initialDelay = 1000L, period = 1000L) {
            duration = duration.plus(1.seconds)
            updateTimeUnits()
            onTick(hours.value, minutes.value, seconds.value)
        }
    }

    private fun stopRecordingTimer() {
        if (this::timer.isInitialized) {
            timer.cancel()
        }
        currentState.value = RecordingState.STOPPED
    }

    private fun resetTimer() {
        duration = Duration.ZERO
        currentState.value = RecordingState.STOPPED
        updateTimeUnits()
    }

    private fun updateTimeUnits() {
        duration.toComponents { hours, minutes, seconds, _ ->
            this@RtmpService.hours.value = hours.toInt().pad()
            this@RtmpService.minutes.value = minutes.pad()
            this@RtmpService.seconds.value = seconds.pad()
        }
    }


    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            RTMP_CHANNEL_ID,
            "RTMP Streaming",
            NotificationManager.IMPORTANCE_LOW
        )
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }

    private fun createNotification(): Notification {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            12,
            notificationIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, RTMP_CHANNEL_ID)
            .setContentTitle("RTMP Streaming")
            .setContentText("Streaming video in progress...")
            .setSmallIcon(R.drawable.ic_sentuh_app)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

//    override fun surfaceDestroyed(holder: SurfaceHolder) {
//        if (displayBase?.isStreaming == true) {
//            displayBase?.stopStream()
//        }
//    }

    private fun show() {
        floatingWindow.show()
    }

    private fun hide() {
        floatingWindow.hide()
    }

    inner class RtmpServiceBinder : Binder() {
        fun getService(): RtmpService = this@RtmpService
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    companion object {
        const val RTMP_CHANNEL_ID = "rtmp_service_channel"
        const val ID_NOTIFICATION = 1
        private const val widthResolution = 1280
        private const val heightResolution = 720
        private const val bitrate = 3_000_000
    }
}