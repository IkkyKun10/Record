package org.riezki.record.core.domain.model

import org.riezki.record.core.data.remote.model.Role

data class LoginDomain(
    val statusResponse: Boolean? = null,
    val message: String? = null,
    val token: String? = null,
    val role: Role? = null,
    val companyId: String? = null,
    val divisiId: String? = null,
    val groupName: String? = null,
    val createdAt: String? = null,
    val avatar: String? = null,
    val updatedAt: String? = null,
    val roleAkses: String? = null,
    val roleId: Int? = null,
    val groupId: String? = null,
    val companyName: String? = null,
    val name: String? = null,
    val statusUser: String? = null,
    val id: Int? = null,
    val email: String? = null,
    val username: String? = null,
    val cityId: String? = null,
    val status: String? = null
)
