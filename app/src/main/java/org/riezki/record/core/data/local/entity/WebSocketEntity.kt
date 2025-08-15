package org.riezki.record.core.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import org.riezki.record.core.domain.model.DataWebSocket
import org.riezki.record.core.domain.model.WebSocketDomain

/**
 * @author riezky maisyar
 */

@Entity(tableName = "data_websocket")
data class WebSocketEntity(
    @Embedded
    val data: DataWebSocket? = null,
    val channel: String? = null,
    val event: String? = null,
    @PrimaryKey val idDevice: Int = 0
) {
    fun toDomain() = WebSocketDomain(
        data = data,
        channel = channel,
        event = event
    )
}