package org.jona.com.domain

import kotlinx.serialization.Serializable

@Serializable
data class FileInfo(
    val id: String,
    val name: String,
    val mimeType: String? = null,
    val size: String? = null,
    val modifiedTime: String? = null
)
