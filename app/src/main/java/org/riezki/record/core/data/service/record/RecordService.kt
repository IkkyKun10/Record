package org.riezki.record.core.data.service.record

import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.media.MediaRecorder
import android.media.MediaScannerConnection
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Binder
import android.os.Build
import android.os.Environment
import android.os.IBinder
import android.provider.MediaStore
import android.util.DisplayMetrics
import android.util.Log
import android.view.Display
import android.view.WindowManager
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.app.NotificationCompat
import androidx.core.hardware.display.DisplayManagerCompat
import com.hbisoft.hbrecorder.HBRecorder
import com.hbisoft.hbrecorder.HBRecorderListener
import com.sentuh.spres_robin.data.mapper.formatTime
import com.sentuh.spres_robin.data.mapper.pad
import org.riezki.record.core.domain.local_persistent.SenpressDataStore
import org.riezki.record.main.presenter.ui.component.record.TimerFloatingComponent
import org.riezki.record.core.data.utils.Constant
import org.riezki.record.core.data.utils.Constant.NOTIFICATION_CHANNEL_ID
import org.riezki.record.core.data.utils.Constant.NOTIFICATION_CHANNEL_NAME
import org.riezki.record.core.data.utils.Constant.NOTIFICATION_ID
import org.riezki.record.main.utils.FileUtils
import com.torrydo.floatingbubbleview.FloatingBubbleListener
import com.torrydo.floatingbubbleview.service.expandable.BubbleBuilder
import com.torrydo.floatingbubbleview.service.expandable.ExpandableBubbleService
import com.torrydo.floatingbubbleview.service.expandable.ExpandedBubbleBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.riezki.record.R
import org.riezki.record.main.presenter.MainActivity
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Timer
import javax.inject.Inject
import kotlin.concurrent.fixedRateTimer
import kotlin.jvm.java
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds


/**
 * @author riezky maisyar
 */

@AndroidEntryPoint
class RecordService : ExpandableBubbleService(), HBRecorderListener {

//    private var systemHelper: SystemHelper? = null

    @Inject
    lateinit var dataStore: SenpressDataStore
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private lateinit var windowManager: WindowManager

    private lateinit var contentValues: ContentValues
    private var duration: Duration = Duration.ZERO
    private lateinit var timer: Timer
    private var notificationManager: NotificationManager? = null

    var mediaProjectionManager: MediaProjectionManager? by mutableStateOf(null)
    private var mediaProjection: MediaProjection? = null
    private var mediaRecoder: MediaRecorder? = null
    private var filePath: String? = null
    private lateinit var hbRecorder: HBRecorder
    private var uri: Uri? = null
    private var resultCode = 1
    private var data: Intent? = null

    private val binder = RecordServiceBinder()

    var seconds = mutableStateOf("00")
        private set
    var minutes = mutableStateOf("00")
        private set
    var hours = mutableStateOf("00")
        private set
    var currentState = mutableStateOf(RecordingState.STOPPED)
        private set
    var isRecording by mutableStateOf(false)

    override fun onCreate() {
        super.onCreate()
        mediaProjectionManager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        mediaRecoder = MediaRecorder()
//        UserAPI.getInstance().init(applicationContext)
        createNotificationChannel()
        hbRecorder = HBRecorder(applicationContext, this)
        hbRecorder.enableCustomSettings()
        hbRecorder.setVideoEncoder("H264")
        hbRecorder.setOutputFormat("DEFAULT")
//        systemHelper = SystemHelper()
        val coroutineException = CoroutineExceptionHandler { _, throwable ->
            Log.e("RecordService", "onCreate: ${throwable.message}")
        }
        contentValues = ContentValues()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        Log.i("RecordService", "isRecording: ${hbRecorder.isBusyRecording}")
        scope.launch(coroutineException + Dispatchers.IO) {
            delay(500L)
            launch {
                dataStore.readWithVideoHighQuality.collectLatest { isHigh ->
                    if (isHigh) {
                        hbRecorder.setVideoFrameRate(VideoFramRateQuality.HIGH.value)
                        hbRecorder.setVideoBitrate(VideoBitrateQuality.HIGH.value)
                        hbRecorder.recordHDVideo(true)
                    } else {
                        hbRecorder.setVideoFrameRate(VideoFramRateQuality.MEDIUM.value)
                        hbRecorder.setVideoBitrate(VideoBitrateQuality.MEDIUM.value)
                        hbRecorder.recordHDVideo(false)
                    }
                    println("Check Video Quality: $isHigh")
                }
            }
            launch {
                dataStore.readAudioSource.collectLatest { audioSource ->
                    when(audioSource) {
                        Constant.AUDIO_DEFAULT -> {
                            hbRecorder.setAudioSource("DEFAULT")
                        }
                        Constant.AUDIO_MIC -> {
                            hbRecorder.setAudioSource("MIC")
                        }
                    }
                    println("Check Audio Source: $audioSource")
                }
            }
        }

//        prepareStartRecording()
    }

