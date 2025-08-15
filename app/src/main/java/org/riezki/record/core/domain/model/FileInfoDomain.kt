package org.riezki.record.core.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class FileInfoDomain(
    val name: String? = null,
    val type: String? = null,
    val size: String? = null,
    val path: String? = null,
    val lastModified: Long? = null,
)
