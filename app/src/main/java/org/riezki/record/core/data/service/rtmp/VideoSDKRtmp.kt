package org.riezki.record.core.data.service.rtmp

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.app.NotificationCompat
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.JSONObjectRequestListener
import com.github.only52607.compose.window.ComposeFloatingWindow
import com.github.only52607.compose.window.dragFloatingWindow
import com.sentuh.spres_robin.data.mapper.pad
import live.videosdk.rtc.android.Meeting
import live.videosdk.rtc.android.Participant
import live.videosdk.rtc.android.VideoSDK
import live.videosdk.rtc.android.lib.JsonUtils
import live.videosdk.rtc.android.listeners.MeetingEventListener
import live.videosdk.rtc.android.model.LivestreamOutput
import org.json.JSONObject
import org.riezki.record.R
import org.riezki.record.core.data.service.ServiceHelper
import org.riezki.record.core.data.service.record.RecordingState
import org.riezki.record.core.data.utils.Constant
import org.riezki.record.main.presenter.ui.component.record.TimerFloatingComponent
import java.util.Timer
import kotlin.concurrent.fixedRateTimer
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * @author riezky maisyar
 */

class VideoSDKRtmp : Service() {

    private val floatingWindow by lazy {
        createFloatingWindow()
    }

    private var mediaProjectionManager: MediaProjectionManager? = null
    private var mediaProjection: MediaProjection? = null

    // declare the variables we will be using to handle the meeting
    private var meeting: Meeting? = null
    private var micEnabled = true
    private var webcamEnabled = true
    private var meetingId: String? = null
    private var resultCode: Int = 1
    private var data: Intent? = null
    private var rtmpUrl: String = ""
    var isStreaming by mutableStateOf(false)

    private val meetingEventStreamListener: MeetingEventListener = object : MeetingEventListener() {
        override fun onLivestreamStateChanged(livestreamState: String?) {
            when (livestreamState) {
                "LIVESTREAM_STARTING" -> Log.d(
                    "LivestreamStateChanged",
                    "Meeting livestream is starting"
                )

                "LIVESTREAM_STARTED" -> Log.d(
                    "LivestreamStateChanged",
                    "Meeting livestream is started"
                )

                "LIVESTREAM_STOPPING" -> Log.d(
                    "LivestreamStateChanged",
                    "Meeting livestream is stopping"
                )

                "LIVESTREAM_STOPPED" -> Log.d(
                    "LivestreamStateChanged",
                    "Meeting livestream is stopped"
                )
            }
        }
    }

    private var duration: Duration = Duration.ZERO
    private lateinit var timer: Timer
    private var currentState = mutableStateOf(RecordingState.STOPPED)

    private var seconds = mutableStateOf("00")
    private var minutes = mutableStateOf("00")
    private var hours = mutableStateOf("00")

