package org.jona.com.tools

import com.google.api.services.drive.Drive
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.jetbrains.kotlinx.mcp.CallToolRequest
import org.jetbrains.kotlinx.mcp.CallToolResult
import org.jetbrains.kotlinx.mcp.TextContent
import org.jona.com.domain.FileInfo

object ListDriveFilesTool {

    fun execute(driveService: Drive, request: CallToolRequest): CallToolResult {
        return try {
            // Extract optional folderId parameter from request
            val folderId = try {
                request.arguments.jsonObject["folderId"]?.jsonPrimitive?.content
            } catch (e: Exception) {
                null
            }
            
            // Build the query based on whether a folder is specified
            val query = if (!folderId.isNullOrEmpty()) {
                "'$folderId' in parents"
            } else {
                // List files in root if no folder specified
                "'root' in parents"
            }
            
            // Call our Google Drive service with the query
            val files = driveService.files().list()
                .setQ(query)
                .setFields("files(id, name, mimeType, size, modifiedTime)")
                .execute()
                .files

            // Format the results with more details
            val fileInfos = files.map {
                FileInfo(
                    id = it.id,
                    name = it.name,
                    mimeType = it.mimeType,
                    size = it.getSize()?.toString(),
                    modifiedTime = it.modifiedTime?.toString()
                )
            }

            // Serialize to JSON string for the response
            val jsonString = Json.encodeToString(
                kotlinx.serialization.builtins.ListSerializer(FileInfo.serializer()),
                fileInfos
            )

            // Return successful result
            CallToolResult(
                content = listOf(TextContent(jsonString))
            )
        } catch (e: Exception) {
            e.printStackTrace()
            CallToolResult(
                content = listOf(TextContent("Failed to list Drive files: ${e.message}"))
            )
        }
    }
}
