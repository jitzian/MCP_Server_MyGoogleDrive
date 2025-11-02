# Google Drive MCP Server

This is an MCP (Model Context Protocol) server that provides access to Google Drive files through two main tools:

## Features

1. **List Drive Files** - Lists all files in the Google Drive with metadata
2. **Read File Content** - Reads and processes content from various file types including:
   - Text files (.txt, .md, .json, etc.)
   - Documents (.doc, .docx, .pdf)
   - Images (.png, .jpg, .gif, etc.) - with metadata extraction
   - Videos (.mp4, .mov, etc.) - with metadata extraction
   - Spreadsheets (.xls, .xlsx)
   - Presentations (.ppt, .pptx)

## Setup

1. Place your Google Service Account JSON file in `src/main/resources/service-account.json`
2. Build and run the server:
   ```bash
   ./gradlew build
   ./gradlew run
   ```

The server will start on `http://localhost:3002`

## Architecture

The codebase follows clean architecture principles:

```
src/main/kotlin/
├── Main.kt                    # Application entry point
├── GoogleDriveService.kt      # Google Drive API client
├── constants/
│   └── GlobalConstants.kt     # Application constants
├── domain/
│   ├── FileInfo.kt           # File metadata model
│   └── FileContent.kt        # File content model
└── tools/                    # MCP Tools (following single responsibility)
    ├── ToolManager.kt        # Registers all tools
    ├── ListDriveFilesTool.kt # Lists Google Drive files
    ├── ReadFileContentTool.kt # Reads file contents
    └── FileContentExtractor.kt # Extracts content from various file formats
```

## Available Tools

### 1. list_drive_files

Lists all files in the Google Drive root folder.

**Request:**
```json
{
  "jsonrpc": "2.0",
  "id": 1,
  "method": "tools/call",
  "params": {
    "name": "list_drive_files",
    "arguments": {}
  }
}
```

**Response:**
Returns a JSON array of `FileInfo` objects with:
- `id`: Google Drive file ID
- `name`: File name
- `mimeType`: MIME type of the file
- `size`: File size in bytes
- `modifiedTime`: Last modification timestamp

### 2. read_file_content

Reads and processes the content of a specific file.

**Request:**
```json
{
  "jsonrpc": "2.0",
  "id": 2,
  "method": "tools/call",
  "params": {
    "name": "read_file_content",
    "arguments": {
      "fileId": "your-google-drive-file-id"
    }
  }
}
```

**Response:**
Returns a `FileContent` object with:
- `id`: File ID
- `name`: File name
- `mimeType`: MIME type
- `size`: File size
- `content`: Extracted content (text, metadata description, etc.)
- `contentType`: Type of content extraction performed
- `metadata`: Additional metadata extracted from the file

## Content Processing Capabilities

The server can handle various file types:

- **Text Files**: Direct text extraction
- **Documents** (DOC, DOCX): Text extraction using Apache Tika
- **PDFs**: Text extraction using Apache Tika
- **Images**: Metadata extraction (dimensions, format, EXIF data)
- **Videos**: Metadata extraction (format, duration, codec info)
- **Spreadsheets**: Content extraction from Excel files
- **Binary Files**: Basic metadata and description

## Dependencies

Key libraries used:
- **Kotlin MCP SDK**: For MCP protocol implementation
- **Google Drive API**: For accessing Google Drive
- **Apache Tika**: For content extraction from various file formats
- **Apache POI**: For Microsoft Office document processing
- **PDFBox**: For PDF processing
- **Ktor**: For HTTP server functionality

## Usage with MCP Clients

This server is designed to work with MCP-compatible clients like Claude Desktop or other AI assistants that support the Model Context Protocol.

To connect this server to Claude Desktop, add it to your MCP configuration:

```json
{
  "mcpServers": {
    "google-drive": {
      "command": "java",
      "args": ["-jar", "path/to/your/server.jar"],
      "env": {}
    }
  }
}
```

## Error Handling

The server includes comprehensive error handling for:
- Google Drive API errors
- File processing errors
- Unsupported file types
- Network connectivity issues

All errors are returned as proper MCP error responses with descriptive messages.
