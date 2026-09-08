package com.idrsys.ailis.req.application.required.repository.excelReqInfo

import com.idrsys.ailis.req.domain.model.ExcelReqInfo
import kotlinx.coroutines.flow.Flow

interface ExcelReqInfoRepository {
    suspend fun save(excelReqInfo: ExcelReqInfo): ExcelReqInfo
    suspend fun saveAll(excelReqInfos: List<ExcelReqInfo>): Flow<ExcelReqInfo>
    suspend fun findById(id: String): ExcelReqInfo?
    suspend fun deleteById(id: String)
    suspend fun deleteByExcelInfoId(excelInfoId: String): Int
}
