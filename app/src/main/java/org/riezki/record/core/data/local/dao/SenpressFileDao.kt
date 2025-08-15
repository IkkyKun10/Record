package org.riezki.record.core.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import org.riezki.record.core.data.local.entity.VideoFileEntity
import kotlinx.coroutines.flow.Flow

/**
 * @author riezky maisyar
 */

@Dao
interface SenpressFileDao {
    @Query("SELECT * FROM video_files")
    fun getAllVideoFiles(): Flow<List<VideoFileEntity>>

    @Query("DELETE FROM video_files")
    suspend fun deleteAll()

    @Upsert
    suspend fun insertAllVideoFiles(videoFiles: List<VideoFileEntity>)
}