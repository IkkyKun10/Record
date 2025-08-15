package org.riezki.record.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * @author riezky maisyar
 */

@Entity(tableName = "log_activities")
data class LogActivityEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val activity: String? = null,
    val action: String? = null,
    val timestamp: String? = null,
)