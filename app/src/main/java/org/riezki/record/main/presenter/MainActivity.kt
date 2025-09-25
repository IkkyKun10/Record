package org.riezki.record.main.presenter

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.graphics.Rect
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import androidx.work.WorkManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.riezki.record.R
import org.riezki.record.camera.FullCameraActivity
import org.riezki.record.core.data.service.ServiceHelper
import org.riezki.record.core.data.service.record.RecordService
import org.riezki.record.core.data.service.rtmp.RtmpService
import org.riezki.record.core.data.service.screen.DetectScreenService
import org.riezki.record.core.data.utils.Constant
import org.riezki.record.core.domain.model.FileInfoDomain
import org.riezki.record.main.presenter.event.ActionEvent
import org.riezki.record.main.presenter.route.Route
import org.riezki.record.main.presenter.state.DayTimeState
import org.riezki.record.main.presenter.state.MainState
import org.riezki.record.main.presenter.state.RecordAndCameraState
import org.riezki.record.main.presenter.ui.component.home.LoadingDialog
import org.riezki.record.main.presenter.ui.screen.HomeScreen
import org.riezki.record.main.presenter.ui.screen.RecordPageScreen
import org.riezki.record.main.presenter.ui.screen.RtmpScreen
import org.riezki.record.main.utils.SenpressUtils
import org.riezki.record.main.utils.isServiceRunning
import org.riezki.record.ui.theme.RecordTheme
import java.util.Calendar
import kotlin.also
import kotlin.apply
import kotlin.collections.all
import kotlin.collections.forEach
import kotlin.jvm.java


