package org.riezki.record.core.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class SubscribeMessage(
    @SerialName("event")
    val event: String = "pusher:subscribe",
    @SerialName("data")
    val data: DataItemSubscribe
)

@Serializable
data class DataItemSubscribe(
    val auth: String = "", // ajnsQFyrsYIHIkzDivchuKpbqStfDBDx
    val channel: String, // "device-channel." + deviceInfo.getId())
)