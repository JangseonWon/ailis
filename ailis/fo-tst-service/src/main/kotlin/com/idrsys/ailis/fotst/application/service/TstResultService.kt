package com.idrsys.ailis.fotst.application.service

import com.idrsys.ailis.fotst.application.dto.request.tstResult.TstResultSearchParam
import com.idrsys.ailis.fotst.application.dto.response.FileNmPatternResponse
import com.idrsys.ailis.fotst.application.dto.response.TstResultCsvResponse
import com.idrsys.ailis.fotst.application.dto.response.TstResultDetailResponse
import com.idrsys.ailis.fotst.application.dto.response.TstResultListResponse
import com.idrsys.ailis.fotst.application.dto.response.TstResultMasterResponse
import com.idrsys.ailis.fotst.application.dto.response.TstResultSubRstResponse
import com.idrsys.ailis.fotst.application.dto.response.TstResultTstItemOptionResponse
import com.idrsys.ailis.fotst.application.required.external.SalesServicePort
import com.idrsys.ailis.fotst.application.required.repository.tstResult.TstResultCustomRepository
import com.idrsys.ailis.fotst.application.usecase.TstResultUseCase
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
@Transactional(readOnly = true)
class TstResultService(
    private val tstResultCustomRepository: TstResultCustomRepository,
    private val salesServicePort: SalesServicePort,
) : TstResultUseCase {

    override suspend fun getResultPage(param: TstResultSearchParam, pageable: Pageable): Page<TstResultListResponse> {
        val total = tstResultCustomRepository.count(param)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        val items = tstResultCustomRepository.findList(param, pageable)
        val responses = items.map {
            TstResultListResponse(
                tstReqDt = it.tstReqDt,
                tstReqNo = it.tstReqNo,
                patNm = it.patNm,
                patBday = it.patBday,
                patGenderCd = it.patGenderCd,
                hospChartNo = it.hospChartNo,
                mediSbjtNm = it.mediSbjtNm,
                tstReqStatCd = it.tstReqStatCd,
                deliveryYn = it.deliveryYn,
            )
        }
        return PageImpl(responses, pageable, total)
    }

    override suspend fun getDetail(tstReqDt: LocalDate, tstReqNo: Long): TstResultDetailResponse {
        val detail = tstResultCustomRepository.findPatientDetail(tstReqDt, tstReqNo)
            ?: throw IllegalArgumentException("TstResult not found: tstReqDt=$tstReqDt, tstReqNo=$tstReqNo")

        val custNm = salesServicePort.getCustList(custCds = listOf(detail.custCd))
            ?.firstOrNull { it.custCd == detail.custCd }
            ?.custNm

        return TstResultDetailResponse(
            tstReqDt = detail.tstReqDt,
            tstReqNo = detail.tstReqNo,
            patNm = detail.patNm,
            patBday = detail.patBday,
            hospChartNo = detail.hospChartNo,
            mediSbjtNm = detail.mediSbjtNm,
            drNm = detail.drNm,
            custCd = detail.custCd,
            custNm = custNm,
            midReportDtime = detail.midReportDtime,
            finalReportDtime = detail.finalReportDtime,
        )
    }

    override suspend fun getMasterItems(tstReqDt: LocalDate, tstReqNo: Long): List<TstResultMasterResponse> {
        val items = tstResultCustomRepository.findMasterItems(tstReqDt, tstReqNo)
        if (items.isEmpty()) return emptyList()

        val patientDetail = tstResultCustomRepository.findPatientDetail(tstReqDt, tstReqNo)
        val custCd = patientDetail?.custCd

        val custTstCdMap: Map<String, String> = if (!custCd.isNullOrBlank()) {
            val tstCds = items.map { it.tstCd }
            salesServicePort.getCustTstCdsByInternalCodes(custCd, tstCds)
                ?.mapNotNull { r -> r.tstCd?.let { it to r.custTstCd } }
                ?.toMap()
                ?: emptyMap()
        } else {
            emptyMap()
        }

        return items.map {
            TstResultMasterResponse(
                tstCd = it.tstCd,
                tstNm = it.tstNm,
                atchGrupId = it.atchGrupId,
                custTstCd = custTstCdMap[it.tstCd],
            )
        }
    }

    override suspend fun getSubResults(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): List<TstResultSubRstResponse> {
        return tstResultCustomRepository.findSubResults(tstReqDt, tstReqNo, tstCd).map {
            TstResultSubRstResponse(
                tstSubCd = it.tstSubCd,
                tstRst = it.tstRst,
                beforeTstYn = it.beforeTstYn,
                beforeTstDt = it.beforeTstDt,
                beforeTstRst = it.beforeTstRst,
            )
        }
    }

    override suspend fun getCsvData(param: TstResultSearchParam): List<TstResultCsvResponse> {
        val items = tstResultCustomRepository.findAllForCsv(param)
        if (items.isEmpty()) return emptyList()

        val custCdGroups = items.groupBy { it.custCd ?: "" }
        val mappingTable = mutableMapOf<Pair<String, String>, String?>()

        for ((custCd, groupItems) in custCdGroups) {
            if (custCd.isBlank()) continue
            val tstCds = groupItems.map { it.tstCd }.distinct()
            salesServicePort.getCustTstCdsByInternalCodes(custCd, tstCds)
                ?.forEach { r -> r.tstCd?.let { mappingTable[custCd to it] = r.custTstCd } }
        }

        return items.map {
            val custTstCd = mappingTable[it.custCd.orEmpty() to it.tstCd] ?: it.tstCd
            TstResultCsvResponse(
                tstReqDt = it.tstReqDt,
                hospChartNo = it.hospChartNo,
                memo = it.memo,
                patNm = it.patNm,
                tstCd = custTstCd,
                tstNm = it.tstNm,
                tstRst = it.tstRst,
                tstFileCd = it.tstCd,
            )
        }
    }

    override suspend fun getTstItemOptions(param: TstResultSearchParam): List<TstResultTstItemOptionResponse> {
        val items = tstResultCustomRepository.findTstItemOptions(param)
        if (items.isEmpty()) return emptyList()

        val custCd = param.directAcctCd
        val custTstCdMap: Map<String, String?> = if (!custCd.isNullOrBlank()) {
            val tstCds = items.map { it.tstCd }
            salesServicePort.getCustTstCdsByInternalCodes(custCd, tstCds)
                ?.mapNotNull { r -> r.tstCd?.let { it to r.custTstCd } }
                ?.toMap()
                ?: emptyMap()
        } else {
            emptyMap()
        }

        return items.map {
            TstResultTstItemOptionResponse(
                tstCd = it.tstCd,
                custTstCd = custTstCdMap[it.tstCd],
                tstNm = it.tstNm,
            )
        }
    }

    override suspend fun getFileNmPattern(custCd: String): FileNmPatternResponse {
        val record = tstResultCustomRepository.findFileNmPatternByCustCd(custCd)
        return FileNmPatternResponse(
            pattern = record?.pattern ?: "{tstReqDtFormatted}_{reqNo}.{ext}",
            singleZipPattern = record?.singleZipPattern ?: "{hospChartNo}_{tstReqDtFormatted}_{tstCd}",
            batchZipPattern = record?.batchZipPattern ?: "{startDt}_{endDt}",
        )
    }
}
