package com.idrsys.ailis.req.application.required.repository.excelReqInfo

import com.idrsys.ailis.req.domain.model.ExcelInfo

interface ExcelInfoRepository {
    suspend fun save(excelInfo: ExcelInfo): ExcelInfo
    suspend fun findById(id: String): ExcelInfo?
    suspend fun deleteById(id: String)
}
