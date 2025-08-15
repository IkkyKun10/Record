package org.riezki.record.core.data.local.data_store

import android.content.Context
import android.os.SystemClock
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import org.riezki.record.core.domain.local_persistent.SenpressDataStore
import org.riezki.record.main.utils.SenpressUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

/**
 * @author riezky maisyar
 */

private const val PREF_NAME = "preferensi_data_store"

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = PREF_NAME)

class SenpressDataStoreImpl(private val context: Context) : SenpressDataStore {

    private val videoQualityKey = booleanPreferencesKey(VIDEO_QUALITY_KEY)
    private val audioSourceKey = stringPreferencesKey(AUDIO_SOURCE_KEY)
    private val urlDashboardKey = stringPreferencesKey(URL_DASHBOARD_KEY)
    private val screenSaverKey = booleanPreferencesKey(SCREEN_SAVER_KEY)
    private val urlMediaContentScreenSaverKey = stringPreferencesKey(URL_MEDIA_CONTENT_SCREEN_SAVER)
    private val runningTextKey = stringPreferencesKey(RUNNING_TEXT_KEY)
    private val hostUrlKey = stringPreferencesKey(HOST_URL)
    private val templateIdKey = stringPreferencesKey(TEMPLATE_ID)
    private val idDeviceInUrlKey = stringPreferencesKey(ID_DEVICE_IN_URL)
    private val delayContentCmsKey = stringPreferencesKey(DELAY_CONTENT_CMS)
    private val deviceCodeKey = stringPreferencesKey(DEVICE_CODE)
    private val usernameCmsKey = stringPreferencesKey(USERNAME_CMS)
    private val tokenCms = stringPreferencesKey(TOKEN_CMS)
    private val deviceId = stringPreferencesKey(DEVICE_ID)
    private val rtmpUrl = stringPreferencesKey(RTMP_URL)
    private val urlUpdateApk = stringPreferencesKey(URL_UPDATE_APK)
    private val deviceName = stringPreferencesKey(DEVICE_NAME)
    private val webSocketUrl = stringPreferencesKey(WEBSOCKET_URL)
    private val screenStateKey = booleanPreferencesKey(SCREEN_STATE)
    private val totalUptimeKey = longPreferencesKey(UPTIME_KEY)
    private val lastBootTimeKey = longPreferencesKey(LAST_BOOT_TIME_KEY)
    private val lastRecordedTimeKey = longPreferencesKey(LAST_RECORDED_TIME_KEY)

    override suspend fun saveVideoQualityToDataStore(highQuality: Boolean) {
        context.dataStore.edit { pref ->
            pref[videoQualityKey] = highQuality
        }
    }

    override suspend fun saveAudioQualityToDataStore(source: String) {
        context.dataStore.edit { pref ->
            pref[audioSourceKey] = source
        }
    }

    override suspend fun saveUrlDashboard(url: String) {
        context.dataStore.edit { pref ->
            pref[urlDashboardKey] = url
        }
    }

    override suspend fun saveScreenSaverIsActiveOrNot(enable: Boolean) {
        context.dataStore.edit { pref ->
            pref[screenSaverKey] = enable
        }
    }

    override suspend fun saveUrlMediaContentScreenSaver(url: String) {
        context.dataStore.edit { pref ->
            pref[urlMediaContentScreenSaverKey] = url
        }
    }

    override suspend fun saveDescriptionRunningText(description: String) {
        context.dataStore.edit { pref ->
            pref[runningTextKey] = description
        }
    }

    override suspend fun saveHostUrl(url: String) {
        context.dataStore.edit { pref ->
            pref[hostUrlKey] = url
        }
    }

    override suspend fun saveTemplateId(id: String) {
        context.dataStore.edit { pref ->
            pref[templateIdKey] = id
        }
    }

    override suspend fun saveIdDeviceInUrl(id: String) {
        context.dataStore.edit { pref ->
            pref[idDeviceInUrlKey] = id
        }
    }

    override suspend fun saveDelayContentCms(delay: String) {
        context.dataStore.edit { pref ->
            pref[delayContentCmsKey] = delay
        }
    }

    override suspend fun saveDeviceCode(deviceCode: String) {
        context.dataStore.edit { pref ->
            pref[deviceCodeKey] = deviceCode
        }
    }

    override suspend fun saveUsernameCms(username: String) {
        context.dataStore.edit { pref ->
            pref[usernameCmsKey] = username
        }
    }

    override suspend fun saveTokenFromLoginCms(token: String) {
        context.dataStore.edit { pref ->
            pref[tokenCms] = token
        }
    }

    override suspend fun saveDeviceId(deviceId: String) {
        context.dataStore.edit { pref ->
            pref[this.deviceId] = deviceId
        }
    }

    override suspend fun saveRtmpUrl(rtmpUrl: String) {
        context.dataStore.edit { pref ->
            pref[this.rtmpUrl] = rtmpUrl
        }
    }

