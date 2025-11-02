package org.jona.com.domain

import kotlinx.serialization.Serializable

@Serializable
data class FileContent(
    val id: String,
    val name: String,
    val mimeType: String,
    val size: Long?,
    val content: String,
    val contentType: String, // "text", "image_description", "video_description", "document", "binary"
    val metadata: Map<String, String> = emptyMap()
)
