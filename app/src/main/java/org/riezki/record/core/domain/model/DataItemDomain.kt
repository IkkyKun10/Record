package org.riezki.record.core.domain.model

import org.riezki.record.core.data.remote.model.DataItem

data class DataItemDomain(
    val zIndex: Int? = null,
    val description: String? = null,
    val resources: List<ResourceItemDomain>? = null,
    val straight: Boolean? = null,
    val ftype: String? = null,
    val rot: Int? = null,
    val name: String? = null,
    val x: String? = null,
    val width: String? = null,
    val y: String? = null,
    val height: String? = null
) {
    fun toDto() = DataItem(
        zIndex = zIndex,
        description = description,
        resources = resources?.map { it.toDto() },
        straight = straight,
        ftype = ftype,
        rot = rot,
        name = name,
        x = x,
        width = width,
        y = y,
        height = height
    )
}
