package org.jona.com.tools

import com.google.api.services.drive.Drive
import kotlinx.serialization.json.*
import org.jetbrains.kotlinx.mcp.Tool
import org.jetbrains.kotlinx.mcp.server.Server

object ToolManager {

    fun registerTools(server: Server, driveService: Drive) {
        // Register list drive files tool
        server.addTool(
            name = "list_drive_files",
            description = "Lists all files and folders from Google Drive with detailed information including file ID, name, MIME type, size, and modification time. If folderId is provided, lists files in that folder; otherwise lists files in the root folder.",
            inputSchema = Tool.Input(
                properties = JsonObject(mapOf(
                    "folderId" to JsonObject(mapOf(
                        "type" to JsonPrimitive("string"),
                        "description" to JsonPrimitive("Optional Google Drive folder ID. If provided, lists files in this folder. If omitted, lists files in the root folder.")
                    ))
                ))
            )
        ) { request ->
            ListDriveFilesTool.execute(driveService, request)
        }

        // Register read file content tool
        server.addTool(
            name = "read_file_content",
            description = "Reads the contents of a specific file from Google Drive. Supports various file formats including text files, documents (.doc, .docx), PDFs, images (with metadata extraction), and videos (with metadata extraction).",
            inputSchema = Tool.Input(
                properties = JsonObject(mapOf(
                    "fileId" to JsonObject(mapOf(
                        "type" to JsonPrimitive("string"),
                        "description" to JsonPrimitive("The Google Drive file ID to read content from")
                    ))
                ))
            )
        ) { request ->
            ReadFileContentTool.execute(driveService, request)
        }
    }
}
