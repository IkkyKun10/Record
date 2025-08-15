package org.riezki.record.core.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import org.riezki.record.core.data.local.entity.ContentCmsEntity
import org.riezki.record.core.data.local.entity.RegisterCmsEntity
import org.riezki.record.core.data.local.entity.WebSocketEntity
import kotlinx.coroutines.flow.Flow

/**
 * @author riezky maisyar
 */

@Dao
interface SenpressCmsDao {
    @Query("SELECT * FROM register_data_cms WHERE deviceCode = :deviceCode LIMIT 1")
    fun getDeviceRegister(deviceCode: String): Flow<RegisterCmsEntity?>

    @Upsert
    suspend fun upsertRegisterEntity(registerCmsEntity: RegisterCmsEntity)

    @Upsert
    suspend fun upsertWebSocketEntity(entity: WebSocketEntity)

    @Query("SELECT * FROM data_websocket WHERE idDevice = :idDevice LIMIT 1")
    fun getWebSocketEntity(idDevice: Int): Flow<WebSocketEntity?>

    @Upsert
    suspend fun upsertDownloadContentCms(entity: ContentCmsEntity)

    @Query("SELECT * FROM content_cms_entity WHERE idDevice = :idDevice LIMIT 1")
    fun getContentCmsEntity(idDevice: String): Flow<ContentCmsEntity?>

}