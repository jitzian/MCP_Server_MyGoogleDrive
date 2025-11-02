package org.jona.com

import io.ktor.server.application.*
import io.ktor.server.cio.*
import io.ktor.server.engine.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.jetbrains.kotlinx.mcp.CallToolResult
import org.jetbrains.kotlinx.mcp.Implementation
import org.jetbrains.kotlinx.mcp.ServerCapabilities
import org.jetbrains.kotlinx.mcp.TextContent
import org.jetbrains.kotlinx.mcp.Tool
import org.jetbrains.kotlinx.mcp.server.MCP
import org.jetbrains.kotlinx.mcp.server.Server
import org.jetbrains.kotlinx.mcp.server.ServerOptions

@Serializable
data class FileInfo(val id: String, val name: String)

fun main() {
    // 1. Initialize our authenticated Google Drive service
    val driveService = GoogleDriveService.getDriveService()

    // 2. Configure the MCP Server
    val server = Server(
        Implementation(
            name = "google-drive-server",
            version = "1.0.0"
        ),
        ServerOptions(
            capabilities = ServerCapabilities(
                tools = ServerCapabilities.Tools(listChanged = false)
            )
        )
    )

    // 3. Add a tool to list Google Drive files
    server.addTool(
        name = "list_drive_files",
        description = "Lists all files and folders from the root of the Google Drive.",
        inputSchema = Tool.Input()
    ) { request ->
        try {
            // Call our Google Drive service
            val files = driveService.files().list()
                .setFields("files(id, name)")
                .execute()
                .files

            // Format the results
            val fileInfos = files.map { FileInfo(id = it.id, name = it.name) }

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

    // 4. Start the Ktor server with MCP
    embeddedServer(CIO, host = "0.0.0.0", port = 3002) {
        MCP {
            return@MCP server
        }
    }.start(wait = true)

    println("MCP Server running on port 3002")
}