@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        Log.d("MainActivity", "onNewIntent received with extras: ${intent.extras}")
        setIntent(intent)
    }

    private val viewModels: MainViewModel by viewModels()
    private lateinit var workManager: WorkManager

    private lateinit var mediaProjectionManager: MediaProjectionManager
    private var isRecordBound by mutableStateOf(false)
    private var isRtmpBound by mutableStateOf(false)
    private lateinit var recordService: RecordService
    private lateinit var rtmpService: RtmpService
    private var isEnterToPip by mutableStateOf(false)
    private var rtmpUrl by mutableStateOf("")
    private var mediaProjection: MediaProjection? = null

    private val isPipSupported by lazy {
        packageManager.hasSystemFeature(
            PackageManager.FEATURE_PICTURE_IN_PICTURE
        )
    }

    private val recordConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as RecordService.RecordServiceBinder
            recordService = binder.getService()
            isRecordBound = true
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isRecordBound = false
        }
    }

    private val rtmpConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as RtmpService.RtmpServiceBinder
            rtmpService = binder.getService()
            isRtmpBound = true
            Log.d("MainActivity", "onServiceConnected: isRtmpBound = $isRtmpBound")
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isRtmpBound = false
        }
    }

    private var layoutViewBounds = Rect()

    private val readWriteStorageMultiplePermissionsRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        when {
            perms[Manifest.permission.READ_EXTERNAL_STORAGE] == false -> {
                Toast.makeText(
                    this,
                    "Read storage permissions must be allowed",
                    Toast.LENGTH_SHORT
                ).show()
            }

            perms[Manifest.permission.WRITE_EXTERNAL_STORAGE] == false -> {
                Toast.makeText(
                    this,
                    "Write storage permissions must be allowed",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        perms.entries.forEach {
            Log.d("MainActivity", "${it.key} = ${it.value}")
        }
    }

    private val multiplePermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        when {
            perms[Manifest.permission.CAMERA] == false -> {
                Toast.makeText(
                    this,
                    "Camera permissions must be allowed",
                    Toast.LENGTH_SHORT
                ).show()
            }

            perms[Manifest.permission.RECORD_AUDIO] == false -> {
                Toast.makeText(
                    this,
                    "Record Audio permissions must be allowed",
                    Toast.LENGTH_SHORT
                ).show()
            }

            perms[Manifest.permission.ACCESS_NETWORK_STATE] == false -> {
                Toast.makeText(
                    this,
                    "Network state permissions must be allowed",
                    Toast.LENGTH_SHORT
                ).show()
            }

            perms[Manifest.permission.ACCESS_WIFI_STATE] == false -> {
                Toast.makeText(
                    this,
                    "Wifi state permissions must be allowed",
                    Toast.LENGTH_SHORT
                ).show()
            }

            perms[Manifest.permission.ACCESS_FINE_LOCATION] == false -> {
                Toast.makeText(
                    this,
                    "Location permissions must be allowed",
                    Toast.LENGTH_SHORT
                ).show()
            }

            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == false -> {
                Toast.makeText(
                    this,
                    "Location permissions must be allowed",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        perms.entries.forEach {
            Log.d("MainActivity", "multiple permissions request: ${it.key} = ${it.value}")
        }
    }

    private val requestMultiplePermissionAboveTiramisu = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        when {
            perms[Manifest.permission.POST_NOTIFICATIONS] == false -> {
                Toast.makeText(
                    this,
                    "Notification permissions must be allowed",
                    Toast.LENGTH_SHORT
                ).show()
            }

            perms[Manifest.permission.READ_MEDIA_AUDIO] == false -> {
                Toast.makeText(
                    this,
                    "Audio permissions must be allowed",
                    Toast.LENGTH_SHORT
                ).show()
            }

            perms[Manifest.permission.READ_MEDIA_IMAGES] == false -> {
                Toast.makeText(
                    this,
                    "Image permissions must be allowed",
                    Toast.LENGTH_SHORT
                ).show()
            }

            perms[Manifest.permission.READ_MEDIA_VIDEO] == false -> {
                Toast.makeText(
                    this,
                    "Video permissions must be allowed",
                    Toast.LENGTH_SHORT
                ).show()
            }

            else -> {
                Log.d("MainActivity", "requestPermissionAboveTiramisu permissions granted")
            }
        }

        perms.entries.forEach {
            Log.d("MainActivity", "requestPermissionAboveTiramisu: ${it.key} = ${it.value}")
        }
    }

    private val startRecordingLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data!!

            println("startRecordingLauncher: resultCode: ${result.resultCode}, data: $data")
            ServiceHelper.triggerStartRecordService(
                context = this,
                action = Constant.ACTION_SERVICE_START,
                intent = data,
                resultCode = result.resultCode
            )
        }
    }

    private val startOverlayLayoutServiceLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK && Settings.canDrawOverlays(this)) {
            println("requestOverlayLayoutServiceLauncher: resultCode: ${result.resultCode}")
        }
    }

    private val startLaunchInstalationPermsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { data ->
        if (data.resultCode == RESULT_OK) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                if (packageManager.canRequestPackageInstalls()) {
                    Log.d("MainActivity", "startLaunchInstalationPermsLauncher: success")
                } else {
                    Log.e("MainActivity", "startLaunchInstalationPermsLauncher: failed")
                }
            }
        }
    }

    private val startStreamingLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data!!
            println("startStreamingLauncher: resultCode: ${result.resultCode}, data: $data")
            ServiceHelper.triggerStartRtmpService(
                context = this,
                action = Constant.ACTION_START_STREAMING,
                rtmpUrl = rtmpUrl,
                intent = data,
                resultCode = result.resultCode
            )
            println("start streaming")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        workManager = WorkManager.getInstance(applicationContext)

        Log.d(
            "MainActivity",
            "checkDetectScreenServiceRunning: ${isServiceRunning(DetectScreenService::class.java)}"
        )

        if (!isServiceRunning(DetectScreenService::class.java)) {
            Intent(this, DetectScreenService::class.java).apply {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(this)
                    Log.d("MainActivity", "checkDetectScreenServiceRunning: is Running")
                }
            }
        }

        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
            startOverlayLayoutServiceLauncher.launch(intent)
        } else {
            Log.d("MainActivity", "canDrawOverlays: true")
        }

        when {

            !hasPermission(
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.CAMERA,
                Manifest.permission.ACCESS_WIFI_STATE,
                Manifest.permission.ACCESS_NETWORK_STATE,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) -> {
                multiplePermissionRequest.launch(
                    arrayOf(
                        Manifest.permission.RECORD_AUDIO,
                        Manifest.permission.CAMERA,
                        Manifest.permission.ACCESS_WIFI_STATE,
                        Manifest.permission.ACCESS_NETWORK_STATE,
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }

            Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> {
                if (!hasPermission(
                        Manifest.permission.POST_NOTIFICATIONS,
                        Manifest.permission.READ_MEDIA_AUDIO,
                        Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED,
                        Manifest.permission.READ_MEDIA_IMAGES,
                        Manifest.permission.READ_MEDIA_VIDEO
                    )
                ) {
                    requestMultiplePermissionAboveTiramisu.launch(
                        arrayOf(
                            Manifest.permission.POST_NOTIFICATIONS,
                            Manifest.permission.READ_MEDIA_AUDIO,
                            Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED,
                            Manifest.permission.READ_MEDIA_IMAGES,
                            Manifest.permission.READ_MEDIA_VIDEO
                        )
                    )
                }
            }

            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                if (!hasPermission(
                        Manifest.permission.POST_NOTIFICATIONS,
                        Manifest.permission.READ_MEDIA_AUDIO,
                        Manifest.permission.READ_MEDIA_IMAGES,
                        Manifest.permission.READ_MEDIA_VIDEO
                    )
                ) {
                    requestMultiplePermissionAboveTiramisu.launch(
                        arrayOf(
                            Manifest.permission.POST_NOTIFICATIONS,
                            Manifest.permission.READ_MEDIA_AUDIO,
                            Manifest.permission.READ_MEDIA_IMAGES,
                            Manifest.permission.READ_MEDIA_VIDEO
                        )
                    )
                }
            }

            else -> {
                Log.i("MainActivity", "onCreate: permissions granted")
            }
        }

        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
            if (!hasPermission(
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
            ) {
                readWriteStorageMultiplePermissionsRequest.launch(
                    arrayOf(
                        Manifest.permission.READ_EXTERNAL_STORAGE,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                    )
                )
            }
        }

        checkAndRequestUnknownSourcePermission()


        mediaProjectionManager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

        setContent {
            RecordTheme {

                val mainState by viewModels.mainState.collectAsState()
                val audioSource by viewModels.readAudioSource.collectAsState("Default")
                val videoWithHighQuality by viewModels.readWithHighVideoQuality.collectAsState(false)
                val readUrlDashboard by viewModels.readUrlDashboard.collectAsState("")
                val isScreenSaverOn by viewModels.readIsScreenSaverActiveOrNot.collectAsState(false)
                val dataSettingCms by viewModels.dataSettingCms.collectAsState()
                val deviceId by viewModels.readDeviceId.collectAsStateWithLifecycle()
                val isLoadingApp by viewModels.isLoadingApp.collectAsStateWithLifecycle()
                rtmpUrl = viewModels.readRtmpUrl.collectAsStateWithLifecycle().value
                val dataVideoFilesState by viewModels.dataVideoFilesState.collectAsStateWithLifecycle()
                val urlUpdateApk by viewModels.readUrlUpdateApk.collectAsStateWithLifecycle()
                val deviceName by viewModels.readDeviceName.collectAsStateWithLifecycle()
                val delayContentCms by viewModels.readDelayContentCms.collectAsStateWithLifecycle()
                val usernameCms by viewModels.usernameCms.collectAsStateWithLifecycle()

                val isRecordingState = remember(mainState.recordAndCameraState.isRecording) {
                    mainState.recordAndCameraState.isRecording
                }

                val isStreamingState = remember {
                    derivedStateOf { mainState.recordAndCameraState.isStreaming }
                }


                LaunchedEffect(Unit) {
                    viewModels.readScreenState.collect {
                        Log.i("MainActivity", "screenState: $it ")
                    }
                }

                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    if (isRecordBound && isRtmpBound) {
                        rtmpService.initMediaProjectionManager(mediaProjectionManager)
                        recordService.initMediaProjectionManager(mediaProjectionManager)

                        LaunchedEffect(
                            recordService.isRecording,
                            rtmpService.isStreaming
                        ) {
                            viewModels.onEvent(
                                ActionEvent.ActionRecordingState(
                                    RecordAndCameraState(
                                        isRecording = recordService.isRecording,
                                        isStreaming = rtmpService.isStreaming,
                                        isShowManagerFile = mainState.recordAndCameraState.isShowManagerFile,
                                    )
                                )
                            )
                        }
                        /*viewModels.onEvent(
                            ActionEvent.ActionRecordingState(
                                RecordAndCameraState(
                                    isRecording = recordService.isRecording,
                                    isStreaming = rtmpService.isStreaming
                                )
                            )
                        )*/

                        val actionStopFromRecorder = remember(intent) {
                            intent.extras?.getBoolean("stop_recorder") == true
                        }

                        LaunchedEffect(actionStopFromRecorder) {
                            Log.e(
                                "MainActivity",
                                "LaunchedEffect: actionStopFromRecorder: $actionStopFromRecorder"
                            )

                            if (actionStopFromRecorder) {
                                viewModels.onEvent(
                                    ActionEvent.ActionShowFileManagerScreen(isShowed = true)
                                )
                                // prevent re-triggering on recomposition or next intent reads
                                intent.removeExtra("stop_recorder")
                            }
                        }

                        NavigationMain(
                            modifier = Modifier,
                            mainState = mainState,
                            isRecordingState = isRecordingState,
                            onEvent = viewModels::onEvent,
                            onStopShareClick = { viewModels.onEvent(ActionEvent.ActionStopServer) },
                            onRecordClick = {
                                if (mainState.recordAndCameraState.isRecording) {
                                    ServiceHelper.triggerStopRecordService(
                                        this@MainActivity,
                                        Constant.ACTION_SERVICE_STOP,
                                    )
                                    viewModels.onEvent(
                                        ActionEvent.ActionShowFileManagerScreen(isShowed = true)
                                    )
                                } else {
                                    val screenCaptureIntent = mediaProjectionManager.createScreenCaptureIntent()
                                    startRecordingLauncher.launch(screenCaptureIntent)
                                    println("media projection dipanggil")
                                    viewModels.onEvent(
                                        ActionEvent.ActionShowFileManagerScreen(isShowed = false)
                                    )
                                }
                                Log.i("MainActivity", "isRecordingState: $isRecordingState")
                            },
                            recordService = recordService,
                            readVideoWithHighQuality = videoWithHighQuality,
                            readAudioSource = audioSource,
                            onCameraIconClick = { event ->
//                                    viewModels.onEvent(event)
                                /*viewModels.onEvent(
                                    ActionEvent.ActionShowFileManagerScreen(isShowed = false)
                                )*/
                                Intent(this@MainActivity, FullCameraActivity::class.java).also {
                                    it.putExtra("isEnterToPip", true)
                                    it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    it.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
                                    it.addFlags(Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
                                    startActivity(it)
                                }
                            },
                            onHomeClick = {
                                val intent = Intent(Intent.ACTION_MAIN)
                                intent.addCategory(Intent.CATEGORY_HOME)
                                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                                startActivity(intent)
                            },
                            urlDataStore = readUrlDashboard,
                            isScreenSaverOn = isScreenSaverOn,
                            dataSettingCms = dataSettingCms,
                            enterToPictureInPicture = {},
                            isLoadingApp = isLoadingApp,
                            context = this@MainActivity,
                            rtmpUrl = rtmpUrl,
                            onRtmpUrlChange = {
                                viewModels.onEvent(it)
                                if (mainState.recordAndCameraState.isStreaming) {
                                    ServiceHelper.triggerStopRtmpService(
                                        this@MainActivity,
                                        Constant.ACTION_STOP_STREAMING
                                    )
                                    println("stop streaming")
                                } else {
                                    val streamingIntent = mediaProjectionManager.createScreenCaptureIntent()
                                    startStreamingLauncher.launch(streamingIntent)
                                }
                            },
                            dataVideoFilesState = dataVideoFilesState,
                            isStreamingState = isStreamingState.value,
                            urlUpdateApk = urlUpdateApk,
                            deviceName = deviceName,
                            delayContentCms = delayContentCms,
                            usernameCms = usernameCms,
                            webSocketUrl = viewModels.webSocketUrl
                        )
                    }

                    if (isLoadingApp) {
                        LoadingDialog()
                    }
                }
            }
        }
    }

