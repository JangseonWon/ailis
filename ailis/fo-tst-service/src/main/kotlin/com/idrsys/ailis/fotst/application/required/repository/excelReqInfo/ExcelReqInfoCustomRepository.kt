package com.idrsys.ailis.fotst.application.required.repository.excelReqInfo

import com.idrsys.ailis.fotst.application.dto.query.ExcelReqInfoRowInfo
import com.idrsys.ailis.fotst.domain.model.ExcelInfo
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface ExcelReqInfoCustomRepository {
    suspend fun findRowsByExcelInfoId(excelInfoId: String): List<ExcelReqInfoRowInfo>
    fun findFilesByCustCd(custCd: String, reqCreateYn: Boolean?, fromDt: LocalDate?, toDt: LocalDate?): Flow<ExcelInfo>
}
