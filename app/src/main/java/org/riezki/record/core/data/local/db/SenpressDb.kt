package org.riezki.record.core.data.local.db

import androidx.annotation.Keep
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import org.riezki.record.core.data.local.dao.LogActivityDao
import org.riezki.record.core.data.local.dao.SenpressCmsDao
import org.riezki.record.core.data.local.dao.SenpressFileDao
import org.riezki.record.core.data.local.entity.ContentCmsEntity
import org.riezki.record.core.data.local.entity.LogActivityEntity
import org.riezki.record.core.data.local.entity.RegisterCmsEntity
import org.riezki.record.core.data.local.entity.VideoFileEntity
import org.riezki.record.core.data.local.entity.WebSocketEntity
import org.riezki.record.core.data.local.mapping.ContentCmsTypeConverter

/**
 * @author riezky maisyar
 */

@Database(
    entities = [
        LogActivityEntity::class,
        RegisterCmsEntity::class,
        VideoFileEntity::class,
        WebSocketEntity::class,
        ContentCmsEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(value = [ContentCmsTypeConverter::class])
@Keep
abstract class SenpressDb : RoomDatabase() {
    abstract fun logActivityDao(): LogActivityDao
    abstract fun senpressCmsDao(): SenpressCmsDao
    abstract fun senpressFileDao(): SenpressFileDao
}