package org.jona.com.tools

import com.google.api.services.drive.Drive
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.apache.poi.hssf.usermodel.HSSFWorkbook
import org.apache.poi.xwpf.usermodel.XWPFDocument
import org.jetbrains.kotlinx.mcp.CallToolRequest
import org.jetbrains.kotlinx.mcp.CallToolResult
import org.jetbrains.kotlinx.mcp.TextContent
import java.io.File
import java.io.FileWriter
import java.io.ByteArrayInputStream

object ExportFileTool {

    private val exportBaseDir = File("exported_files")

    fun execute(driveService: Drive, request: CallToolRequest): CallToolResult {
        return try {
            // Extract fileId from request
            val fileId = try {
                request.arguments.jsonObject["fileId"]?.jsonPrimitive?.content
            } catch (e: Exception) {
                null
            } ?: return CallToolResult(
                content = listOf(TextContent("Error: fileId parameter is required"))
            )

            // Get file metadata
            val file = driveService.files().get(fileId)
                .setFields("id, name, mimeType, size")
                .execute()

            // Download file content
            val inputStream = driveService.files().get(fileId).executeMediaAsInputStream()
            val bytes = inputStream.readBytes()

            // Process based on file type
            val result = when (file.mimeType) {
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> {
                    exportDocxToTxt(file.name, bytes)
                }
                "application/msword" -> {
                    // For older .doc files, we'll provide a message
                    "Old Word format (.doc) detected. Please convert to .docx format first or use Google Docs export."
                }
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" -> {
                    exportXlsxToCsv(file.name, bytes)
                }
                "application/vnd.ms-excel" -> {
                    exportXlsToCsv(file.name, bytes)
                }
                else -> {
                    "Unsupported file type: ${file.mimeType}. Only DOCX and Excel files (XLSX, XLS) can be exported."
                }
            }

            CallToolResult(
                content = listOf(TextContent(result))
            )
        } catch (e: Exception) {
            e.printStackTrace()
            CallToolResult(
                content = listOf(TextContent("Failed to export file: ${e.message}\n${e.stackTraceToString()}"))
            )
        }
    }

    private fun exportDocxToTxt(fileName: String, bytes: ByteArray): String {
        return try {
            // Create txt directory
            val txtDir = File(exportBaseDir, "txt")
            txtDir.mkdirs()

            // Extract text from DOCX
            val document = XWPFDocument(ByteArrayInputStream(bytes))
            val text = StringBuilder()

            // Extract text from paragraphs
            document.paragraphs.forEach { paragraph ->
                text.append(paragraph.text).append("\n")
            }

            // Extract text from tables
            document.tables.forEach { table ->
                table.rows.forEach { row ->
                    row.tableCells.forEach { cell ->
                        text.append(cell.text).append("\t")
                    }
                    text.append("\n")
                }
            }

            // Generate output filename
            val baseName = fileName.removeSuffix(".docx").removeSuffix(".DOCX")
            val outputFile = File(txtDir, "$baseName.txt")

            // Write to file
            FileWriter(outputFile).use { writer ->
                writer.write(text.toString())
            }

            document.close()

            buildString {
                appendLine("✅ Successfully exported DOCX to TXT")
                appendLine("Original file: $fileName")
                appendLine("Output file: ${outputFile.absolutePath}")
                appendLine("Content size: ${text.length} characters")
                appendLine("Preview (first 200 chars):")
                appendLine(text.toString().take(200) + if (text.length > 200) "..." else "")
            }
        } catch (e: Exception) {
            "Failed to export DOCX: ${e.message}"
        }
    }

    private fun exportXlsxToCsv(fileName: String, bytes: ByteArray): String {
        return try {
            // Create csv directory
            val csvDir = File(exportBaseDir, "csv")
            csvDir.mkdirs()

            // Open workbook
            val workbook = XSSFWorkbook(ByteArrayInputStream(bytes))
            val results = mutableListOf<String>()

            // Process each sheet
            workbook.forEach { sheet ->
                val sheetName = sheet.sheetName
                val baseName = fileName.removeSuffix(".xlsx").removeSuffix(".XLSX")
                val outputFile = File(csvDir, "${baseName}_${sheetName}.csv")

                var rowCount = 0
                FileWriter(outputFile).use { writer ->
                    sheet.forEach { row ->
                        val cells = mutableListOf<String>()
                        row.forEach { cell ->
                            val cellValue = when (cell.cellType) {
                                org.apache.poi.ss.usermodel.CellType.STRING -> cell.stringCellValue
                                org.apache.poi.ss.usermodel.CellType.NUMERIC -> {
                                    if (org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(cell)) {
                                        cell.dateCellValue.toString()
                                    } else {
                                        cell.numericCellValue.toString()
                                    }
                                }
                                org.apache.poi.ss.usermodel.CellType.BOOLEAN -> cell.booleanCellValue.toString()
                                org.apache.poi.ss.usermodel.CellType.FORMULA -> {
                                    try {
                                        cell.numericCellValue.toString()
                                    } catch (e: Exception) {
                                        try {
                                            cell.stringCellValue
                                        } catch (e: Exception) {
                                            ""
                                        }
                                    }
                                }
                                else -> ""
                            }
                            // Escape quotes and wrap in quotes if contains comma or newline
                            val escaped = cellValue.replace("\"", "\"\"")
                            cells.add(if (escaped.contains(",") || escaped.contains("\n")) "\"$escaped\"" else escaped)
                        }
                        writer.write(cells.joinToString(",") + "\n")
                        rowCount++
                    }
                }

                results.add("Sheet '$sheetName': ${outputFile.absolutePath} ($rowCount rows)")
            }

            workbook.close()

            buildString {
                appendLine("✅ Successfully exported XLSX to CSV")
                appendLine("Original file: $fileName")
                appendLine("Sheets exported: ${results.size}")
                results.forEach { appendLine("  - $it") }
            }
        } catch (e: Exception) {
            "Failed to export XLSX: ${e.message}"
        }
    }

    private fun exportXlsToCsv(fileName: String, bytes: ByteArray): String {
        return try {
            // Create csv directory
            val csvDir = File(exportBaseDir, "csv")
            csvDir.mkdirs()

            // Open workbook (old Excel format)
            val workbook = HSSFWorkbook(ByteArrayInputStream(bytes))
            val results = mutableListOf<String>()

            // Process each sheet
            for (i in 0 until workbook.numberOfSheets) {
                val sheet = workbook.getSheetAt(i)
                val sheetName = sheet.sheetName
                val baseName = fileName.removeSuffix(".xls").removeSuffix(".XLS")
                val outputFile = File(csvDir, "${baseName}_${sheetName}.csv")

                var rowCount = 0
                FileWriter(outputFile).use { writer ->
                    sheet.forEach { row ->
                        val cells = mutableListOf<String>()
                        row.forEach { cell ->
                            val cellValue = when (cell.cellType) {
                                org.apache.poi.ss.usermodel.CellType.STRING -> cell.stringCellValue
                                org.apache.poi.ss.usermodel.CellType.NUMERIC -> {
                                    if (org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(cell)) {
                                        cell.dateCellValue.toString()
                                    } else {
                                        cell.numericCellValue.toString()
                                    }
                                }
                                org.apache.poi.ss.usermodel.CellType.BOOLEAN -> cell.booleanCellValue.toString()
                                org.apache.poi.ss.usermodel.CellType.FORMULA -> {
                                    try {
                                        cell.numericCellValue.toString()
                                    } catch (e: Exception) {
                                        try {
                                            cell.stringCellValue
                                        } catch (e: Exception) {
                                            ""
                                        }
                                    }
                                }
                                else -> ""
                            }
                            // Escape quotes and wrap in quotes if contains comma or newline
                            val escaped = cellValue.replace("\"", "\"\"")
                            cells.add(if (escaped.contains(",") || escaped.contains("\n")) "\"$escaped\"" else escaped)
                        }
                        writer.write(cells.joinToString(",") + "\n")
                        rowCount++
                    }
                }

                results.add("Sheet '$sheetName': ${outputFile.absolutePath} ($rowCount rows)")
            }

            workbook.close()

            buildString {
                appendLine("✅ Successfully exported XLS to CSV")
                appendLine("Original file: $fileName")
                appendLine("Sheets exported: ${results.size}")
                results.forEach { appendLine("  - $it") }
            }
        } catch (e: Exception) {
            "Failed to export XLS: ${e.message}"
        }
    }
}
