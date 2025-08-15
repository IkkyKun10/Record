package org.riezki.record.core.domain.model

data class ContentCmsDomain(
    val message: String? = "",
    val status: Boolean? = false,
    val contentTemplateId: Int? = 0,
    val urlResource: String? = "",
    val idResource: Int? = 0,
    val ftype: String? = "",
    val nameResource: String? = "",
    val descriptionRunningText: String? = ""
)
