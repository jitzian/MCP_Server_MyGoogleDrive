#!/usr/bin/env python3
"""
Simple MCP SSE Test Client
Tests the MCP server using proper SSE protocol with session management
"""

import json
import sys
import time
import http.client
from urllib.parse import urlparse

SERVER_URL = "http://localhost:3003/sse"

def test_with_session():
    """Test MCP server tools with a session"""
    print("=" * 60)
    print("MCP Google Drive Server Test (SSE)")
    print("=" * 60)
    print("")
    
    url = urlparse(SERVER_URL)
    conn = http.client.HTTPConnection(url.netloc)
    
    try:
        # Test 1: Initialize session
        print("1. Initializing session...")
        print("-" * 40)
        init_request = {
            "jsonrpc": "2.0",
            "id": 1,
            "method": "initialize",
            "params": {
                "protocolVersion": "2024-11-05",
                "capabilities": {},
                "clientInfo": {
                    "name": "python-test-client",
                    "version": "1.0.0"
                }
            }
        }
        
        conn.request("POST", url.path, 
                    body=json.dumps(init_request),
                    headers={"Content-Type": "application/json"})
        
        response = conn.getresponse()
        print(f"Status: {response.status}")
        response_data = response.read().decode()
        if response_data:
            print(f"Response: {json.dumps(json.loads(response_data), indent=2)}")
        print("")
        
        # Give server a moment
        time.sleep(1)
        
        # Test 2: List available tools
        print("2. Listing available tools...")
        print("-" * 40)
        tools_request = {
            "jsonrpc": "2.0",
            "id": 2,
            "method": "tools/list",
            "params": {}
        }
        
        conn.request("POST", url.path,
                    body=json.dumps(tools_request),
                    headers={"Content-Type": "application/json"})
        
        response = conn.getresponse()
        print(f"Status: {response.status}")
        response_data = response.read().decode()
        if response_data:
            try:
                tools_response = json.loads(response_data)
                print(f"Response: {json.dumps(tools_response, indent=2)}")
                if "result" in tools_response and "tools" in tools_response["result"]:
                    tools = tools_response["result"]["tools"]
                    print(f"\n✓ Found {len(tools)} tools:")
                    for tool in tools:
                        print(f"  - {tool['name']}: {tool.get('description', 'No description')[:60]}...")
            except json.JSONDecodeError:
                print(f"Response (raw): {response_data}")
        print("")
        
        time.sleep(1)
        
        # Test 3: Call list_drive_files tool
        print("3. Calling list_drive_files tool...")
        print("-" * 40)
        call_request = {
            "jsonrpc": "2.0",
            "id": 3,
            "method": "tools/call",
            "params": {
                "name": "list_drive_files",
                "arguments": {}
            }
        }
        
        conn.request("POST", url.path,
                    body=json.dumps(call_request),
                    headers={"Content-Type": "application/json"})
        
        response = conn.getresponse()
        print(f"Status: {response.status}")
        response_data = response.read().decode()
        if response_data:
            try:
                call_response = json.loads(response_data)
                print(f"Response: {json.dumps(call_response, indent=2)}")
                
                # Parse the actual file list
                if "result" in call_response and "content" in call_response["result"]:
                    content = call_response["result"]["content"]
                    if content and len(content) > 0:
                        try:
                            files_data = json.loads(content[0]["text"])
                            print(f"\n✓ Found {len(files_data)} files in Google Drive:")
                            for i, file_info in enumerate(files_data[:5]):
                                print(f"  {i+1}. {file_info.get('name', 'Unknown')}")
                                print(f"     ID: {file_info.get('id', 'Unknown')}")
                                print(f"     Type: {file_info.get('mimeType', 'Unknown')}")
                            if len(files_data) > 5:
                                print(f"  ... and {len(files_data) - 5} more files")
                            
                            # Test 4: Read first file if available
                            if len(files_data) > 0:
                                first_file_id = files_data[0].get("id")
                                print("")
                                print("4. Reading content of first file...")
                                print("-" * 40)
                                
                                read_request = {
                                    "jsonrpc": "2.0",
                                    "id": 4,
                                    "method": "tools/call",
                                    "params": {
                                        "name": "read_file_content",
                                        "arguments": {
                                            "fileId": first_file_id
                                        }
                                    }
                                }
                                
                                conn.request("POST", url.path,
                                            body=json.dumps(read_request),
                                            headers={"Content-Type": "application/json"})
                                
                                response = conn.getresponse()
                                print(f"Status: {response.status}")
                                response_data = response.read().decode()
                                if response_data:
                                    try:
                                        read_response = json.loads(response_data)
                                        print(f"Response summary: {json.dumps({k: v for k, v in read_response.items() if k != 'result'}, indent=2)}")
                                        
                                        if "result" in read_response and "content" in read_response["result"]:
                                            result_content = read_response["result"]["content"]
                                            if result_content and len(result_content) > 0:
                                                file_content = json.loads(result_content[0]["text"])
                                                print(f"\n✓ File content retrieved:")
                                                print(f"  Name: {file_content.get('name', 'Unknown')}")
                                                print(f"  Type: {file_content.get('mimeType', 'Unknown')}")
                                                print(f"  Size: {file_content.get('size', 'Unknown')} bytes")
                                                print(f"  Content Type: {file_content.get('contentType', 'Unknown')}")
                                                content_preview = str(file_content.get('content', ''))[:200]
                                                print(f"  Content Preview: {content_preview}...")
                                    except json.JSONDecodeError as e:
                                        print(f"Response (raw): {response_data}")
                                        print(f"JSON Error: {e}")
                        except json.JSONDecodeError as e:
                            print(f"Error parsing files: {e}")
                            print(f"Content: {content[0]['text'][:200]}")
            except json.JSONDecodeError:
                print(f"Response (raw): {response_data}")
        print("")
        
    except Exception as e:
        print(f"Error: {e}")
        import traceback
        traceback.print_exc()
    finally:
        conn.close()
    
    print("")
    print("=" * 60)
    print("Test completed!")
    print("=" * 60)

if __name__ == "__main__":
    test_with_session()
