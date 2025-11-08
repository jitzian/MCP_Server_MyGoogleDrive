#!/bin/bash

# Test script for MCP server tools
SERVER_URL="http://localhost:3003/sse"

echo "Testing MCP Server at $SERVER_URL"
echo "=================================="
echo ""

# Test 1: List Drive Files
echo "Test 1: Listing Google Drive files..."
curl -X POST "$SERVER_URL" \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 2,
    "method": "tools/call",
    "params": {
      "name": "list_drive_files",
      "arguments": {}
    }
  }' 2>/dev/null | jq '.' || echo "Failed to parse JSON response"

echo ""
echo "=================================="
echo ""

# Test 2: Check if we can list tools
echo "Test 2: Listing available tools..."
curl -X POST "$SERVER_URL" \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 3,
    "method": "tools/list",
    "params": {}
  }' 2>/dev/null | jq '.' || echo "Failed to parse JSON response"

echo ""
echo "=================================="
