package com.idrsys.ailis.fotst.application.required.repository.tstResult

import com.idrsys.ailis.fotst.application.dto.query.FileNmPatternRecord
import com.idrsys.ailis.fotst.application.dto.query.TstResultCsvItem
import com.idrsys.ailis.fotst.application.dto.query.TstResultListInfo
import com.idrsys.ailis.fotst.application.dto.query.TstResultMasterItem
import com.idrsys.ailis.fotst.application.dto.query.TstResultPatientDetail
import com.idrsys.ailis.fotst.application.dto.query.TstResultSubRstItem
import com.idrsys.ailis.fotst.application.dto.query.TstResultTstItemOption
import com.idrsys.ailis.fotst.application.dto.request.tstResult.TstResultSearchParam
import org.springframework.data.domain.Pageable
import java.time.LocalDate

interface TstResultCustomRepository {
    suspend fun count(param: TstResultSearchParam): Long
    suspend fun findList(param: TstResultSearchParam, pageable: Pageable): List<TstResultListInfo>
    suspend fun findPatientDetail(tstReqDt: LocalDate, tstReqNo: Long): TstResultPatientDetail?
    suspend fun findMasterItems(tstReqDt: LocalDate, tstReqNo: Long): List<TstResultMasterItem>
    suspend fun findSubResults(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): List<TstResultSubRstItem>
    suspend fun findAllForCsv(param: TstResultSearchParam): List<TstResultCsvItem>
    suspend fun findTstItemOptions(param: TstResultSearchParam): List<TstResultTstItemOption>
    suspend fun findFileNmPatternByCustCd(custCd: String): FileNmPatternRecord?
}
