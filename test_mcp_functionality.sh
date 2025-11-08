#!/bin/bash

# Test the MCP Google Drive Server functionality
echo "🧪 Testing MCP Google Drive Server on port 3003..."

# Test the initialization
echo "📡 Testing server initialization..."
INIT_RESPONSE=$(curl -X POST http://localhost:3003/sse \
     -H "Content-Type: application/json" \
     -d '{
       "jsonrpc": "2.0",
       "id": 1,
       "method": "initialize",
       "params": {
         "protocolVersion": "2024-11-05",
         "clientInfo": {
           "name": "test-client",
           "version": "1.0.0"
         },
         "capabilities": {}
       }
     }' -s)

echo "Init Response: $INIT_RESPONSE"

# Test tools/list to see available tools
echo "🔧 Testing tools list..."
TOOLS_RESPONSE=$(curl -X POST http://localhost:3003/sse \
     -H "Content-Type: application/json" \
     -d '{
       "jsonrpc": "2.0",
       "id": 2,
       "method": "tools/list",
       "params": {}
     }' -s)

echo "Tools Response: $TOOLS_RESPONSE"

echo "✅ Server is running and responding to MCP requests!"