    override suspend fun saveUrlUpdateApk(urlApk: String) {
        context.dataStore.edit { pref ->
            pref[urlUpdateApk] = urlApk
        }
    }

    override suspend fun saveDeviceName(deviceName: String) {
        context.dataStore.edit { pref ->
            pref[this.deviceName] = deviceName
        }
    }

    override suspend fun saveWebSocketUrl(url: String) {
        context.dataStore.edit { pref ->
            pref[webSocketUrl] = url
        }
    }

    override suspend fun saveScreenState(isScreenOn: Boolean) {
        context.dataStore.edit { pref ->
            pref[screenStateKey] = isScreenOn
        }
    }

    override suspend fun initialize() {
        val preferences = context.dataStore.data.first()
        val lastBootTime = preferences[lastBootTimeKey] ?: 0L
        val currentBootTime = SystemClock.elapsedRealtime()

        // Jika nilai boot time berbeda, berarti device telah direstart
        if (lastBootTime > currentBootTime) {
            // Device telah direstart, simpan uptime sebelumnya
            val lastRecordedUptime = preferences[lastRecordedTimeKey] ?: 0L
            val accumulatedUptime = preferences[totalUptimeKey] ?: 0L

            // Tambahkan uptime terakhir ke accumulated uptime
            val newAccumulatedUptime = accumulatedUptime + lastRecordedUptime

            context.dataStore.edit { mutablePreferences ->
                mutablePreferences[totalUptimeKey] = newAccumulatedUptime
                mutablePreferences[lastBootTimeKey] = currentBootTime
                mutablePreferences[lastRecordedTimeKey] = 0L
            }
        } else if (lastBootTime == 0L) {
            // Pertama kali aplikasi dijalankan
            context.dataStore.edit { mutablePreferences ->
                mutablePreferences[lastBootTimeKey] = currentBootTime
            }
        }
    }

    override suspend fun updateLastRecordedTime() {
        val currentTime = SystemClock.elapsedRealtime()
        context.dataStore.edit { pref ->
            pref[lastRecordedTimeKey] = currentTime
        }
    }

    override suspend fun getTotalDeviceUptimeMillis() : Long {
        val preferences = context.dataStore.data.first()
        val accumulatedUptime = preferences[totalUptimeKey] ?: 0L
        val currentUptime = SystemClock.elapsedRealtime()

        return accumulatedUptime + currentUptime
    }

    override val readWithVideoHighQuality: Flow<Boolean> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                Log.e("DataStore Video Quality", exception.message.toString())
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { value ->
            value[videoQualityKey] ?: false
        }

    override val readAudioSource: Flow<String> = context.dataStore.data
        .catch { e ->
            if (e is IOException) {
                Log.e("DataStore Audio", e.message.toString())
                emit(emptyPreferences())
            } else {
                throw e
            }
        }
        .map { value ->
            value[audioSourceKey] ?: "DEFAULT"
        }

    override val readUrlDashboard: Flow<String> = context.dataStore.data
        .catch { e ->
            if (e is IOException) {
                Log.e("DataStore URL Dashboard", e.message.toString())
                emit(emptyPreferences())
            } else {
                throw e
            }
        }
        .map { value ->
            value[urlDashboardKey] ?: "https://sentuh.id"
        }

    override val readIsScreenSaverActiveOrNot: Flow<Boolean> = context.dataStore.data
        .catch { e ->
            if (e is IOException) {
                Log.e("DataStore Screen Saver", e.message.toString())
                emit(emptyPreferences())
            } else {
                throw e
            }
        }
        .map { value ->
            value[screenSaverKey] ?: false
        }

    override val readUrlMediaContentScreenSaver: Flow<String> = context.dataStore.data
        .catch { e ->
            if (e is IOException) {
                Log.e("DataStore URL Media Content Screen Saver", e.message.toString())
                emit(emptyPreferences())
            } else {
                throw e
            }
        }
        .map { value ->
            value[urlMediaContentScreenSaverKey] ?: ""
        }

    override val readDescriptionRunningText: Flow<String> = context.dataStore.data
        .catch { e ->
            if (e is IOException) {
                Log.e("DataStore Running Text", e.message.toString())
                emit(emptyPreferences())
            } else {
                throw e
            }
        }
        .map { value ->
            value[runningTextKey] ?: ""
        }

    override val readHostUrl: Flow<String> = context.dataStore.data
        .catch { e ->
            if (e is IOException) {
                Log.e("DataStore Host Url", e.message.toString())
                emit(emptyPreferences())
            } else {
                throw e
            }
        }
        .map { value ->
            value[hostUrlKey] ?: ""
        }

    override val readTemplateId: Flow<String> = context.dataStore.data
        .catch { e ->
            if (e is IOException) {
                Log.e("DataStore Id Content In Url", e.message.toString())
                emit(emptyPreferences())
            } else {
                throw e
            }
        }
        .map { value ->
            value[templateIdKey] ?: ""
        }

