package com.idrsys.ailis.fotst.application.usecase

import com.idrsys.ailis.fotst.application.dto.request.tstResult.TstResultSearchParam
import com.idrsys.ailis.fotst.application.dto.response.FileNmPatternResponse
import com.idrsys.ailis.fotst.application.dto.response.TstResultCsvResponse
import com.idrsys.ailis.fotst.application.dto.response.TstResultDetailResponse
import com.idrsys.ailis.fotst.application.dto.response.TstResultListResponse
import com.idrsys.ailis.fotst.application.dto.response.TstResultMasterResponse
import com.idrsys.ailis.fotst.application.dto.response.TstResultSubRstResponse
import com.idrsys.ailis.fotst.application.dto.response.TstResultTstItemOptionResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import java.time.LocalDate

interface TstResultUseCase {
    suspend fun getResultPage(param: TstResultSearchParam, pageable: Pageable): Page<TstResultListResponse>
    suspend fun getDetail(tstReqDt: LocalDate, tstReqNo: Long): TstResultDetailResponse
    suspend fun getMasterItems(tstReqDt: LocalDate, tstReqNo: Long): List<TstResultMasterResponse>
    suspend fun getSubResults(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): List<TstResultSubRstResponse>
    suspend fun getCsvData(param: TstResultSearchParam): List<TstResultCsvResponse>
    suspend fun getTstItemOptions(param: TstResultSearchParam): List<TstResultTstItemOptionResponse>
    suspend fun getFileNmPattern(custCd: String): FileNmPatternResponse
}
