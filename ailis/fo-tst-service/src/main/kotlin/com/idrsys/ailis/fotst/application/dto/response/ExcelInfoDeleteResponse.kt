package com.idrsys.ailis.fotst.application.dto.response

data class ExcelInfoDeleteResponse(
    val deletedCount: Int,
    val skippedCount: Int,
    val skippedItems: List<SkippedItem>
)

data class SkippedItem(
    val excelInfoId: String,
    val reason: String
)
