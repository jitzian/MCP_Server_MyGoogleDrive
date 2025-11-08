#!/usr/bin/env python3
"""
MCP Client Test Script for Google Drive Server

This script tests the MCP Google Drive server by sending proper JSON-RPC requests
and verifying the responses for both tools.
"""

import json
import requests
import sys
import uuid
from urllib.parse import urljoin

SERVER_URL = "http://localhost:3003/sse"

def send_mcp_request(method, params=None, request_id=None):
    """Send an MCP JSON-RPC request to the server"""
    if request_id is None:
        request_id = str(uuid.uuid4())
    
    request_data = {
        "jsonrpc": "2.0",
        "id": request_id,
        "method": method,
        "params": params or {}
    }

    try:
        print(f"\nSending request: {json.dumps(request_data, indent=2)}")
        response = requests.post(
            SERVER_URL,
            headers={"Content-Type": "application/json"},
            json=request_data,
            timeout=30
        )
        print(f"Status: {response.status_code}")
        return response.status_code, response.text
    except requests.exceptions.RequestException as e:
        return None, str(e)

def initialize_session():
    """Initialize MCP session"""
    print("Initializing MCP session...")
    print("-" * 40)
    
    status, response = send_mcp_request(
        "initialize",
        {
            "protocolVersion": "2024-11-05",
            "capabilities": {},
            "clientInfo": {
                "name": "python-test-client",
                "version": "1.0.0"
            }
        },
        request_id="init-1"
    )
    
    if status and status == 200:
        print("Session initialized successfully")
        return True
    else:
        print(f"Failed to initialize: {response}")
        return False

def test_list_files():
    """Test the list_drive_files tool"""
    print("\n\nTesting list_drive_files tool...")
    print("-" * 40)

    status, response = send_mcp_request(
        "tools/call",
        {
            "name": "list_drive_files",
            "arguments": {}
        }
    )

    if status:
        print(f"Status Code: {status}")
        try:
            response_json = json.loads(response)
            print("Response (formatted):")
            print(json.dumps(response_json, indent=2))

            # Try to parse the result content if it's a successful MCP response
            if "result" in response_json and "content" in response_json["result"]:
                content = response_json["result"]["content"]
                if content and len(content) > 0:
                    try:
                        files_data = json.loads(content[0]["text"])
                        print(f"\n✓ Found {len(files_data)} files:")
                        for i, file_info in enumerate(files_data[:5]):  # Show first 5 files
                            print(f"  {i+1}. {file_info.get('name', 'Unknown')} (ID: {file_info.get('id', 'Unknown')})")
                        if len(files_data) > 5:
                            print(f"  ... and {len(files_data) - 5} more files")
                        return files_data
                    except json.JSONDecodeError:
                        print("Content is not valid JSON")
            return None
        except json.JSONDecodeError:
            print("Raw Response:")
            print(response)
    else:
        print(f"Request failed: {response}")

    return None

def test_read_file_content(file_id):
    """Test the read_file_content tool with a specific file ID"""
    print(f"\n\nTesting read_file_content tool with file ID: {file_id}")
    print("-" * 50)

    status, response = send_mcp_request(
        "tools/call",
        {
            "name": "read_file_content",
            "arguments": {
                "fileId": file_id
            }
        }
    )

    if status:
        print(f"Status Code: {status}")
        try:
            response_json = json.loads(response)
            print("Response (formatted):")
            print(json.dumps(response_json, indent=2))

            # Try to parse the result content if it's a successful MCP response
            if "result" in response_json and "content" in response_json["result"]:
                content = response_json["result"]["content"]
                if content and len(content) > 0:
                    try:
                        file_content = json.loads(content[0]["text"])
                        print(f"\n✓ File Content Summary:")
                        print(f"  Name: {file_content.get('name', 'Unknown')}")
                        print(f"  Type: {file_content.get('mimeType', 'Unknown')}")
                        print(f"  Content Type: {file_content.get('contentType', 'Unknown')}")
                        print(f"  Size: {file_content.get('size', 'Unknown')} bytes")

                        content_text = file_content.get('content', '')
                        print(f"  Content Preview: {content_text[:200]}...")
                        if len(content_text) > 200:
                            print(f"  (Content truncated, full length: {len(content_text)} characters)")

                        return file_content
                    except json.JSONDecodeError:
                        print("Content is not valid JSON")
            return None
        except json.JSONDecodeError:
            print("Raw Response:")
            print(response)
    else:
        print(f"Request failed: {response}")

    return None

def main():
    print("=" * 60)
    print("MCP Google Drive Server Test")
    print("=" * 60)

    # Initialize session
    if not initialize_session():
        print("\n❌ Failed to initialize session. Check if server is running.")
        sys.exit(1)

    # Test 1: List files
    files = test_list_files()

    if files and len(files) > 0:
        # Test 2: Read content of the first file
        first_file = files[0]
        file_id = first_file.get("id")
        if file_id:
            test_read_file_content(file_id)
        else:
            print("\n❌ No valid file ID found to test read_file_content")
    else:
        print("\n⚠ No files found, skipping read_file_content test")

        # Still test read_file_content with a dummy ID to see error handling
        print("\nTesting read_file_content with invalid file ID (error handling test):")
        test_read_file_content("invalid_file_id_123")

    print("\n" + "=" * 60)
    print("Test completed!")
    print("=" * 60)

if __name__ == "__main__":
    main()
