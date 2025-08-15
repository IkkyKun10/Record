package org.riezki.record.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.riezki.record.core.domain.model.FileInfoDomain

/**
 * @author riezky maisyar
 */

@Entity(tableName = "video_files")
data class VideoFileEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String? = null,
    val type: String? = null,
    val size: String? = null,
    val path: String? = null,
    val lastModified: Long? = null,
) {
    fun toDomain() : FileInfoDomain {
        return FileInfoDomain(
            name = name,
            type = type,
            size = size,
            path = path,
            lastModified = lastModified,
        )
    }
}