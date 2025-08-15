package org.riezki.record.core.domain.model

import org.riezki.record.core.data.remote.model.ResourcesItem

/**
 * @author riezky maisyar
 */

data class ResourceItemDomain(
    val button: String? = null,
    val highlight: String? = null,
    val resource: String? = null,
    val waktu: Int? = null,
    val description: String? = null,
    val urlResource: String? = null,
    val id: Int? = null,
) {
    fun toDto() = ResourcesItem(
        button = button,
        highlight = highlight,
        resource = resource,
        waktu = waktu,
        description = description,
        urlResource = urlResource,
        id = id,
    )
}