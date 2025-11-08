#!/bin/bash

# Test script for MCP Google Drive Server
# This script tests both the list_drive_files and read_file_content tools

SERVER_URL="http://localhost:3002"

echo "Testing MCP Google Drive Server..."
echo "=================================="

# Test 1: List Drive Files
echo -e "\n1. Testing list_drive_files tool:"
echo "-----------------------------------"

# Create MCP request for listing files
LIST_REQUEST='{
  "jsonrpc": "2.0",
  "id": 1,
  "method": "tools/call",
  "params": {
    "name": "list_drive_files",
    "arguments": {}
  }
}'

echo "Sending request to list files..."
curl -X POST "$SERVER_URL" \
  -H "Content-Type: application/json" \
  -d "$LIST_REQUEST" \
  2>/dev/null | jq '.' || echo "Response (raw): $(curl -X POST "$SERVER_URL" -H "Content-Type: application/json" -d "$LIST_REQUEST" 2>/dev/null)"

echo -e "\n"

# Note: For testing read_file_content, we would need a specific file ID
# This is just showing the structure of how to test it
echo "2. Testing read_file_content tool (structure example):"
echo "-----------------------------------------------------"
echo "To test read_file_content, you would need to:"
echo "1. Get a file ID from the list_drive_files response"
echo "2. Use a request like this:"
echo '{
  "jsonrpc": "2.0",
  "id": 2,
  "method": "tools/call",
  "params": {
    "name": "read_file_content",
    "arguments": {
      "fileId": "YOUR_FILE_ID_HERE"
    }
  }
}'

echo -e "\nServer is running on $SERVER_URL"
echo "Tools available: list_drive_files, read_file_content"