//    private fun refreshGaleryFile() {
//        MediaScannerConnection.scanFile(
//            this,
//            arrayOf<String>(hbRecorder.filePath),
//            null
//        ) { path, uri ->
//            Log.i("ExternalStorage", "Scanned $path:")
//            Log.i("ExternalStorage", "-> uri=$uri")
//        }
//    }

//    private fun updateGaleryUri() {
//        contentValues.clear()
//        contentValues.put(MediaStore.Video.Media.IS_PENDING, 0)
//        uri?.let {
//            contentResolver.update(it, contentValues, null, null)
//        }
//    }

    override fun onStart() {
        super.onStart()
        Intent(this, RecordService::class.java).also { intent ->
            bindService(intent, recordConnection, BIND_AUTO_CREATE)
        }
        Intent(this, RtmpService::class.java).also { intent ->
            bindService(intent, rtmpConnection, BIND_AUTO_CREATE)
        }
        workManager
            .getWorkInfosForUniqueWorkFlow(Constant.SEND_LOCATION_WORKER)
            .onEach {
                it.forEach { workInfo ->
                    Log.d("MainActivity", "info send location worker state: ${workInfo.state}")
                    Log.d(
                        "MainActivity",
                        "work periodicityInfo ${workInfo.periodicityInfo} progress: ${workInfo.progress}" +
                                " progressBytes ${workInfo.progress.keyValueMap}"
                    )
                }
            }
            .flowWithLifecycle(lifecycle)
            .launchIn(lifecycleScope)
    }


    override fun onStop() {
        super.onStop()
        unbindService(recordConnection)
        unbindService(rtmpConnection)
        isRecordBound = false
        isRtmpBound = false
    }

    private fun hasPermission(vararg perms: String): Boolean {
        return perms.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun checkAndRequestUnknownSourcePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (!packageManager.canRequestPackageInstalls()) {
                // Jika belum, arahkan pengguna ke pengaturan untuk memberikan izin
                val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                    data = Uri.parse("package:${applicationContext.packageName}")
                }
                startLaunchInstalationPermsLauncher.launch(intent)
            } else {
                // Izin sudah diberikan, lanjutkan proses instalasi
                Log.d("MainActivity", "checkAndRequestUnknownSourcePermission: Diizinkan")
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun NavigationMain(
    context: Context,
    modifier: Modifier = Modifier,
    mainState: MainState,
    isRecordingState: Boolean,
    onEvent: (ActionEvent) -> Unit,
    onStopShareClick: () -> Unit,
    onRecordClick: () -> Unit,
    onHomeClick: () -> Unit,
    urlDataStore: String,
    recordService: RecordService,
    readVideoWithHighQuality: Boolean,
    readAudioSource: String,
    onCameraIconClick: (ActionEvent) -> Unit,
    isScreenSaverOn: Boolean,
    dataSettingCms: Triple<String, String, String>,
    enterToPictureInPicture: () -> Unit,
    isLoadingApp: Boolean,
    rtmpUrl: String,
    onRtmpUrlChange: (ActionEvent) -> Unit,
    dataVideoFilesState: List<FileInfoDomain>,
    isStreamingState: Boolean,
    urlUpdateApk: String,
    deviceName: String,
    delayContentCms: String,
    usernameCms: String,
    webSocketUrl: String
) {
    val navController = rememberNavController()
    val backgroundStatic = R.drawable.bg_static

    val calendar = Calendar.getInstance()
    val year = remember { mutableIntStateOf(calendar.get(Calendar.YEAR)) }
    val month = remember { mutableIntStateOf(calendar.get(Calendar.MONTH)) }
    val dateOfDay = remember { mutableIntStateOf(calendar.get(Calendar.DAY_OF_MONTH)) }
    val hour = remember { mutableIntStateOf(calendar.get(Calendar.HOUR_OF_DAY)) }
    val minute = remember { mutableIntStateOf(calendar.get(Calendar.MINUTE)) }
    val day = remember { mutableStateOf("") }
    val monthName = remember { mutableStateOf("") }

    val updateClock = rememberUpdatedState(
        newValue = {
            calendar.timeInMillis = System.currentTimeMillis()
            year.intValue = calendar.get(Calendar.YEAR)
            month.intValue = calendar.get(Calendar.MONTH)
            dateOfDay.intValue = calendar.get(Calendar.DAY_OF_MONTH)
            hour.intValue = calendar.get(Calendar.HOUR_OF_DAY)
            minute.intValue = calendar.get(Calendar.MINUTE)
            day.value = SenpressUtils.getDayOfWeekName(calendar)
            monthName.value = SenpressUtils.getMonthName(calendar)
        }
    )

    LaunchedEffect(Unit) {
        launch(Dispatchers.IO) {
            while (true) {
                updateClock.value.invoke()
                delay(60_000)
            }
        }
    }

    val dayTimeState by remember {
        derivedStateOf {
            DayTimeState(
                hour = hour.intValue,
                minute = minute.intValue,
                day = day.value,
                dateOfDay = dateOfDay.intValue,
                monthName = monthName.value,
                year = year.intValue,
                month = month.intValue
            )
        }
    }

    Log.i(
        MainActivity::class.java.name,
        "NavigationMain: timer ${recordService.hours.value}:${recordService.minutes.value}:${recordService.seconds.value}"
    )

    SharedTransitionLayout {
        NavHost(navController, startDestination = Route.RecordPage) {
            composable<Route.Home> {
                HomeScreen(
                    modifier = modifier,
                    onRecordPageClick = {
//                        navController.navigate(Route.RecordPage(it))
                    },
                    onDashboardPageClick = {
                        navController.navigate(Route.DashboardPage)
                    },
                    onHomeClick = onHomeClick,
                    animateVisibilityScope = this,
                    isScreenSaverOn = isScreenSaverOn,
                    onClickSwitchScreenSaver = onEvent,
                    onClickSaveSettingCms = onEvent,
                    dataSettingCms = dataSettingCms,
                    backgroundResId = backgroundStatic,
                    dayTimeState = dayTimeState,
                    onDoneInputDelay = onEvent,
                    onGetUpdateApk = onEvent,
                    onGetRequestLoginAndRegisterCms = onEvent,
                    isLoadingApp = isLoadingApp,
                    urlUpdateApk = urlUpdateApk,
                    onUrlUpdateApkChange = onEvent,
                    deviceName = deviceName,
                    onDeviceNameChange = onEvent,
                    delayContentCms = delayContentCms,
                    usernameCms = usernameCms,
                    onCameraClickShow = {
                        onCameraIconClick(ActionEvent.ActionCameraState(isCameraOn = false))
                    },
                    webSocketUrl = webSocketUrl
                )
            }
            composable<Route.RecordPage> {
//                val recordResId = it.toRoute<Route.RecordPage>().recordResId

                val recordResId = R.drawable.record_ic_new

                RecordPageScreen(
                    modifier = modifier,
                    mainState = mainState,
                    recordResId = recordResId,
                    isRecordingState = isRecordingState,
                    animatedVisibilityScope = this,
                    onRecordPageClick = onRecordClick,
                    onCheckedSwitchVideoQualityChange = onEvent,
                    onCheckedAudioSourceChange = onEvent,
                    readVideoWithHighQuality = readVideoWithHighQuality,
                    readAudioSource = readAudioSource,
                    onStopShareClick = onStopShareClick,
                    onItemFileClick = onEvent,
                    onCameraIconClick = onCameraIconClick,
                    onClosePageClick = {
//                        navController.navigateUp()
                        val intent = Intent(Intent.ACTION_MAIN)
                        intent.addCategory(Intent.CATEGORY_HOME)
//                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        context.startActivity(intent)
//                        (context as MainActivity).finish()
                    },
                    backgroundResId = backgroundStatic,
                    dayTimeState = dayTimeState,
                    enterToPictureInPicture = enterToPictureInPicture,
                    context = context,
                    onPengamatClick = { event ->
                        onEvent(event)
                        navController.navigate(Route.RtmpPage(rtmpUrl))
                    },
                    rtmpUrl = rtmpUrl,
                    onRtmpUrlChange = onRtmpUrlChange,
                    dataVideoFilesState = dataVideoFilesState,
                    refreshVideoFiles = onEvent,
                    isStreamingState = isStreamingState,
                    dissmissFileManagerScreen = onEvent
                )
            }
            composable<Route.RtmpPage> {
                val urlRtmp = it.toRoute<Route.RtmpPage>()

                RtmpScreen(
                    modifier = modifier
                        .fillMaxSize(),
                    rtmpUrl = urlRtmp.urlRtmp
                )
            }
        }
    }
}