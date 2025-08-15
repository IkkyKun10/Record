package org.riezki.record.main.presenter

import android.annotation.SuppressLint
import android.app.Activity.WIFI_SERVICE
import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkAddress
import android.net.wifi.WifiManager
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.riezki.record.core.data.http_share.FileHttpServer
import org.riezki.record.core.data.mapper.generateQRCode
import org.riezki.record.core.domain.local_persistent.SenpressDataStore
import org.riezki.record.core.domain.model.DataResource
import org.riezki.record.core.domain.repository.SenpressRepository
import org.riezki.record.main.presenter.event.ActionEvent
import org.riezki.record.main.presenter.state.MainState
import org.riezki.record.main.utils.FileUtils
import org.riezki.record.main.utils.NameUtils
import org.riezki.record.main.utils.SenpressUtils
import java.io.File
import java.net.Inet4Address
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlin.math.roundToLong

/**
 * @author riezky maisyar
 */

@HiltViewModel
class MainViewModel @Inject constructor(
    private val dataStore: SenpressDataStore,
    private val senpressRepository: SenpressRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private var fileHttpServer: FileHttpServer? = null
    private val mutex by lazy { Mutex() }

    private val _isLoadingApp = MutableStateFlow(false)
    val isLoadingApp = _isLoadingApp.asStateFlow()

    private val _mainState = MutableStateFlow(MainState())
    val mainState = _mainState.asStateFlow()

    val readWithHighVideoQuality = dataStore.readWithVideoHighQuality
    val readAudioSource = dataStore.readAudioSource
    val readUrlDashboard = dataStore.readUrlDashboard
    val readIsScreenSaverActiveOrNot = dataStore.readIsScreenSaverActiveOrNot
    val readDeviceId = dataStore.readDeviceId.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(),
        ""
    )
    val readRtmpUrl = dataStore.readRtmpUrl.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(),
        ""
    )
    val dataVideoFilesState = senpressRepository.getAllVideoFiles().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(),
        emptyList()
    )
    val readUrlUpdateApk = dataStore.readUrlUpdateApk.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(),
        SenpressUtils.LINK_UPDATE_APK
    )
    val readDeviceName = dataStore.readDeviceName.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(),
        ""
    )
    val readDelayContentCms = dataStore.readDelayContentCms.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(),
        ""
    )
    val usernameCms = dataStore.readUsernameCms.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(),
        ""
    )
    val readScreenState = dataStore.readScreenState

    private val listResource = mutableListOf<DataResource>()

    val dataSettingCms = combine(
        dataStore.readHostUrl,
        dataStore.readTemplateId,
        dataStore.readIdDeviceInUrl
    ) { urlHost, idContent, idDevice ->
        Log.i(TAG, "Data Setting Cms: $urlHost, $idContent, $idDevice")
        Triple(urlHost, idContent, idDevice)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(),
        Triple("", "", "")
    )

    var webSocketUrl by mutableStateOf("")
        private set
    private var urlHost by mutableStateOf("")
    private var idDevice by mutableStateOf("")

    fun onEvent(event: ActionEvent) {
        when (event) {
            is ActionEvent.ActionRecordingState -> {
                _mainState.update {
                    it.copy(
                        recordAndCameraState = event.recordAndCameraState,
                    )
                }
            }

            is ActionEvent.ActionCameraState -> {
                _mainState.update {
                    it.copy(
                        recordAndCameraState = it.recordAndCameraState.copy(isCameraOn = event.isCameraOn)
                    )
                }
            }

            is ActionEvent.ActionStartServer -> {
                Log.i(TAG, "onEvent: ActionStartServer")
                startServer(event.fileInfoDomain.path.toString(), event.context)
            }

            ActionEvent.ActionStopServer -> {
                fileHttpServer?.stop()
            }

            is ActionEvent.ActionSetAudioSource -> {
                setAudioSource(event.audioSource)
            }

            is ActionEvent.ActionSetVideoSettingWithHighQuality -> {
                setVideoWithHighQuality(event.isHighQuality)
            }

            is ActionEvent.ActionSetUrlDashboard -> {
                setUrlDashboard(event.url)
            }

            is ActionEvent.ActionSetScreenSaverOn -> {
                setScreenSaverOnActiveOrNot(event.isScreenSaverOn)
            }

            is ActionEvent.ActionSaveSettingCms -> {
                saveSettingCms(event.urlHost, event.webSocketUrl)
            }

            is ActionEvent.ActionSetDelayContentCms -> {
                saveDelayContentCms(event.delay)
            }

            is ActionEvent.ActionDownloadUpdateApk -> {
                getDownloadUpdateApk(event.url)
            }

            is ActionEvent.ActionForLoginAndRegisterCms -> {
                val getDeviceCodeId = getDeviceBoardId(event.context)
                val getWifiLevel = getWifiSignalLevel(event.context)
                val getIpLocal = getIpAddress(event.context)
            }

            is ActionEvent.ActionSetRtmpUrl -> {
                saveRtmpUrl(event.url)
            }

            is ActionEvent.ActionRefreshDataVideoFiles -> {
                viewModelScope.launch {
                    delay(2000)
                    insertVideoFiles(FileUtils.getFilesInDirectory(FileUtils.dirSentuhRecorder))
                }
            }

            is ActionEvent.ActionSetUrlUpdateApk -> {
                saveUrlUpdateApk(event.url)
            }

            is ActionEvent.ActionDeviceName -> {
                saveDeviceName(event.deviceName)
            }

            is ActionEvent.ActionShowFileManagerScreen -> {
                val currentRecordState = mainState.value.recordAndCameraState
                _mainState.update {
                    it.copy(
                        recordAndCameraState = currentRecordState.copy(isShowManagerFile = event.isShowed)
                    )
                }
            }
        }
    }

    private fun getDownloadUpdateApk(apkUrl: String) = viewModelScope.launch {
        try {
            _isLoadingApp.update { true }
            println("url: $apkUrl")
            println("getDownloadUpdateApk: dipanggil")
            senpressRepository.downloadAndInstallApk(apkUrl) {
                _isLoadingApp.update { false }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun startServer(pathFile: String, context: Context) = viewModelScope.launch(
        Dispatchers.IO + SupervisorJob()
    ) {
        launch {
            mutex.withLock {
                val ipAddress = getIpAddress(context)
                _mainState.update { it.copy(isLoading = true) }
                fileHttpServer = FileHttpServer(context, NameUtils.PORT, pathFile)
                fileHttpServer?.start()
                val bitmap = generateQRCode("http://$ipAddress:${NameUtils.PORT}")
                bitmap?.let { bmp ->
                    _mainState.update {
                        it.copy(
                            bitmapQrCode = bmp,
                            isLoading = false
                        )
                    }
                }
            }
        }
    }

    private fun getIpAddress(context: Context): String {
        val wifiManager = context.getSystemService(WIFI_SERVICE) as WifiManager
        val ipAddress = wifiManager.connectionInfo.ipAddress

        val ipAddressDeprecated = buildString {
            append(ipAddress and 0xff)
            append(".")
            append(ipAddress shr 8 and 0xff)
            append(".")
            append(ipAddress shr 16 and 0xff)
            append(".")
            append(ipAddress shr 24 and 0xff)
        }

        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val alternativeIpAddress = connectivityManager
            .getLinkProperties(connectivityManager.activeNetwork)
            ?.linkAddresses
            ?.get(0)
            ?.address
            ?.hostAddress

        val ip4Address = connectivityManager.getLinkProperties(connectivityManager.activeNetwork)
            ?.linkAddresses
            ?.map(LinkAddress::getAddress)
            ?.firstOrNull { it is Inet4Address }
            ?.hostAddress

        Log.i("TAG", "getIPAddress: $alternativeIpAddress")
        Log.i("TAG", "getIP4Address: $ip4Address")

        return ip4Address.toString() ?: "0.0"
    }

    private fun getWifiSignalLevel(context: Context): Int {
        // Mendapatkan instance dari WifiManager
        val wifiManager = context.getSystemService(WIFI_SERVICE) as WifiManager
        val wifiInfo = wifiManager.connectionInfo

        // Mendapatkan level sinyal WiFi (dBm)
        val level = WifiManager.calculateSignalLevel(wifiInfo.rssi, 5)
        val rssi = wifiInfo.rssi

        return level
    }

    @SuppressLint("HardwareIds")
    private fun getDeviceBoardId(context: Context): String {
        val id = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        return id
    }

    private fun getMacAddress(): String? {
        try {
            val process = Runtime.getRuntime().exec("cat /sys/class/net/wlan0/address")
            process.inputStream.bufferedReader().use {
                return it.readLine()?.trim()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }

    private fun setVideoWithHighQuality(isHight: Boolean) = viewModelScope.launch {
        dataStore.saveVideoQualityToDataStore(isHight)
    }

    private fun setAudioSource(source: String) = viewModelScope.launch {
        dataStore.saveAudioQualityToDataStore(source)
    }

    private fun setUrlDashboard(url: String) = viewModelScope.launch {
        dataStore.saveUrlDashboard(url)
    }

    private fun setScreenSaverOnActiveOrNot(isScreenSaverOn: Boolean) = viewModelScope.launch {
        dataStore.saveScreenSaverIsActiveOrNot(isScreenSaverOn)
    }

    private fun saveSettingCms(urlHost: String, webSocketUrl: String) = viewModelScope.launch {
        dataStore.saveHostUrl(urlHost)
        dataStore.saveWebSocketUrl(webSocketUrl)
    }

    private fun saveDelayContentCms(delay: String) = viewModelScope.launch {
        dataStore.saveDelayContentCms(delay)
    }

    private fun saveRtmpUrl(url: String) = viewModelScope.launch {
        dataStore.saveRtmpUrl(url)
    }

    private fun saveUrlUpdateApk(url: String) = viewModelScope.launch {
        dataStore.saveUrlUpdateApk(url)
    }

    private fun saveDeviceName(deviceName: String) = viewModelScope.launch {
        dataStore.saveDeviceName(deviceName)
    }


    private suspend fun insertVideoFiles(files: List<File>) = senpressRepository.insertVideoFiles(files)

    private fun getTotalInternalStorageSize(): Long {
        val internalStorageDir = Environment.getDataDirectory() // Mendapatkan direktori data internal
        val statFs = StatFs(internalStorageDir.path)

        val totalBytes: Long = statFs.totalBytes

        return totalBytes
    }

    private fun getFreeInternalStorageSize(): Long {
        val internalStorageDir = Environment.getDataDirectory() // Mendapatkan direktori data internal
        val statFs = StatFs(internalStorageDir.path)

        val freeBytes: Long = statFs.availableBytes

        return freeBytes
    }

    private fun formatSize(size: Long): String {
        val kiloByte = 1024
        val megaByte = kiloByte * 1024
        val gigaByte = megaByte * 1024

        return when {
//            size >= gigaByte -> "${(size.toDouble() / gigaByte).roundToLong()} GB"
            size >= megaByte -> "${(size.toDouble() / megaByte).roundToLong()}"
            size >= kiloByte -> "${(size.toDouble() / kiloByte).roundToLong()}"
            else -> "$size"
        }
    }

    private fun getDeviceUptime(): String {
        val uptimeMillis = SystemClock.elapsedRealtime() // Mendapatkan uptime dalam milidetik

        val seconds = (uptimeMillis / 1000) % 60
//        val minutes = (uptimeMillis / (1000 * 60)) % 60
        val hours = (uptimeMillis / (1000 * 60 * 60)) % 24
        val days = (uptimeMillis / (1000 * 60 * 60 * 24))

//        return when {
//            days > 0 -> "$days hari $hours jam $minutes menit $seconds detik"
//            hours > 0 -> "$hours jam $minutes menit $seconds detik"
//            minutes > 0 -> "$minutes menit $seconds detik"
//            else -> "$seconds detik"
//        }

        val minutes = (uptimeMillis / (1000 * 60))


        return minutes.toString()
    }

    init {
//        getContentMediaCms()


        Log.i(TAG, "Device Uptime: ${getDeviceUptime()}")
    }

    init {
        viewModelScope.launch {
            FileUtils.initInternalStorageSentuhFolder()
        }
    }

    init {
        viewModelScope.launch {
            dataStore.initialize()
            dataStore.updateLastRecordedTime()

            launch {
                val totalMillis = dataStore.getTotalDeviceUptimeMillis()
                val formatMinutes = TimeUnit.MILLISECONDS.toMinutes(totalMillis)
                val formatHour = TimeUnit.MILLISECONDS.toHours(totalMillis)
                val formatDay = TimeUnit.MILLISECONDS.toDays(totalMillis)

                Log.i(TAG, "Uptime minutes: $formatMinutes")
                Log.i(TAG, "Uptime hour: $formatHour hours")
                Log.i(TAG, "Uptime day: $formatDay days")
            }
        }
    }

    companion object {
        private const val TAG = "MainViewModel"
        private const val MESSAGE_SUCCESS_SUBSCRIBE = "pusher_internal:subscription_succeeded"
        private const val MESSAGE_CONNECTION_SUCCESS = "pusher:connection_established"
    }
}