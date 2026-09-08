package com.idrsys.ailis.req.application.dto.response

data class ExcelInfoDeleteResponse(
    val deletedCount: Int,
    val skippedCount: Int,
    val skippedItems: List<SkippedItem>
)

data class SkippedItem(
    val excelInfoId: String,
    val reason: String
)
