package org.riezki.record.core.data.remote.model

import org.riezki.record.core.data.local.entity.ContentCmsEntity
import org.riezki.record.core.data.local.entity.ListLayoutEntity
import org.riezki.record.core.domain.model.ContentCmsDomain
import org.riezki.record.core.domain.model.DataItemDomain
import org.riezki.record.core.domain.model.DownloadContentCmsDomain
import org.riezki.record.core.domain.model.LayoutItemDomain
import org.riezki.record.core.domain.model.ResourceItemDomain
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ContentCmsDto(

	@SerialName("content_template_id")
	val contentTemplateId: Int? = null,

	@SerialName("message")
	val message: String? = null,

	@SerialName("is_campaign")
	val isCampaign: Boolean? = null,

	@SerialName("layouts")
	val layouts: List<LayoutsItem>? = null,

	@SerialName("status")
	val status: Boolean? = null
) {
	fun toDomain() = DownloadContentCmsDomain(
		contentTemplateId = contentTemplateId,
		message = message,
		isCampaign = isCampaign,
		layouts = layouts?.map { it.toDomain() },
		status = status
	)

	fun toEntity(idDevice: String) = ContentCmsEntity(
		contentTemplateId = contentTemplateId,
		message = message,
		isCampaign = isCampaign,
		layouts = layouts?.let { ListLayoutEntity(listLayoutItem = it) },
		status = status,
		idDevice = idDevice
	)
}

@Serializable
data class ResourcesItem(

	@SerialName("button")
	val button: String? = null,

	@SerialName("highlight")
	val highlight: String? = null,

	@SerialName("resource")
	val resource: String? = null,

	@SerialName("waktu")
	val waktu: Int? = null,

	@SerialName("description")
	val description: String? = null,

	@SerialName("url_resource")
	val urlResource: String? = null,

	@SerialName("id")
	val id: Int? = null,
) {
	fun toContentCmsDomain(
		message: String?,
		status: Boolean?,
		contentTemplateId: Int?,
		ftype: String?,
	) : ContentCmsDomain {
		return ContentCmsDomain(
			message = message,
			status = status,
			contentTemplateId = contentTemplateId,
			urlResource = urlResource,
			idResource = id,
			ftype = ftype,
			nameResource = resource,
			descriptionRunningText = description
		)
	}

	fun toDomain() = ResourceItemDomain(
		button = button,
		highlight = highlight,
		resource = resource,
		waktu = waktu,
		description = description,
		urlResource = urlResource,
		id = id
	)
}

@Serializable
data class LayoutsItem(

	@SerialName("background-color")
	val backgroundColor: String? = null,

	@SerialName("data")
	val data: List<DataItem>? = null,

	@SerialName("background-image-url")
	val backgroundImageUrl: String? = null,

	@SerialName("name")
	val name: String? = null,

	@SerialName("description")
	val description: String? = null,

	@SerialName("id")
	val id: Int? = null,

	@SerialName("background-image")
	val backgroundImage: String? = null,

	@SerialName("time")
	val time: String? = null
) {
	fun toDomain() = LayoutItemDomain(
		backgroundColor = backgroundColor,
		data = data?.map { it.toDomain() },
		backgroundImageUrl = backgroundImageUrl,
		name = name,
		description = description,
		id = id,
		backgroundImage = backgroundImage,
		time = time
	)
}

@Serializable
data class DataItem(

	@SerialName("z-index")
	val zIndex: Int? = null,

	@SerialName("description")
	val description: String? = null,

	@SerialName("resources")
	val resources: List<ResourcesItem>? = null,

	@SerialName("straight")
	val straight: Boolean? = null,

	@SerialName("ftype")
	val ftype: String? = null,

	@SerialName("rot")
	val rot: Int? = null,

	@SerialName("name")
	val name: String? = null,

	@SerialName("x")
	val x: String? = null,

	@SerialName("width")
	val width: String? = null,

	@SerialName("y")
	val y: String? = null,

	@SerialName("height")
	val height: String? = null
) {
	fun toDomain() = DataItemDomain(
		zIndex = zIndex,
		description = description,
		resources = resources?.map { it.toDomain() },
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
