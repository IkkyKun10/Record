package org.riezki.record.core.domain.model

import androidx.annotation.Keep
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Keep
@Serializable
data class RunningTextDomain(
    @SerialName("background-color")
    val backgroundColor: String? = null,
    @SerialName("font-size")
    val fontSize: String? = null,
    @SerialName("text")
    val text: String? = null,
    @SerialName("text-color")
    val textColor: String? = null
)