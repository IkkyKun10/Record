package org.riezki.record.core.domain.local_persistent

import kotlinx.coroutines.flow.Flow

/**
 * @author riezky maisyar
 */

interface SenpressDataStore {
    suspend fun saveVideoQualityToDataStore(highQuality: Boolean)

    suspend fun saveAudioQualityToDataStore(source: String)

    suspend fun saveUrlDashboard(url: String)

    suspend fun saveScreenSaverIsActiveOrNot(enable: Boolean)

    suspend fun saveUrlMediaContentScreenSaver(url: String)

    suspend fun saveDescriptionRunningText(description: String)

    suspend fun saveHostUrl(url: String)

    suspend fun saveTemplateId(id: String)

    suspend fun saveIdDeviceInUrl(id: String)

    suspend fun saveDelayContentCms(delay: String)

    suspend fun saveDeviceCode(deviceCode: String)

    suspend fun saveUsernameCms(username: String)

    suspend fun saveTokenFromLoginCms(token: String)

    suspend fun saveDeviceId(deviceId: String)

    suspend fun saveRtmpUrl(rtmpUrl: String)

    suspend fun saveUrlUpdateApk(urlApk: String)

    suspend fun saveDeviceName(deviceName: String)

    suspend fun saveWebSocketUrl(url: String)

    suspend fun saveScreenState(isScreenOn: Boolean)

    suspend fun initialize()

    suspend fun updateLastRecordedTime()

    suspend fun getTotalDeviceUptimeMillis() : Long

    val readWithVideoHighQuality: Flow<Boolean>

    val readAudioSource: Flow<String>

    val readUrlDashboard: Flow<String>

    val readIsScreenSaverActiveOrNot: Flow<Boolean>

    val readUrlMediaContentScreenSaver: Flow<String>

    val readDescriptionRunningText: Flow<String>

    val readHostUrl: Flow<String>

    val readTemplateId: Flow<String>

    val readIdDeviceInUrl: Flow<String>

    val readDelayContentCms: Flow<String>

    val readDeviceCode: Flow<String>

    val readUsernameCms: Flow<String>

    val readTokenFromLoginCms: Flow<String>

    val readDeviceId: Flow<String>

    val readRtmpUrl: Flow<String>

    val readUrlUpdateApk: Flow<String>

    val readDeviceName: Flow<String>

    val readWebSocketUrl: Flow<String>

    val readScreenState: Flow<Boolean>

}