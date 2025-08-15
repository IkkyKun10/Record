package org.riezki.record.core.data.remote.model

import kotlinx.serialization.Serializable

@Serializable
data class BandWidthDto(
    val status: Boolean? = null,
    val message: String? = null
)
