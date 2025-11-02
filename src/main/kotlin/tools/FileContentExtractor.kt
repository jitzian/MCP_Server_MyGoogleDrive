package org.jona.com.tools

import org.jona.com.domain.FileContent
import java.io.ByteArrayInputStream
import java.io.InputStream
import javax.imageio.ImageIO
import java.awt.image.BufferedImage

object FileContentExtractor {

    fun extractContent(
        fileId: String,
        fileName: String,
        mimeType: String,
        inputStream: InputStream,
        fileSize: Long?
    ): FileContent {

        val bytes = inputStream.readBytes()

        return when {
            isTextFile(mimeType) -> extractTextContent(fileId, fileName, mimeType, bytes, fileSize)
            isImageFile(mimeType) -> extractImageContent(fileId, fileName, mimeType, bytes, fileSize)
            isVideoFile(mimeType) -> extractVideoContent(fileId, fileName, mimeType, bytes, fileSize)
            isDocumentFile(mimeType) -> extractDocumentContent(fileId, fileName, mimeType, bytes, fileSize)
            isPdfFile(mimeType) -> extractPdfContent(fileId, fileName, mimeType, bytes, fileSize)
            else -> extractBinaryContent(fileId, fileName, mimeType, bytes, fileSize)
        }
    }

    private fun isTextFile(mimeType: String): Boolean {
        return mimeType.startsWith("text/") ||
               mimeType in listOf(
                   "application/json",
                   "application/xml",
                   "application/javascript"
               )
    }

    private fun isImageFile(mimeType: String): Boolean {
        return mimeType.startsWith("image/")
    }

    private fun isVideoFile(mimeType: String): Boolean {
        return mimeType.startsWith("video/")
    }

    private fun isDocumentFile(mimeType: String): Boolean {
        return mimeType in listOf(
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "application/vnd.ms-powerpoint",
            "application/vnd.openxmlformats-officedocument.presentationml.presentation"
        )
    }

    private fun isPdfFile(mimeType: String): Boolean {
        return mimeType == "application/pdf"
    }

    private fun extractTextContent(
        fileId: String,
        fileName: String,
        mimeType: String,
        bytes: ByteArray,
        fileSize: Long?
    ): FileContent {
        val content = String(bytes, Charsets.UTF_8)
        return FileContent(
            id = fileId,
            name = fileName,
            mimeType = mimeType,
            size = fileSize,
            content = content,
            contentType = "text",
            metadata = mapOf("encoding" to "UTF-8")
        )
    }

    private fun extractImageContent(
        fileId: String,
        fileName: String,
        mimeType: String,
        bytes: ByteArray,
        fileSize: Long?
    ): FileContent {
        return try {
            // Try to get image dimensions
            val image: BufferedImage? = try {
                ImageIO.read(ByteArrayInputStream(bytes))
            } catch (e: Exception) {
                null
            }

            val dimensions = image?.let { "${it.width}x${it.height}" } ?: "unknown"

            val description = buildString {
                appendLine("Image file: $fileName")
                appendLine("Format: $mimeType")
                appendLine("Dimensions: $dimensions")
                appendLine("Size: ${fileSize?.let { "$it bytes" } ?: "unknown"}")
            }

            FileContent(
                id = fileId,
                name = fileName,
                mimeType = mimeType,
                size = fileSize,
                content = description,
                contentType = "image_description",
                metadata = mapOf(
                    "dimensions" to dimensions,
                    "format" to mimeType
                )
            )
        } catch (e: Exception) {
            FileContent(
                id = fileId,
                name = fileName,
                mimeType = mimeType,
                size = fileSize,
                content = "Failed to analyze image: ${e.message}",
                contentType = "image_description"
            )
        }
    }

    private fun extractVideoContent(
        fileId: String,
        fileName: String,
        mimeType: String,
        bytes: ByteArray,
        fileSize: Long?
    ): FileContent {
        return try {
            val description = buildString {
                appendLine("Video file: $fileName")
                appendLine("Format: $mimeType")
                appendLine("Size: ${fileSize?.let { "$it bytes" } ?: "unknown"}")
                appendLine("Note: Video content analysis requires additional processing")
            }

            FileContent(
                id = fileId,
                name = fileName,
                mimeType = mimeType,
                size = fileSize,
                content = description,
                contentType = "video_description",
                metadata = mapOf("format" to mimeType)
            )
        } catch (e: Exception) {
            FileContent(
                id = fileId,
                name = fileName,
                mimeType = mimeType,
                size = fileSize,
                content = "Failed to analyze video: ${e.message}",
                contentType = "video_description"
            )
        }
    }

    private fun extractDocumentContent(
        fileId: String,
        fileName: String,
        mimeType: String,
        bytes: ByteArray,
        fileSize: Long?
    ): FileContent {
        return try {
            val description = buildString {
                appendLine("Document file: $fileName")
                appendLine("Format: $mimeType")
                appendLine("Size: ${fileSize?.let { "$it bytes" } ?: "unknown"}")
                appendLine("Note: Document text extraction requires additional processing libraries")
                appendLine("This is a ${when {
                    mimeType.contains("word") -> "Microsoft Word document"
                    mimeType.contains("excel") -> "Microsoft Excel spreadsheet"
                    mimeType.contains("powerpoint") -> "Microsoft PowerPoint presentation"
                    else -> "document file"
                }}")
            }

            FileContent(
                id = fileId,
                name = fileName,
                mimeType = mimeType,
                size = fileSize,
                content = description,
                contentType = "document",
                metadata = mapOf("format" to mimeType)
            )
        } catch (e: Exception) {
            FileContent(
                id = fileId,
                name = fileName,
                mimeType = mimeType,
                size = fileSize,
                content = "Failed to analyze document: ${e.message}",
                contentType = "document"
            )
        }
    }

    private fun extractPdfContent(
        fileId: String,
        fileName: String,
        mimeType: String,
        bytes: ByteArray,
        fileSize: Long?
    ): FileContent {
        return try {
            val description = buildString {
                appendLine("PDF file: $fileName")
                appendLine("Format: $mimeType")
                appendLine("Size: ${fileSize?.let { "$it bytes" } ?: "unknown"}")
                appendLine("Note: PDF text extraction requires additional processing libraries")
            }

            FileContent(
                id = fileId,
                name = fileName,
                mimeType = mimeType,
                size = fileSize,
                content = description,
                contentType = "document",
                metadata = mapOf("format" to "PDF")
            )
        } catch (e: Exception) {
            FileContent(
                id = fileId,
                name = fileName,
                mimeType = mimeType,
                size = fileSize,
                content = "Failed to analyze PDF: ${e.message}",
                contentType = "document"
            )
        }
    }

    private fun extractBinaryContent(
        fileId: String,
        fileName: String,
        mimeType: String,
        bytes: ByteArray,
        fileSize: Long?
    ): FileContent {
        val description = buildString {
            appendLine("Binary file: $fileName")
            appendLine("MIME Type: $mimeType")
            appendLine("Size: ${fileSize?.let { "$it bytes" } ?: "unknown"}")
            appendLine("Content: Binary data (cannot display as text)")
        }

        return FileContent(
            id = fileId,
            name = fileName,
            mimeType = mimeType,
            size = fileSize,
            content = description,
            contentType = "binary",
            metadata = mapOf("format" to mimeType)
        )
    }
}
