#!/bin/bash

echo "Testing MCP Google Drive Server Stability"
echo "========================================"

# Kill any existing servers
pkill -f "MyGoogleDriveServer" || true
sleep 2

echo "Starting server in background..."
cd /Users/raian/www/aiWS/kotlinAI/MyGoogleDriveServer
nohup ./gradlew run > server.log 2>&1 &
SERVER_PID=$!
echo "Server started with PID: $SERVER_PID"

echo "Waiting 10 seconds for server to initialize..."
sleep 10

echo "Checking if server is still running..."
if ps -p $SERVER_PID > /dev/null; then
    echo "✅ Server is running successfully (PID: $SERVER_PID)"
    echo "Last few lines from server log:"
    tail -n 10 server.log
else
    echo "❌ Server has stopped"
    echo "Server log contents:"
    cat server.log
fi

echo ""
echo "To stop the server later, run: kill $SERVER_PID"
echo "To monitor the server, run: tail -f server.log"
