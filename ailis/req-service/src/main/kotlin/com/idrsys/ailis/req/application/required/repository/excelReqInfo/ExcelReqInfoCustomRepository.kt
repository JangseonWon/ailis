package com.idrsys.ailis.req.application.required.repository.excelReqInfo

import com.idrsys.ailis.req.application.dto.query.ExcelReqInfoRowInfo
import com.idrsys.ailis.req.domain.model.ExcelInfo
import kotlinx.coroutines.flow.Flow

interface ExcelReqInfoCustomRepository {
    /**
     * 엑셀 업로드 건 ID로 엑셀 행별 처리 상태 조회
     */
    suspend fun findRowsByExcelInfoId(excelInfoId: String): List<ExcelReqInfoRowInfo>

    fun findFilesByCustCd(custCd: String): Flow<ExcelInfo>
}
