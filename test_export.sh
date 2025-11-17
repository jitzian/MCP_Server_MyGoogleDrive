#!/bin/bash

echo "=========================================="
echo "Testing Export File Tool"
echo "=========================================="
echo ""

# Note: This test requires actual Google Drive files
# You need to have shared DOCX and XLSX files with the service account
# and have their file IDs

echo "This tool will:"
echo "1. Convert DOCX files to TXT (saved in exported_files/txt/)"
echo "2. Convert XLSX/XLS files to CSV (saved in exported_files/csv/)"
echo ""
echo "To test:"
echo "1. Share a DOCX or XLSX file with: mcp-drive-server@testinglab-358120.iam.gserviceaccount.com"
echo "2. Use list_shared_files to get the file ID"
echo "3. Use export_file with that file ID"
echo ""
echo "Example usage through MCP client:"
echo "  'Export the file [filename]'"
echo "  'Convert [filename] to text'"
echo "  'Export the Excel file [filename] to CSV'"
echo ""
echo "The exported files will be saved in:"
echo "  - DOCX → exported_files/txt/[filename].txt"
echo "  - XLSX → exported_files/csv/[filename]_[sheet].csv"
echo ""
echo "Each Excel sheet will be exported as a separate CSV file."
echo ""
echo "=========================================="
echo "Server Status Check"
echo "=========================================="

# Check if server is running
if lsof -i :3003 >/dev/null 2>&1; then
    echo "✅ Server is running on port 3003"
else
    echo "❌ Server is NOT running on port 3003"
    echo "Start it with: ./manage_server.sh start"
    exit 1
fi

# Check if exported_files directory exists
if [ -d "exported_files" ]; then
    echo "✅ Export directory exists: $(pwd)/exported_files"
    
    # Check for txt subdirectory
    if [ -d "exported_files/txt" ]; then
        TXT_COUNT=$(ls -1 exported_files/txt/*.txt 2>/dev/null | wc -l)
        echo "   - TXT files: $TXT_COUNT"
        if [ $TXT_COUNT -gt 0 ]; then
            echo "     Files:"
            ls -lh exported_files/txt/*.txt | awk '{print "     - " $9 " (" $5 ")"}'
        fi
    else
        echo "   - TXT directory: Not created yet (will be created on first DOCX export)"
    fi
    
    # Check for csv subdirectory
    if [ -d "exported_files/csv" ]; then
        CSV_COUNT=$(ls -1 exported_files/csv/*.csv 2>/dev/null | wc -l)
        echo "   - CSV files: $CSV_COUNT"
        if [ $CSV_COUNT -gt 0 ]; then
            echo "     Files:"
            ls -lh exported_files/csv/*.csv | awk '{print "     - " $9 " (" $5 ")"}'
        fi
    else
        echo "   - CSV directory: Not created yet (will be created on first Excel export)"
    fi
else
    echo "⚠️  Export directory does not exist yet (will be created on first export)"
fi

echo ""
echo "=========================================="
echo "Next Steps"
echo "=========================================="
echo ""
echo "1. Share a DOCX or XLSX file with the service account"
echo "2. Ask your MCP client: 'List my shared files'"
echo "3. Then ask: 'Export [filename]' or 'Convert [filename] to text'"
echo ""
echo "The tool will automatically:"
echo "  - Download the file from Google Drive"
echo "  - Convert DOCX to TXT or XLSX to CSV"
echo "  - Save in the appropriate folder"
echo "  - Return the file path and preview"
echo ""
