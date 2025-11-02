#!/bin/bash

# Google Drive MCP Server Management Script
# This script helps start/stop the Google Drive MCP server

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PID_FILE="$SCRIPT_DIR/server.pid"
PORT=3003

case "$1" in
    start)
        echo "🚀 Starting Google Drive MCP Server on port $PORT..."

        # Kill any existing processes on the port
        if lsof -ti:$PORT >/dev/null 2>&1; then
            echo "⚠️  Port $PORT is in use, cleaning up..."
            lsof -ti:$PORT | xargs kill -9 2>/dev/null || true
            sleep 2
        fi

        # Start the server in background
        cd "$SCRIPT_DIR"
        nohup ./gradlew run > server.log 2>&1 &
        SERVER_PID=$!
        echo $SERVER_PID > "$PID_FILE"

        # Wait a moment and check if server started
        sleep 5
        if curl -f http://localhost:$PORT/sse -H "Accept: text/event-stream" -m 3 -s >/dev/null 2>&1; then
            echo "✅ Google Drive MCP Server started successfully!"
            echo "   Server URL: http://localhost:$PORT/sse"
            echo "   PID: $SERVER_PID"
            echo "   Logs: $SCRIPT_DIR/server.log"
        else
            echo "❌ Failed to start server. Check logs at $SCRIPT_DIR/server.log"
            exit 1
        fi
        ;;

    stop)
        echo "🛑 Stopping Google Drive MCP Server..."

        if [ -f "$PID_FILE" ]; then
            PID=$(cat "$PID_FILE")
            if kill -0 $PID 2>/dev/null; then
                kill $PID
                rm -f "$PID_FILE"
                echo "✅ Server stopped (PID: $PID)"
            else
                echo "⚠️  Process $PID not found, cleaning up PID file"
                rm -f "$PID_FILE"
            fi
        fi

        # Force kill any processes on port
        if lsof -ti:$PORT >/dev/null 2>&1; then
            echo "🧹 Force killing processes on port $PORT..."
            lsof -ti:$PORT | xargs kill -9 2>/dev/null || true
        fi
        ;;

    restart)
        $0 stop
        sleep 2
        $0 start
        ;;

    status)
        if [ -f "$PID_FILE" ] && kill -0 $(cat "$PID_FILE") 2>/dev/null; then
            PID=$(cat "$PID_FILE")
            echo "✅ Server is running (PID: $PID)"
            if curl -f http://localhost:$PORT/sse -H "Accept: text/event-stream" -m 3 -s >/dev/null 2>&1; then
                echo "   Server is responding correctly on port $PORT"
            else
                echo "   ⚠️  Server process exists but not responding on port $PORT"
            fi
        else
            echo "❌ Server is not running"
            if lsof -ti:$PORT >/dev/null 2>&1; then
                echo "   ⚠️  But port $PORT is occupied by another process"
            fi
        fi
        ;;

    logs)
        echo "📋 Server logs:"
        echo "===================="
        if [ -f "$SCRIPT_DIR/server.log" ]; then
            tail -n 50 "$SCRIPT_DIR/server.log"
        else
            echo "No log file found"
        fi
        ;;

    *)
        echo "Usage: $0 {start|stop|restart|status|logs}"
        echo ""
        echo "Commands:"
        echo "  start   - Start the Google Drive MCP Server"
        echo "  stop    - Stop the Google Drive MCP Server"
        echo "  restart - Restart the Google Drive MCP Server"
        echo "  status  - Check server status"
        echo "  logs    - Show recent server logs"
        exit 1
        ;;
esac
