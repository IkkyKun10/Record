package org.riezki.record.core.domain.listener

import org.riezki.record.core.data.remote.model.WebSocketDto
import org.riezki.record.core.domain.model.SubscribeMessage
import kotlinx.coroutines.flow.Flow

/**
 * @author riezky maisyar
 */

interface RemoteDataSource {
    fun connectForGetBackgroundWebSockets(
        wsUrl: String,
        subscribeMessage: SubscribeMessage
    ) : Flow<WebSocketDto>
    suspend fun close()
    suspend fun subscribeMessage(message: SubscribeMessage)
    suspend fun initWebsocketSession(wsUrl: String)
}