    fun initMediaProjectionManager(mediaProjectionManager: MediaProjectionManager) {
        this.mediaProjectionManager = mediaProjectionManager
    }

    override fun configBubble(): BubbleBuilder? {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val metrics = DisplayMetrics()

        val width: Int
        val height: Int

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val defaultDisplay =
                DisplayManagerCompat.getInstance(this).getDisplay(Display.DEFAULT_DISPLAY)
            val displayContext = createDisplayContext(defaultDisplay!!)

            width = displayContext.resources.displayMetrics.widthPixels
            height = displayContext.resources.displayMetrics.heightPixels
            println("width record service: $width")
        } else {
            windowManager.defaultDisplay.getMetrics(metrics)
            width = metrics.widthPixels
            println("width record service under 30: $width")
        }


        return BubbleBuilder(this)
            .bubbleCompose {
                TimerFloatingComponent(
                    modifier = Modifier,
                    hours = hours.value,
                    minutes = minutes.value,
                    seconds = seconds.value,
                    onStopClick = {
                        stopRecordingTimer()
                        resetTimer()
                        stopForegroundService()
                        val intent = Intent(this@RecordService, MainActivity::class.java).apply {
                            addFlags(
                                Intent.FLAG_ACTIVITY_NEW_TASK or
                                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                            )
                            putExtra("stop_recorder", true)
                        }
                        startActivity(intent)
                    }
                )
            }
            // set start location for the bubble, (x=0, y=0) is the top-left
            .startLocation(550, 20)    // in dp

            // enable auto animate bubble to the left/right side when release, true by default
            .enableAnimateToEdge(true)

            // the more value (dp), the larger closeable-area
            .distanceToClose(60)

            .addFloatingBubbleListener(object : FloatingBubbleListener {
                override fun onFingerMove(x: Float, y: Float) {} // The location of the finger on the screen which triggers the movement of the bubble.
                override fun onFingerUp(x: Float, y: Float) {}   // ..., when finger release from bubble
                override fun onFingerDown(x: Float, y: Float) {} // ..., when finger tap the bubble
            })

