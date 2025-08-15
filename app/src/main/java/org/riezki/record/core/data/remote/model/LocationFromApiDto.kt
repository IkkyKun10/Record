package org.riezki.record.core.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LocationFromApiDto(

	@SerialName("zip")
	val zip: String? = null,

	@SerialName("country")
	val country: String? = null,

	@SerialName("city")
	val city: String? = null,

	@SerialName("org")
	val org: String? = null,

	@SerialName("timezone")
	val timezone: String? = null,

	@SerialName("regionName")
	val regionName: String? = null,

	@SerialName("isp")
	val isp: String? = null,

	@SerialName("query")
	val query: String? = null,

	@SerialName("lon")
	val longitude: Double? = null,

	@SerialName("countryCode")
	val countryCode: String? = null,

	@SerialName("region")
	val region: String? = null,

	@SerialName("lat")
	val latitude: Double? = null,

	@SerialName("status")
	val status: String? = null
)
