package org.riezki.record.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.riezki.record.core.data.remote.model.LayoutsItem
import org.riezki.record.core.domain.model.DownloadContentCmsDomain

/**
 * @author riezky maisyar
 */

@Entity(tableName = "content_cms_entity")
data class ContentCmsEntity(
    @PrimaryKey val idDevice: String = "",
    val contentTemplateId: Int? = null,
    val message: String? = null,
    val isCampaign: Boolean? = null,
    val layouts: ListLayoutEntity? = null,
    val status: Boolean? = null
) {
    fun toDomain() = DownloadContentCmsDomain(
        contentTemplateId = contentTemplateId,
        message = message,
        isCampaign = isCampaign,
        layouts = layouts?.toDomain(),
        status = status
    )
}

data class ListLayoutEntity(
    val listLayoutItem: List<LayoutsItem>? = null
) {
    fun toDomain() = listLayoutItem?.map { it.toDomain() }
}