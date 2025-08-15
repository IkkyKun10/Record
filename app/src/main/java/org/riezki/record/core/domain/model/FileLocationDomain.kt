package org.riezki.record.core.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FileLocationDomain(
    @SerialName("Date")
    val date: String? = null,

    @SerialName("Latitude")
    val latitude: String? = null,

    @SerialName("Time")
    val time: String? = null,

    @SerialName("Longitude")
    val longitude: String? = null
)
