#!/bin/bash

echo "=========================================="
echo "Direct Test of Google Drive MCP Server"
echo "=========================================="
echo ""

SESSION_ID=$(uuidgen | tr '[:upper:]' '[:lower:]')
echo "Session ID: $SESSION_ID"
echo ""

# Open SSE connection in background and save to file
echo "Opening SSE connection..."
curl -N -H "Accept: text/event-stream" \
  "http://localhost:3003/sse?sessionId=$SESSION_ID" > /tmp/sse_output_$SESSION_ID.txt 2>&1 &
SSE_PID=$!
echo "SSE connection opened (PID: $SSE_PID)"
sleep 2

# Test 1: Initialize
echo ""
echo "1. Sending initialize request..."
echo "-------------------------------------------"
curl -s -X POST "http://localhost:3003/sse?sessionId=$SESSION_ID" \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 1,
    "method": "initialize",
    "params": {
      "protocolVersion": "2024-11-05",
      "capabilities": {},
      "clientInfo": {
        "name": "test-client",
        "version": "1.0.0"
      }
    }
  }'

sleep 1
echo ""
echo "SSE Response:"
cat /tmp/sse_output_$SESSION_ID.txt 2>/dev/null | head -20
echo ""

# Test 2: List tools
echo ""
echo "2. Sending tools/list request..."
echo "-------------------------------------------"
curl -s -X POST "http://localhost:3003/sse?sessionId=$SESSION_ID" \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 2,
    "method": "tools/list",
    "params": {}
  }'

sleep 1
echo ""
echo "SSE Response:"
cat /tmp/sse_output_$SESSION_ID.txt 2>/dev/null | tail -20
echo ""

# Test 3: Call list_drive_files
echo ""
echo "3. Sending list_drive_files tool call..."
echo "-------------------------------------------"
curl -s -X POST "http://localhost:3003/sse?sessionId=$SESSION_ID" \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 3,
    "method": "tools/call",
    "params": {
      "name": "list_drive_files",
      "arguments": {}
    }
  }'

sleep 2
echo ""
echo "SSE Response:"
cat /tmp/sse_output_$SESSION_ID.txt 2>/dev/null | tail -30
echo ""

# Cleanup
kill $SSE_PID 2>/dev/null
rm /tmp/sse_output_$SESSION_ID.txt 2>/dev/null

echo ""
echo "=========================================="
echo "Test completed!"
echo "=========================================="
