package com.idrsys.reactive.excel

/**
 * Excel file metadata for content type and filename
 */
data class ExcelMetadata(
    val filename: String,
    val contentType: String = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
) {
    val filenameWithExtension: String
        get() = if (filename.endsWith(".xlsx")) filename else "$filename.xlsx"
}
