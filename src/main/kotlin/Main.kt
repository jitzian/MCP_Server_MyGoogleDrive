package org.jona.com

import io.ktor.server.cio.*
import io.ktor.server.engine.*
import org.jetbrains.kotlinx.mcp.Implementation
import org.jetbrains.kotlinx.mcp.ServerCapabilities
import org.jetbrains.kotlinx.mcp.server.MCP
import org.jetbrains.kotlinx.mcp.server.Server
import org.jetbrains.kotlinx.mcp.server.ServerOptions
import org.jona.com.constants.GlobalConstants
import org.jona.com.tools.ToolManager

fun main() {
    try {
        println("Initializing Google Drive MCP Server...")
        
        // 1. Initialize our authenticated Google Drive service
        val driveService = GoogleDriveService.getDriveService()
        println("✓ Google Drive service initialized")

        // 2. Configure the MCP Server with proper capabilities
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
        println("✓ MCP server configured")

        // 3. Register all tools using ToolManager
        ToolManager.registerTools(server, driveService)
        println("✓ Tools registered: list_drive_files, list_shared_files, read_file_content, export_file")

        // 4. Start the Ktor server with MCP
        println("\nStarting MCP Google Drive Server...")
        println("Server will be available at http://${GlobalConstants.HOST}:${GlobalConstants.PORT}/sse")
        println("Waiting for client connections...")

        embeddedServer(
            CIO,
            host = GlobalConstants.HOST,
            port = GlobalConstants.PORT
        ) {
            MCP {
                return@MCP server
            }
        }.start(wait = true)
    } catch (e: Exception) {
        System.err.println("Error starting server: ${e.message}")
        e.printStackTrace()
        throw e
    }
}
