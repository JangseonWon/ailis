package com.idrsys.ailis.fotst.application.required.repository.excelReqInfo

import com.idrsys.ailis.fotst.domain.model.ExcelReqInfo
import kotlinx.coroutines.flow.Flow

interface ExcelReqInfoRepository {
    suspend fun save(excelReqInfo: ExcelReqInfo): ExcelReqInfo
    suspend fun saveAll(excelReqInfos: List<ExcelReqInfo>): Flow<ExcelReqInfo>
    suspend fun findById(id: String): ExcelReqInfo?
    suspend fun deleteById(id: String)
    suspend fun deleteByExcelInfoId(excelInfoId: String): Int
}
