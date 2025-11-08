#!/bin/bash

echo "============================================"
echo "Testing MCP Google Drive Server"
echo "============================================"
echo ""

# Test listing tools
echo "1. Listing available tools..."
echo "-------------------------------------------"
curl -s -X POST "http://localhost:3003/sse" \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "tools-list-1",
    "method": "tools/list",
    "params": {}
  }' | python3 -m json.tool 2>/dev/null || echo "Response not JSON or server not responding"

echo ""
echo ""

# Test list_drive_files
echo "2. Testing list_drive_files tool..."
echo "-------------------------------------------"
RESPONSE=$(curl -s -X POST "http://localhost:3003/sse" \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "list-files-1",
    "method": "tools/call",
    "params": {
      "name": "list_drive_files",
      "arguments": {}
    }
  }')

echo "$RESPONSE" | python3 -m json.tool 2>/dev/null || echo "Response: $RESPONSE"

# Extract first file ID if available
FILE_ID=$(echo "$RESPONSE" | python3 -c "import sys, json; data=json.load(sys.stdin); content=data.get('result',{}).get('content',[{}])[0].get('text',''); files=json.loads(content) if content else []; print(files[0]['id'] if files else '')" 2>/dev/null)

echo ""
echo ""

if [ -n "$FILE_ID" ]; then
  echo "3. Testing read_file_content with file ID: $FILE_ID..."
  echo "-------------------------------------------"
  curl -s -X POST "http://localhost:3003/sse" \
    -H "Content-Type: application/json" \
    -d "{
      \"jsonrpc\": \"2.0\",
      \"id\": \"read-file-1\",
      \"method\": \"tools/call\",
      \"params\": {
        \"name\": \"read_file_content\",
        \"arguments\": {
          \"fileId\": \"$FILE_ID\"
        }
      }
    }" | python3 -m json.tool 2>/dev/null || echo "Failed to read file"
else
  echo "3. No files found, skipping read test"
fi

echo ""
echo "============================================"
echo "Test completed!"
echo "============================================"