            // set the clickable perimeter of the bubble in pixels (default = 5f)
            .triggerClickablePerimeterPx(5f)
    }

    override fun configExpandedBubble(): ExpandedBubbleBuilder? = null

    override fun onBind(intent: Intent?): IBinder? {
        return binder
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.let {
            resultCode = it.getIntExtra("resultCode", -1)
            data = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                it.getParcelableExtra("data", Intent::class.java)
            } else {
                @Suppress("DEPRECATION")
                it.getParcelableExtra("data")
            }
            println("onStartCommand: resultCode: $resultCode, data: $data")
        }

        when (intent?.action) {
            Constant.ACTION_SERVICE_START -> {
                setOutputPath()
                startForegroundService()
                startRecordingTimer { hour, minute, second ->
                    updateNotification(hour, minute, second)
                }
                minimize()
            }
            Constant.ACTION_SERVICE_STOP -> {
                stopRecordingTimer()
                resetTimer()
                stopForegroundService()
            }
        }
        return super.onStartCommand(intent, flags, startId)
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
            this@RecordService.hours.value = hours.toInt().pad()
            this@RecordService.minutes.value = minutes.pad()
            this@RecordService.seconds.value = seconds.pad()
        }
    }

    private fun startRecordingNative() {
        if (data != null) {
            mediaProjection = mediaProjectionManager?.getMediaProjection(Activity.RESULT_OK, data!!)
            mediaProjection?.apply {
                val metrics = DisplayMetrics()
//                (getSystemService(Context.WINDOW_SERVICE) as WindowManager).defaultDisplay.getMetrics(metrics)
                windowManager.defaultDisplay.getMetrics(metrics)
                val width = metrics.widthPixels
                val height = metrics.heightPixels

                mediaRecoder?.setVideoSize(width, height)
                try {
                    mediaRecoder?.start()
                    isRecording = true
                } catch (e: Exception) {
                    mediaRecoder?.stop()
                    isRecording = false
                    e.printStackTrace()
                }
            }
        }
    }

    private fun prepareStartRecording() {
        val mediaRecorder = MediaRecorder()
        filePath = getExternalFilesDir(Environment.DIRECTORY_MOVIES)?.absolutePath + "/screen_record.mp4"

        mediaRecorder.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setVideoSource(MediaRecorder.VideoSource.SURFACE)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setOutputFile(filePath)
            setVideoEncoder(MediaRecorder.VideoEncoder.H264)
            setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
            setVideoSize(1280, 720) // atur resolusi sesuai perangkat
            setVideoFrameRate(30) // atur frame rate
            setVideoEncodingBitRate(5 * 1024 * 1024) // atur bitrate
            prepare()
        }

        this.mediaRecoder = mediaRecorder
    }

    private fun stopRecordingNative() {
        mediaRecoder?.apply {
            stop()
            reset()
            release()
        }
        mediaProjection?.stop()
        isRecording = false
        println("stop recording native")
        stopSelf()
    }

    private fun startForegroundService() {
        if (data != null) {
            hbRecorder.apply {
                isAudioEnabled(true)
                startScreenRecording(data, resultCode)
                isRecording = true
                println("hbRecorder terpanggil")
            }
            val notification = createNotification("00:00:00")
            startForeground(NOTIFICATION_ID, notification.build())
        }
    }

    private fun stopForegroundService() {
        notificationManager?.cancel(NOTIFICATION_ID)
        hbRecorder.stopScreenRecording()
        isRecording = false
//        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
        println("stop hbrecorder service")
    }

    private fun updateNotification(hours: String, minutes: String, seconds: String) {
        notificationManager?.notify(
            NOTIFICATION_ID,
            createNotification(
                formatTime(
                    hours = hours,
                    minutes = minutes,
                    seconds = seconds,
                )
            ).build()
        )
    }

    private fun createNotification(contentText: String): NotificationCompat.Builder {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            notificationIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setContentTitle("Screen Recording")
            .setContentText(contentText)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                NOTIFICATION_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager?.createNotificationChannel(channel)
        }
    }

    private fun setOutputPath() {
        val filename = generateFileName() + "_sdt-record"
        val resolver = contentResolver
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            contentValues.put(MediaStore.Video.Media.TITLE, filename)
            contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
            contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
            contentValues.put(
                MediaStore.Video.Media.RELATIVE_PATH,
                Environment.DIRECTORY_MOVIES + File.separator + FileUtils.SENTUH_FOLDER
            )
            uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, contentValues)
            hbRecorder.fileName = filename
            hbRecorder.setOutputUri(uri)
        } else {
            hbRecorder.setOutputPath(
                Environment.getExternalStorageDirectory().toString() +
                        File.separator + Environment.DIRECTORY_MOVIES +
                        File.separator + FileUtils.SENTUH_FOLDER +
                        File.separator + filename
            )
        }
    }

    private fun generateFileName(): String {
        val formatter = SimpleDateFormat("ddMMMyy_HHmmss", Locale.getDefault())
        return formatter.format(Date())
    }

    private fun refreshGaleryFile() {
        MediaScannerConnection.scanFile(
            this,
            arrayOf<String>(FileUtils.dirSentuhRecorder.absolutePath), // FileUtils.dirSentuhRecorder.absolutePath
            null
        ) { path, uri ->
            Log.i("ExternalStorage", "Scanned $path:")
            Log.i("ExternalStorage", "-> uri=$uri")
        }
    }

    private fun updateGaleryUri() {
        contentValues.clear()
        contentValues.put(MediaStore.Video.Media.IS_PENDING, 0)
        uri?.let {
            contentResolver.update(it, contentValues, null, null)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }

    override fun HBRecorderOnStart() {
        Toast.makeText(applicationContext, "Mulai merekam", Toast.LENGTH_SHORT).show()
    }

    override fun HBRecorderOnComplete() {
        Toast.makeText(
            applicationContext,
            """
                                    Rekaman dalam proses menyimpan,
            Silahkan tunggu beberapa saat untuk menampilkan video yang sudah disimpan.
            """.trimIndent(),
            Toast.LENGTH_LONG
        ).show()
        isRecording = false
        //Update gallery depending on SDK Level
        if (hbRecorder.wasUriSet()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                updateGaleryUri()
            } else {
                refreshGaleryFile()
            }
        } else{
            refreshGaleryFile()
        }
    }

    override fun HBRecorderOnError(errorCode: Int, reason: String?) {
        Log.e(
            "SCREEN_RECORDER",
            "###################### HBRecorderOnError(ERROR_CODE: '${errorCode}', REASON: '${reason}'"
        )
    }

    override fun HBRecorderOnPause() {
        Toast.makeText(applicationContext, "Recorder OnPause", Toast.LENGTH_SHORT).show()
    }

    override fun HBRecorderOnResume() {
        Toast.makeText(applicationContext, "Recorder OnResume", Toast.LENGTH_SHORT).show()
    }

    fun getOutputFile(context: Context): Uri? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Menggunakan MediaStore untuk menyimpan file di Android 10 dan lebih baru
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, "screenRecording.mp4")
                put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/ScreenRecordings")
            }

            val resolver = context.contentResolver
            resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, contentValues)
        } else {
            // Untuk Android versi lebih lama, gunakan penyimpanan eksternal secara langsung
            val directory = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), "ScreenRecordings")
            if (!directory.exists()) {
                directory.mkdirs()
            }
            val file = File(directory, "screenRecording.mp4")
            Uri.fromFile(file)
        }
    }

    inner class RecordServiceBinder : Binder() {
        fun getService(): RecordService = this@RecordService
    }
}

enum class RecordingState {
    STARTED,
    PAUSED,
    STOPPED,
}