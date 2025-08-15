package org.riezki.record.core.data.remote.model

import org.riezki.record.core.domain.model.DataWebSocket
import org.riezki.record.core.domain.model.WebSocketDomain
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class WebSocketDto(

    @SerialName("data")
    val data: String? = null,

    @SerialName("channel")
    val channel: String? = null,

    @SerialName("event")
    val event: String? = null
) {
    fun toDomain(data: DataWebSocket?) = WebSocketDomain(
        data = data,
        channel = channel,
        event = event
    )
}