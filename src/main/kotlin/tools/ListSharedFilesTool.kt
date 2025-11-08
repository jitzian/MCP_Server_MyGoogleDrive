package org.jona.com.tools

import com.google.api.services.drive.Drive
import kotlinx.serialization.json.Json
import org.jetbrains.kotlinx.mcp.CallToolRequest
import org.jetbrains.kotlinx.mcp.CallToolResult
import org.jetbrains.kotlinx.mcp.TextContent
import org.jona.com.domain.FileInfo

object ListSharedFilesTool {

    fun execute(driveService: Drive, request: CallToolRequest): CallToolResult {
        return try {
            // List all files that are shared with the service account
            // This includes files in "Shared with me" section
            val files = driveService.files().list()
                .setQ("sharedWithMe=true")
                .setFields("files(id, name, mimeType, size, modifiedTime, owners, sharingUser)")
                .setPageSize(100)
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

            // Return successful result with additional info
            val message = if (fileInfos.isEmpty()) {
                "No files are shared with the service account (${driveService.applicationName}). " +
                "To share files, go to Google Drive, right-click on a folder/file, click 'Share', " +
                "and add: mcp-drive-server@testinglab-358120.iam.gserviceaccount.com"
            } else {
                "Found ${fileInfos.size} shared files/folders"
            }
            
            CallToolResult(
                content = listOf(
                    TextContent("$message\n\n$jsonString")
                )
            )
        } catch (e: Exception) {
            e.printStackTrace()
            CallToolResult(
                content = listOf(TextContent("Failed to list shared files: ${e.message}"))
            )
        }
    }
}