    private fun createFloatingWindow(): ComposeFloatingWindow =
        ComposeFloatingWindow(applicationContext).apply {
            setContent {
                TimerFloatingComponent(
                    modifier = Modifier.dragFloatingWindow(),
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

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        meetingId = getMeetingId()
        mediaProjectionManager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

        VideoSDK.initialize(applicationContext)
        VideoSDK.config(TOKEN_VIDEO_SDK)

        meetingId?.let { meetingId ->
            meeting = VideoSDK.initMeeting(
                this,
                meetingId,
                "participantName",
                micEnabled,
                webcamEnabled,
                null,
                null,
                false,
                null,
                null
            )

            meeting?.addEventListener(meetingEventStreamListener)
            meeting?.addEventListener(meetingEventListener)

            meeting?.join()
        }

        Log.d("VideoSDK", "onCreate: $meetingId")
    }

    // creating the MeetingEventListener
    private val meetingEventListener: MeetingEventListener = object : MeetingEventListener() {
        override fun onMeetingJoined() {
            Log.d("#meeting", "onMeetingJoined()")
        }

        override fun onMeetingLeft() {
            Log.d("#meeting", "onMeetingLeft()")
            meeting = null
        }

        override fun onParticipantJoined(participant: Participant) {
            Toast.makeText(
                this@VideoSDKRtmp, participant.displayName + " joined",
                Toast.LENGTH_SHORT
            ).show()
        }

        override fun onParticipantLeft(participant: Participant) {
            Toast.makeText(
                this@VideoSDKRtmp, participant.displayName + " left",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onBind(intent: Intent?): IBinder {
        return VideoSDKRtmpBinder()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.let {
            rtmpUrl = it.getStringExtra(ServiceHelper.RTMP_URL) ?: ""
            resultCode = it.getIntExtra(ServiceHelper.RESULT_CODE, -1)
            data = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                it.getParcelableExtra(ServiceHelper.DATA_INTENT, Intent::class.java)
            } else {
                @Suppress("DEPRECATION")
                it.getParcelableExtra(ServiceHelper.DATA_INTENT)
            }
        }

        when (intent?.action) {
            Constant.ACTION_VIDEO_SDK_STREAM_START -> {
                startStreaming()
                startRecordingTimer { h, m, s ->
                    Log.d(
                        VideoSDKRtmp::class.java.simpleName,
                        "VideoSDK Rtmp -> hour: $h, minute: $m, second: $s"
                    )
                }
                show()
            }

            Constant.ACTION_VIDEO_SDK_STREAM_STOP -> {
                stopStreaming()
                stopRecordingTimer()
                resetTimer()
                hide()
            }
        }

        return super.onStartCommand(intent, flags, startId)
    }

    private fun startStreaming() {
        if (data != null) {
            VideoSDK.createScreenShareVideoTrack("h720p_5fps", data, applicationContext) {
                meeting?.enableScreenShare(it)
                Log.i(TAG, "enableScreen")

                val config = JSONObject()
                val layout = JSONObject()
                JsonUtils.jsonPut(layout, "type", "GRID")
                JsonUtils.jsonPut(layout, "priority", "SPEAKER")
                JsonUtils.jsonPut(layout, "gridSize", 4)
                JsonUtils.jsonPut(config, "layout", layout)
                JsonUtils.jsonPut(config, "theme", "DARK")

                val outputs = arrayListOf<LivestreamOutput>()
                outputs.add(LivestreamOutput(rtmpUrl, null))
                meeting?.startLivestream(outputs, config)


                startForeground(NOTIFICATION_ID, createNotification())
                isStreaming = true
                Log.i(TAG, "startStreaming: $rtmpUrl")
            }
        }
    }

    private fun stopStreaming() {
        meeting?.disableScreenShare()
        meeting?.stopLivestream()
        meeting?.leave()
        isStreaming = false
        stopSelf()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            VIDEOSDK_RTMP_CHANNEL,
            "VideoSDK RTMP Streaming",
            NotificationManager.IMPORTANCE_LOW
        )
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, VIDEOSDK_RTMP_CHANNEL)
            .setContentTitle("RTMP Streaming")
            .setContentText("Streaming VideoSDK RTC in progress...")
            .setSmallIcon(R.drawable.ic_sentuh_app)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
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
            this@VideoSDKRtmp.hours.value = hours.toInt().pad()
            this@VideoSDKRtmp.minutes.value = minutes.pad()
            this@VideoSDKRtmp.seconds.value = seconds.pad()
        }
    }

    private fun show() {
        floatingWindow.show()
    }

    private fun hide() {
        floatingWindow.hide()
    }

    override fun onDestroy() {
        super.onDestroy()
        meeting?.removeEventListener(meetingEventStreamListener)
        meeting?.removeEventListener(meetingEventListener)
    }

    private fun getMeetingId(token: String? = TOKEN_VIDEO_SDK): String? {
        var meetingId: String? = null
        // We will use VideoSDK rooms API endpoint to create a meetingId
        AndroidNetworking.post("https://api.videosdk.live/v2/rooms")
            .addHeaders("Authorization", token) // We will pass the token in the headers
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {
                override fun onResponse(response: JSONObject) {
                    try {
                        meetingId = response.getString("roomId")
                        Log.i("VideoSDKRtmp","MeetingId: $meetingId")
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onError(anError: ANError) {
                    anError.printStackTrace()
                }
            })
        //we will return the meetingId which we got from the response of the api
        return meetingId
    }

    inner class VideoSDKRtmpBinder : Binder() {
        fun getService(): VideoSDKRtmp = this@VideoSDKRtmp
    }

    companion object {
        const val TOKEN_VIDEO_SDK =
            "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJhcGlrZXkiOiI2MDgwNDllOC02OGUwLTRmYWMtYmMxZi0yMDliMmFjNGU5ZGUiLCJwZXJtaXNzaW9ucyI6WyJhbGxvd19qb2luIl0sImlhdCI6MTczMzU5MDA5NSwiZXhwIjoxODkxMzc4MDk1fQ.xTadmWE429jcZxhYBdRb1Lm2AggSP-fXuBk4nwLIE44"
        const val API_KEY_SENPRESS = "3b1036ef8255e68149b1c33ad1491e26ff69aa30c6f47528f84a7eaa842b3786"
        const val NOTIFICATION_ID = 7
        const val VIDEOSDK_RTMP_CHANNEL = "VideoSDK_RTMP_CHANNEL"
        const val TAG = "VideoSDKRtmp"
    }

}