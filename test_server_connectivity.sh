#!/bin/bash

# Test script to verify MCP server functionality
echo "Testing MCP Google Drive Server..."

# Test 1: Check if server is responding
echo "1. Testing server connectivity..."
curl -f http://localhost:3002/sse -H "Accept: text/event-stream" -m 5 -s > /dev/null
if [ $? -eq 0 ]; then
    echo "✅ Server is responding on port 3002"
else
    echo "❌ Server is not responding on port 3002"
    exit 1
fi

# Test 2: Check server capabilities
echo "2. Testing server initialization..."
curl -X POST http://localhost:3002/sse \
     -H "Content-Type: application/json" \
     -d '{"jsonrpc":"2.0","id":1,"method":"initialize","params":{"protocolVersion":"2024-11-05","clientInfo":{"name":"test-client","version":"1.0.0"},"capabilities":{}}}' \
     -s | jq . 2>/dev/null
if [ $? -eq 0 ]; then
    echo "✅ Server initialization successful"
else
    echo "❌ Server initialization failed"
fi

echo "✅ MCP Server test completed"
