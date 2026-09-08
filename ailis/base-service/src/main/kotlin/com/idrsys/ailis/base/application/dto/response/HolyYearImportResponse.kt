package com.idrsys.ailis.base.application.dto.response

data class HolyYearImportResponse(
    val applyYear: String,
    val totalFetched: Int,
    val insertedCount: Int,
    val updatedCount: Int
)
