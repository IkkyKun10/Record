package org.riezki.record.core.domain.model

import org.riezki.record.core.data.local.entity.ContentCmsEntity
import org.riezki.record.core.data.local.entity.ListLayoutEntity

data class DownloadContentCmsDomain(
    val contentTemplateId: Int? = null,
    val message: String? = null,
    val isCampaign: Boolean? = null,
    val layouts: List<LayoutItemDomain>? = null,
    val status: Boolean? = null
) {
    fun toEntity(idDevice: String) = ContentCmsEntity(
        idDevice = idDevice,
        contentTemplateId = contentTemplateId,
        message = message,
        isCampaign = isCampaign,
        layouts = ListLayoutEntity(listLayoutItem = layouts?.map { it.toDto() }),
        status = status
    )
}
