package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.query.TstReportInfo
import com.idrsys.ailis.req.application.dto.query.TstSubRstInfo
import com.idrsys.ailis.req.application.dto.response.TstSubRstItemResponse
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportAttachmentPatchCommand
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportReplaceCommand
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportResultTextPatchCommand
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportUpsertCommand
import com.idrsys.ailis.req.application.dto.response.TstReportResponse
import com.idrsys.ailis.req.application.required.repository.geneTmplTst.GeneTmplTstCustomRepository
import com.idrsys.ailis.req.application.required.repository.geneTstRst.GeneTstRstRepository
import com.idrsys.ailis.req.application.required.repository.tstLinkRst.TstLinkRstRepository
import com.idrsys.ailis.req.application.required.repository.tstReport.TstReportInnerRepository
import com.idrsys.ailis.req.application.required.repository.tstReport.TstSubRstInnerRepository
import com.idrsys.ailis.req.application.usecase.TstReportInnerUseCase
import com.idrsys.ailis.req.domain.model.GeneTstRst
import com.idrsys.web.exception.UserDefinedException
import org.springframework.stereotype.Service
import java.util.UUID
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.LocalDateTime

@Service
@Transactional(readOnly = false)
class TstReportInnerService(
    private val tstReportInnerRepository: TstReportInnerRepository,
    private val tstSubRstInnerRepository: TstSubRstInnerRepository,
    private val tstLinkRstRepository: TstLinkRstRepository,
    private val geneTstRstRepository: GeneTstRstRepository,
    private val geneTmplTstCustomRepository: GeneTmplTstCustomRepository
) : TstReportInnerUseCase {

    @Transactional(readOnly = true)
    override suspend fun getReport(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): TstReportResponse? {
        val info = tstReportInnerRepository.findByKey(tstReqDt, tstReqNo, tstCd) ?: return null
        val subResults = tstSubRstInnerRepository.findAllByKey(tstReqDt, tstReqNo, tstCd)
        return info.toResponse(subResults)
    }

    override suspend fun upsertReport(command: TstReportUpsertCommand): TstReportResponse {
        val report = tstReportInnerRepository.upsert(command)
        command.subResults?.let { items ->
            if (items.isNotEmpty()) {
                val (genomeItems, normalItems) = items.partition { it.tstSubCd.startsWith("GENOME") }
                val validNormalItems = if (normalItems.isNotEmpty()) {
                    val invalidSubCds = tstSubRstInnerRepository.findInvalidSubCds(
                        tstCd = command.tstCd,
                        tstSubCds = normalItems.map { it.tstSubCd }
                    )
                    normalItems.filter { it.tstSubCd !in invalidSubCds }
                } else {
                    emptyList()
                }
                val validItems = genomeItems + validNormalItems
                if (validItems.isNotEmpty()) {
                    tstSubRstInnerRepository.upsertAll(
                        tstReqDt = command.tstReqDt,
                        tstReqNo = command.tstReqNo,
                        tstCd = command.tstCd,
                        items = validItems,
                        updater = command.updater
                    )
                }
            }
        }
        command.urls?.let { urls ->
            if (urls.isNotEmpty()) {
                val now = LocalDateTime.now()
                tstLinkRstRepository.deleteAllByKey(command.tstReqDt, command.tstReqNo, command.tstCd)
                urls.forEach { url ->
                    tstLinkRstRepository.upsert(
                        tstLinkRstId = UUID.randomUUID().toString(),
                        tstReqDt = command.tstReqDt,
                        tstReqNo = command.tstReqNo,
                        tstCd = command.tstCd,
                        url = url,
                        fileNm = null,
                        fileExt = null,
                        fileSize = null,
                        creator = command.updater,
                        now = now
                    )
                }
            }
        }
        command.geneResults?.let { geneResults ->
            if (geneResults.isNotEmpty()) {
                val tmplCd = geneTmplTstCustomRepository.findTmplCdByTstCd(command.tstCd)
                    ?: throw UserDefinedException("GENE_NOT_SUPPORTED", "해당 유전자변이가 등록된 검사 아이템이 아닙니다. 확인부탁드립니다.")
                val now = LocalDateTime.now()
                geneTstRstRepository.deleteAllByKey(command.tstReqDt, command.tstReqNo, command.tstCd)
                geneTstRstRepository.saveAll(
                    geneResults.mapIndexed { index, item ->
                        GeneTstRst(
                            tstReqDt = command.tstReqDt,
                            tstReqNo = command.tstReqNo,
                            tstCd = command.tstCd,
                            tmplCd = tmplCd,
                            rowSeq = (index + 1).toShort(),
                            rstData = item.rstData,
                            creator = command.updater,
                            createDtime = now,
                            updater = command.updater,
                            updateDtime = now
                        )
                    }
                )
            }
        }
        return report.toResponse(emptyList())
    }

    override suspend fun replaceReport(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        command: TstReportReplaceCommand
    ): TstReportResponse {
        return tstReportInnerRepository.replace(tstReqDt, tstReqNo, tstCd, command).toResponse(emptyList())
    }

    override suspend fun patchAttachment(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        command: TstReportAttachmentPatchCommand
    ) {
        val updated = tstReportInnerRepository.patchAttachment(tstReqDt, tstReqNo, tstCd, command)
        if (updated == 0) throw UserDefinedException("NOT_FOUND", "TstReport not found: $tstReqDt/$tstReqNo/$tstCd")
    }

    override suspend fun patchResultText(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        command: TstReportResultTextPatchCommand
    ) {
        val updated = tstReportInnerRepository.patchResultText(tstReqDt, tstReqNo, tstCd, command)
        if (updated == 0) throw UserDefinedException("NOT_FOUND", "TstReport not found: $tstReqDt/$tstReqNo/$tstCd")
    }

    override suspend fun deleteReport(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String) {
        tstReportInnerRepository.deleteWithHistory(tstReqDt, tstReqNo, tstCd)
    }
}

private fun TstReportInfo.toResponse(subResults: List<TstSubRstInfo>) =
    TstReportResponse(
        tstReportId = tstReportId,
        tstReqDt = tstReqDt,
        tstReqNo = tstReqNo,
        tstCd = tstCd,
        transmissionId = transmissionId,
        memo = memo,
        limsRcvDtime = limsRcvDtime,
        rstShort = rstShort,
        rstTxt = rstTxt,
        atchGrupId = atchGrupId,
        rstUrl = rstUrl,
        deliveryYn = deliveryYn,
        deliveryCd = deliveryCd,
        deliveryDtime = deliveryDtime,
        deliverer = deliverer,
        creator = creator,
        createDtime = createDtime,
        updater = updater,
        updateDtime = updateDtime,
        subResults = subResults.map { TstSubRstItemResponse(tstSubCd = it.tstSubCd, tstRst = it.tstRst) }
            .takeIf { it.isNotEmpty() }
    )
