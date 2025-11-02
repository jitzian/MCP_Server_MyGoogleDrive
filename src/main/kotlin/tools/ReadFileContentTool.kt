package org.jona.com.tools

import com.google.api.services.drive.Drive
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.jetbrains.kotlinx.mcp.CallToolRequest
import org.jetbrains.kotlinx.mcp.CallToolResult
import org.jetbrains.kotlinx.mcp.TextContent
import org.jona.com.domain.FileContent

object ReadFileContentTool {

    fun execute(driveService: Drive, request: CallToolRequest): CallToolResult {
        return try {
            val fileId = try {
                request.arguments.jsonObject["fileId"]?.jsonPrimitive?.content
            } catch (e: Exception) {
                null
            } ?: return CallToolResult(
                content = listOf(TextContent("Error: fileId parameter is required"))
            )

            // Get file metadata first
            val file = driveService.files().get(fileId)
                .setFields("id, name, mimeType, size")
                .execute()

            // Download file content
            val inputStream = driveService.files().get(fileId).executeMediaAsInputStream()

            // Extract content using our FileContentExtractor
            val fileContent = FileContentExtractor.extractContent(
                fileId = file.id,
                fileName = file.name,
                mimeType = file.mimeType,
                inputStream = inputStream,
                fileSize = file.getSize()
            )

            // Serialize to JSON string for the response
            val jsonString = Json.encodeToString(FileContent.serializer(), fileContent)

            CallToolResult(
                content = listOf(TextContent(jsonString))
            )
        } catch (e: Exception) {
            e.printStackTrace()
            CallToolResult(
                content = listOf(TextContent("Failed to read file content: ${e.message}"))
            )
        }
    }
}
