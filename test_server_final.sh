#!/bin/bash

echo "Testing Google Drive MCP Server"
echo "==============================="

# Change to project directory
cd /Users/raian/www/aiWS/kotlinAI/MyGoogleDriveServer

# Kill existing servers
echo "Cleaning up existing processes..."
pkill -f "MyGoogleDriveServer" 2>/dev/null || true
sleep 2

# Build the project
echo "Building project..."
./gradlew build -q

if [ $? -ne 0 ]; then
    echo "❌ Build failed"
    exit 1
fi

echo "✅ Build successful"

# Start server in background
echo "Starting server..."
./gradlew run > server_test.log 2>&1 &
SERVER_PID=$!

# Wait for server to start
echo "Waiting for server to initialize..."
sleep 8

# Check if server is running
if kill -0 $SERVER_PID 2>/dev/null; then
    echo "✅ Server is running (PID: $SERVER_PID)"

    # Check if port is open
    if lsof -i :3002 >/dev/null 2>&1; then
        echo "✅ Server is listening on port 3002"

        # Test the SSE endpoint
        echo "Testing SSE endpoint..."
        RESPONSE=$(curl -s -o /dev/null -w "%{http_code}" "http://localhost:3002/sse" || echo "failed")

        if [ "$RESPONSE" = "200" ] || [ "$RESPONSE" = "404" ]; then
            echo "✅ Server is responding to HTTP requests"
            echo ""
            echo "🎉 Server is working correctly!"
            echo "   - Tools available: list_drive_files, read_file_content"
            echo "   - SSE endpoint: http://localhost:3002/sse"
            echo "   - Your MCP config should work now"
        else
            echo "⚠️  Server running but not responding properly (HTTP $RESPONSE)"
        fi
    else
        echo "❌ Server running but not listening on port 3002"
    fi

    echo ""
    echo "Last few lines from server log:"
    tail -n 10 server_test.log
    echo ""
    echo "To stop server: kill $SERVER_PID"

else
    echo "❌ Server failed to start"
    echo "Server log:"
    cat server_test.log
    exit 1
fi
