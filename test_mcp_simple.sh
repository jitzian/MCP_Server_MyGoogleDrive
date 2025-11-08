#!/bin/bash

# Simple MCP test using curl
echo "Testing MCP Google Drive Server with curl"
echo "=========================================="

SERVER_URL="http://localhost:3002"

echo -e "\n1. Testing list_drive_files tool:"
echo "---------------------------------"

# Test list files
LIST_REQUEST='{
  "jsonrpc": "2.0",
  "id": 1,
  "method": "tools/call",
  "params": {
    "name": "list_drive_files",
    "arguments": {}
  }
}'

echo "Sending request..."
RESPONSE=$(curl -s -X POST "$SERVER_URL" \
  -H "Content-Type: application/json" \
  -d "$LIST_REQUEST")

echo "Response:"
echo "$RESPONSE" | jq '.' 2>/dev/null || echo "$RESPONSE"

echo -e "\n2. Testing read_file_content tool (with dummy ID for error handling):"
echo "-------------------------------------------------------------------"

# Test read file content with dummy ID
READ_REQUEST='{
  "jsonrpc": "2.0",
  "id": 2,
  "method": "tools/call",
  "params": {
    "name": "read_file_content",
    "arguments": {
      "fileId": "dummy_file_id_for_test"
    }
  }
}'

echo "Sending request..."
RESPONSE=$(curl -s -X POST "$SERVER_URL" \
  -H "Content-Type: application/json" \
  -d "$READ_REQUEST")

echo "Response:"
echo "$RESPONSE" | jq '.' 2>/dev/null || echo "$RESPONSE"

echo -e "\n=========================================="
echo "Test completed!"

# Check if server is still running
if lsof -i :3002 > /dev/null 2>&1; then
    echo "✅ Server is still running on port 3002"
else
    echo "❌ Server is not running on port 3002"
fi
