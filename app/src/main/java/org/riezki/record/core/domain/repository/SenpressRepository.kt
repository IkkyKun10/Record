package org.riezki.record.core.domain.repository

import kotlinx.coroutines.flow.Flow
import org.riezki.record.core.data.local.entity.LogActivityEntity
import org.riezki.record.core.domain.model.DownloadContentCmsDomain
import org.riezki.record.core.domain.model.FileInfoDomain
import org.riezki.record.core.domain.model.WebSocketDomain
import java.io.File

/**
 * @author riezky maisyar
 */

interface SenpressRepository {
    fun getLogActivity() : Flow<List<LogActivityEntity>>
    suspend fun insertLogActivity(logActivityEntity: LogActivityEntity)
    suspend fun deleteLogActivity(id: Int)

    suspend fun insertDataSocketToEntity(data: WebSocketDomain, idDevice: String)
    fun getWebSocketEntity(idDevice: String) : Flow<WebSocketDomain?>
    suspend fun checkBandwithDownload() : Double
    suspend fun getPublicIpAddress() : String?
    fun getIpLocalAddress() : String?

    fun downloadAndInstallApk(apkUrl: String, onFinishUpdate: () -> Unit)

    fun getAllVideoFiles() : Flow<List<FileInfoDomain>>
    suspend fun insertVideoFiles(files: List<File>)
    suspend fun deleteAllVideoFiles()

    suspend fun insertContentDownloadCms(content: DownloadContentCmsDomain, idDevice: String)
    fun getDownloadContentFromLocal(idDevice: String) : Flow<DownloadContentCmsDomain?>
}