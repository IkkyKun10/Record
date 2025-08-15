package org.riezki.record.core.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import org.riezki.record.core.data.local.entity.LogActivityEntity
import kotlinx.coroutines.flow.Flow

/**
 * @author riezky maisyar
 */

@Dao
interface LogActivityDao {
    @Query("SELECT * FROM log_activities")
    fun getAll(): Flow<List<LogActivityEntity>>

    @Upsert
    suspend fun upsert(logActivityEntity: LogActivityEntity)

    @Query("DELETE FROM log_activities WHERE id = :id")
    suspend fun delete(id: Int)

}