    override val readIdDeviceInUrl: Flow<String> = context.dataStore.data
        .catch { e ->
            if (e is IOException) {
                Log.e("DataStore Id Device In Url", e.message.toString())
                emit(emptyPreferences())
            } else {
                throw e
            }
        }
        .map { value ->
            value[idDeviceInUrlKey] ?: ""
        }

    override val readDelayContentCms: Flow<String> = context.dataStore.data
        .catch {
            if (it is IOException) {
                Log.e("DataStore Delay Content Cms", it.message.toString())
                emit(emptyPreferences())
            } else {
                throw it
            }
        }
        .map { value ->
            value[delayContentCmsKey] ?: "10"
        }

    override val readDeviceCode: Flow<String> = context.dataStore.data
        .catch { e ->
            if (e is IOException) {
                Log.e("DataStore Device Code", e.message.toString())
                emit(emptyPreferences())
            } else {
                throw e
            }
        }
        .map { value ->
            value[deviceCodeKey] ?: ""
        }

    override val readUsernameCms: Flow<String> = context.dataStore.data
        .catch { e ->
            if (e is IOException) {
                Log.e("DataStore Username Cms", e.message.toString())
                emit(emptyPreferences())
            } else {
                throw e
            }
        }
        .map { value ->
            value[usernameCmsKey] ?: ""
        }

    override val readTokenFromLoginCms: Flow<String> = context.dataStore.data
        .catch { e ->
            if (e is IOException) {
                Log.e("DataStore Token From Login Cms", e.message.toString())
                emit(emptyPreferences())
            } else {
                throw e
            }
        }
        .map { value ->
            value[tokenCms] ?: ""
        }

    override val readDeviceId: Flow<String> = context.dataStore.data
        .catch { e ->
            if (e is IOException) {
                Log.e("DataStore Device Id", e.message.toString())
                emit(emptyPreferences())
            } else {
                throw e
            }
        }
        .map { value ->
            value[deviceId] ?: ""
        }

    override val readRtmpUrl: Flow<String> = context.dataStore.data
        .catch { e ->
            if (e is IOException) {
                Log.e("DataStore Rtmp Url", e.message.toString())
                emit(emptyPreferences())
            } else {
                throw e
            }
        }
        .map { value ->
            value[rtmpUrl] ?: "rtmp://streaming.sentuhdigital.id/live"
        }

    override val readUrlUpdateApk: Flow<String> = context.dataStore.data
        .catch { e ->
            if (e is IOException) {
                Log.e("DataStore Url Update Apk", e.message.toString())
                emit(emptyPreferences())
            } else {
                throw e
            }
        }
        .map { value ->
            value[urlUpdateApk] ?: SenpressUtils.LINK_UPDATE_APK
        }

    override val readDeviceName: Flow<String> = context.dataStore.data
        .catch { e ->
            if (e is IOException) {
                Log.e("DataStore Device Name", e.message.toString())
                emit(emptyPreferences())
            } else {
                throw e
            }
        }
        .map { value ->
            value[deviceName] ?: ""
        }

    override val readWebSocketUrl: Flow<String>
        get() = context.dataStore.data
            .catch { e ->
                if (e is IOException) {
                    Log.e("DataStore Web Socket Url", e.message.toString())
                    emit(emptyPreferences())
                } else {
                    throw e
                }
            }
            .map { value ->
                value[webSocketUrl] ?: ""
            }

    override val readScreenState: Flow<Boolean>
        get() = context.dataStore.data
            .catch { e ->
                if (e is IOException) {
                    Log.e("DataStore Screen State", e.message.toString())
                    emit(emptyPreferences())
                } else {
                    throw e
                }
            }
            .map { value ->
                value[screenStateKey] ?: false
            }

    companion object {
        const val VIDEO_QUALITY_KEY = "video_quality_key"
        const val AUDIO_SOURCE_KEY = "audio_quality_key"
        const val URL_DASHBOARD_KEY = "url_dashboard_key"
        const val SCREEN_SAVER_KEY = "screen_saver_key"
        const val URL_MEDIA_CONTENT_SCREEN_SAVER = "url_media_content_screen_saver"
        const val RUNNING_TEXT_KEY = "running_text_key"
        const val HOST_URL = "host_url"
        const val TEMPLATE_ID = "id_content_in_url"
        const val ID_DEVICE_IN_URL = "id_device_in_url"
        const val DELAY_CONTENT_CMS = "delay_content_cms"
        const val DEVICE_CODE = "device_code"
        const val USERNAME_CMS = "username_cms"
        const val TOKEN_CMS = "token_from_login_cms"
        const val DEVICE_ID = "device_id"
        const val RTMP_URL = "rtmp_url"
        const val URL_UPDATE_APK = "url_update_apk"
        const val DEVICE_NAME = "device_name"
        const val WEBSOCKET_URL = "websocket_url"
        const val SCREEN_STATE = "SCREEN_STATE"
        const val UPTIME_KEY = "total_uptime"
        const val LAST_BOOT_TIME_KEY = "last_boot_time"
        const val LAST_RECORDED_TIME_KEY = "last_recorded_time"
    }
}