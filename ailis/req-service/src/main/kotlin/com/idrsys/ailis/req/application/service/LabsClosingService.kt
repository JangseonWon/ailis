package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.query.LabsClosingDetailInfo
import com.idrsys.ailis.req.application.dto.query.LabsClosingSummaryInfo
import com.idrsys.ailis.req.application.dto.request.labsClosing.LabsClosingSearchParam
import com.idrsys.ailis.req.application.dto.request.labsClosing.LabsSyncCommand
import com.idrsys.ailis.req.application.dto.response.LabsClosingResponse
import com.idrsys.ailis.req.application.required.external.LabsExternalApiPort
import com.idrsys.ailis.req.application.required.repository.labsClosing.LabsClosingCustomRepository
import com.idrsys.ailis.req.application.usecase.LabsClosingUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import java.time.format.DateTimeFormatter

@Service
class LabsClosingService(
    private val labsClosingCustomRepository: LabsClosingCustomRepository,
    private val labsExternalApiPort: LabsExternalApiPort,
) : LabsClosingUseCase {

    override suspend fun getSummaryPage(
        searchParam: LabsClosingSearchParam,
        pageable: Pageable,
    ): Page<LabsClosingResponse.Summary> {
        val list = labsClosingCustomRepository.findSummaryList(searchParam, pageable)
        val total = labsClosingCustomRepository.countSummary(searchParam)
        return PageImpl(list.map { it.toSummaryResponse() }, pageable, total)
    }

    override suspend fun getDetailPage(
        searchParam: LabsClosingSearchParam,
        pageable: Pageable,
    ): Page<LabsClosingResponse.Detail> {
        val list = labsClosingCustomRepository.findDetailList(searchParam, pageable)
        val total = labsClosingCustomRepository.countDetail(searchParam)
        return PageImpl(list.map { it.toDetailResponse() }, pageable, total)
    }

    override suspend fun getSummaryExcelList(
        searchParam: LabsClosingSearchParam,
    ): List<LabsClosingResponse.SummaryExcel> {
        val list = labsClosingCustomRepository.findSummaryList(searchParam, Pageable.unpaged())
        return list.map { it.toSummaryExcelResponse() }
    }

    override suspend fun getDetailExcelList(
        searchParam: LabsClosingSearchParam,
    ): List<LabsClosingResponse.DetailExcel> {
        val list = labsClosingCustomRepository.findDetailList(searchParam, Pageable.unpaged())
        return list.map { it.toDetailExcelResponse() }
    }

    override fun syncLabsFlow(command: LabsSyncCommand): Flow<LabsClosingResponse.SyncProgress> = flow {
        val dtFormatter = DateTimeFormatter.BASIC_ISO_DATE
        val items = labsExternalApiPort.fetchRequestData(
            command.startDt.format(dtFormatter),
            command.endDt.format(dtFormatter)
        )
        val total = items.size
        emit(LabsClosingResponse.SyncProgress(current = 0, total = total, done = false))

        if (total == 0) {
            emit(LabsClosingResponse.SyncProgress(current = 0, total = 0, done = true, syncCount = 0))
            return@flow
        }

        var syncCount = 0
        for (item in items) {
            labsClosingCustomRepository.updateLabsDataSingle(item)
            syncCount++
            emit(LabsClosingResponse.SyncProgress(
                current = syncCount,
                total = total,
                done = syncCount == total,
                syncCount = if (syncCount == total) syncCount else null,
            ))
        }
    }

    private fun LabsClosingSummaryInfo.toSummaryResponse() = LabsClosingResponse.Summary(
        tstReqDt = tstReqDt,
        labsReqAmt = labsReqAmt,
        genomeAmt = genomeAmt,
        difExceptCancel = difExceptCancel,
        difIncludeCancel = difIncludeCancel,
    )

    private fun LabsClosingSummaryInfo.toSummaryExcelResponse() = LabsClosingResponse.SummaryExcel(
        tstReqDt = tstReqDt,
        labsReqAmt = labsReqAmt,
        genomeAmt = genomeAmt,
        difExceptCancel = difExceptCancel,
        difIncludeCancel = difIncludeCancel,
    )

    private fun LabsClosingDetailInfo.toDetailResponse() = LabsClosingResponse.Detail(
        reqStgId = apiReqStgId,
        labsReqNo = custTstReqNo,
        labsTstCd = custTstCd,
        labsAmt = labsPrice,
        labsCanYn = if (reqCanYn == true) "Y" else "N",
        genomeCustTstReqNo = formatGenomeReqNo(tstReqDt.format(DateTimeFormatter.BASIC_ISO_DATE), tstReqNo),
        genomeTstCd = tstCd,
        genomeAmt = genomePrice,
        genomeCanYn = if (tstReqStatCd == "RQST_C") "Y" else "N",
        diffAmt = diffAmt,
    )

    private fun LabsClosingDetailInfo.toDetailExcelResponse() = LabsClosingResponse.DetailExcel(
        labsReqNo = custTstReqNo,
        labsTstCd = custTstCd,
        labsAmt = labsPrice,
        labsCanYn = if (reqCanYn == true) "Y" else "N",
        genomeCustTstReqNo = formatGenomeReqNo(tstReqDt.format(DateTimeFormatter.BASIC_ISO_DATE), tstReqNo),
        genomeTstCd = tstCd,
        genomeAmt = genomePrice,
        genomeCanYn = if (tstReqStatCd == "RQST_C") "Y" else "N",
        diffAmt = diffAmt,
    )

    private fun formatGenomeReqNo(tstReqDtStr: String, tstReqNo: Long): String {
        val noStr = tstReqNo.toString()
        return if (noStr.length > 4) {
            "$tstReqDtStr-${noStr.dropLast(4)}-${noStr.takeLast(4)}"
        } else {
            "$tstReqDtStr-$noStr"
        }
    }
}
