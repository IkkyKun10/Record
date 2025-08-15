package org.riezki.record.core.domain.model

import org.riezki.record.core.data.remote.model.LayoutsItem

/**
 * @author riezky maisyar
 */

data class LayoutItemDomain(
    val backgroundColor: String? = null,
    val data: List<DataItemDomain>? = null,
    val backgroundImageUrl: String? = null,
    val name: String? = null,
    val description: String? = null,
    val id: Int? = null,
    val backgroundImage: String? = null,
    val time: String? = null
) {
    fun toDto() = LayoutsItem(
        backgroundColor = backgroundColor,
        data = data?.map { it.toDto() },
        backgroundImageUrl = backgroundImageUrl,
        name = name,
        description = description,
        id = id,
        backgroundImage = backgroundImage,
        time = time
    )
}