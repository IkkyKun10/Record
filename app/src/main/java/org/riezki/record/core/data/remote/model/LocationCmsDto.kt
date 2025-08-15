package org.riezki.record.core.data.remote.model

import kotlinx.serialization.Serializable

@Serializable
data class LocationCmsDto(
    val status: Boolean? = null,
    val message: String? = null,
)
