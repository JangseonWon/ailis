package com.idrsys.ailis.exgateway.application.service

import com.idrsys.ailis.exgateway.application.dto.inner.*
import com.idrsys.ailis.exgateway.application.dto.request.LimsResultTextCommand
import com.idrsys.ailis.exgateway.application.dto.request.LimsStatusChangeCommand
import com.idrsys.ailis.exgateway.application.dto.request.LimsTatChangeCommand
import com.idrsys.ailis.exgateway.application.dto.response.LimsFileInfo
import com.idrsys.ailis.exgateway.application.dto.response.LimsReportResponse
import com.idrsys.ailis.exgateway.application.dto.response.LimsStatusResponse
import com.idrsys.ailis.exgateway.application.dto.response.LimsSubResult
import com.idrsys.ailis.exgateway.application.required.external.BaseServicePort
import com.idrsys.ailis.exgateway.application.required.external.GcgnServicePort
import com.idrsys.ailis.exgateway.application.required.external.ReqServicePort
import com.idrsys.ailis.exgateway.application.usecase.LimsReportUseCase
import com.idrsys.ailis.exgateway.infrastructure.config.LimsProperties
import com.idrsys.ailis.exgateway.shared.exception.LimsBlockedException
import com.idrsys.ailis.exgateway.shared.exception.NotFoundException
import com.idrsys.ailis.exgateway.shared.util.TstReqDtNoParser
import com.idrsys.ailis.exgateway.shared.util.PdfImageConverter
import com.idrsys.reactive.upload.Base64DecodedFilePart
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import org.springframework.http.codec.multipart.FilePart
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

private const val FINAL_STATUS = "RQST_F"
private const val LIMS_UPDATER = "LIMS"
private val TRANSMITTABLE_STATUSES = setOf("RQST_S", "RQST_A", "RQST_R")

private val logger = io.github.oshai.kotlinlogging.KotlinLogging.logger {}

@Service
class LimsReportService(
    private val reqServicePort: ReqServicePort,
    private val baseServicePort: BaseServicePort,
    private val gcgnServicePort: GcgnServicePort,
    private val limsProperties: LimsProperties
) : LimsReportUseCase {

    /** 결과전송 / TAT 변경 / 상태변경 가능 여부 검증: RQST_S/A/R 인 경우만 허용 */
    private suspend fun checkTransmittable(tstReqDtNo: String, tstCd: String) {
        if (limsProperties.migrationMode) return
        val (tstReqDt, tstReqNo) = TstReqDtNoParser.parse(tstReqDtNo)
        val info = reqServicePort.getTstItemStatus(tstReqDt, tstReqNo, tstCd)
        if (info?.tstReqStatCd !in TRANSMITTABLE_STATUSES)
            throw LimsBlockedException("전송/변경 가능한 상태가 아닙니다. (현재: ${info?.tstReqStatCd})")
    }

    /** 결과조회 가능 여부 검증: RQST_F일 때만 허용 */
    private suspend fun checkFinalStatus(tstReqDtNo: String, tstCd: String) {
        if (limsProperties.migrationMode) return
        val (tstReqDt, tstReqNo) = TstReqDtNoParser.parse(tstReqDtNo)
        val info = reqServicePort.getTstItemStatus(tstReqDt, tstReqNo, tstCd)
        if (info?.tstReqStatCd != FINAL_STATUS)
            throw LimsBlockedException("검사완료(RQST_F) 상태에서만 조회 가능합니다.")
    }

    override suspend fun uploadFile(
        tstReqDtNo: String,
        tstCd: String,
        filePart: FilePart,
        fileTypeCd: String,
        pageNo: Int?,
        totalPageCount: Int?,
        transmissionId: String,
        updater: String
    ) {
        if (limsProperties.bypassMode) {
            logger.warn { "[LIMS bypass] uploadFile skip: $tstReqDtNo/$tstCd fileType=$fileTypeCd" }
            return
        }
        checkTransmittable(tstReqDtNo, tstCd)
        val (tstReqDt, tstReqNo) = TstReqDtNoParser.parse(tstReqDtNo)
        val effectiveUpdater = updater.ifBlank { LIMS_UPDATER }

        val existingReport = reqServicePort.getLimsReport(tstReqDt, tstReqNo, tstCd)

        val pathParams = if (pageNo != null && totalPageCount != null) {
            mapOf("pageNo" to pageNo.toString(), "totalPageCount" to totalPageCount.toString())
        } else null

        if (existingReport != null && existingReport.transmissionId == transmissionId) {
            // 동일 transmissionId → 기존 파일 그룹에 파일 추가
            val fileInfo = baseServicePort.uploadFileToStorage(fileTypeCd, filePart, pathParams)
            val atchGrupId = baseServicePort.createOrAddToFileGroup(
                existingReport.atchGrupId, fileInfo, fileTypeCd, effectiveUpdater
            )
            reqServicePort.patchLimsReportAttachment(
                tstReqDt, tstReqNo, tstCd,
                LimsReportAttachmentPatchCommand(atchGrupId = atchGrupId, updater = effectiveUpdater)
            )
        } else if (existingReport != null) {
            // 다른 transmissionId → 신규 전송: hst 스냅샷 + delete + insert
            val fileInfo = baseServicePort.uploadFileToStorage(fileTypeCd, filePart, pathParams)
            val newAtchGrupId = baseServicePort.createOrAddToFileGroup(
                null, fileInfo, fileTypeCd, effectiveUpdater
            )
            reqServicePort.replaceLimsReport(
                tstReqDt, tstReqNo, tstCd,
                LimsReportReplaceCommand(
                    transmissionId = transmissionId,
                    atchGrupId = newAtchGrupId,
                    updater = effectiveUpdater
                )
            )
        } else {
            // report 미존재 → upsert (타이밍 이슈로 다른 호출이 먼저 생성한 데이터 보존)
            val fileInfo = baseServicePort.uploadFileToStorage(fileTypeCd, filePart, pathParams)
            val newAtchGrupId = baseServicePort.createOrAddToFileGroup(
                null, fileInfo, fileTypeCd, effectiveUpdater
            )
            reqServicePort.upsertLimsReport(
                LimsReportUpsertCommand(
                    tstReqDt = tstReqDt,
                    tstReqNo = tstReqNo,
                    tstCd = tstCd,
                    transmissionId = transmissionId,
                    atchGrupId = newAtchGrupId,
                    updater = effectiveUpdater
                )
            )
        }
    }

    override suspend fun saveResultText(
        tstReqDtNo: String,
        tstCd: String,
        command: LimsResultTextCommand,
        updater: String
    ) {
        if (limsProperties.bypassMode) {
            logger.warn { "[LIMS bypass] saveResultText skip: $tstReqDtNo/$tstCd" }
            return
        }
        checkTransmittable(tstReqDtNo, tstCd)
        val (tstReqDt, tstReqNo) = TstReqDtNoParser.parse(tstReqDtNo)

        reqServicePort.upsertLimsReport(
            LimsReportUpsertCommand(
                tstReqDt = tstReqDt,
                tstReqNo = tstReqNo,
                tstCd = tstCd,
                rstShort = command.rstShort,
                rstTxt = command.rstTxt,
                updater = updater.ifBlank { LIMS_UPDATER },
                subResults = command.subResults?.map {
                    TstSubRstItemCommand(
                        tstSubCd = it.tstSubCd,
                        tstRst = it.tstRst
                    )
                },
                urls = command.urls,
                geneResults = command.geneResults?.map { GeneRstItemCommand(rstData = it.rstData) }
            )
        )
    }

    override suspend fun changeStatus(
        tstReqDtNo: String,
        tstCd: String,
        command: LimsStatusChangeCommand,
        updater: String
    ) {
        if (limsProperties.bypassMode) {
            logger.warn { "[LIMS bypass] changeStatus skip: $tstReqDtNo/$tstCd status=${command.statusCd}" }
            return
        }
        checkTransmittable(tstReqDtNo, tstCd)
        val (tstReqDt, tstReqNo) = TstReqDtNoParser.parse(tstReqDtNo)

        val effectiveUpdater = updater.ifBlank { LIMS_UPDATER }

        reqServicePort.updateTstItemStatus(
            tstReqDt,
            tstReqNo,
            tstCd,
            LimsStatusUpdateCommand(
                statusCd = command.statusCd,
                updater = effectiveUpdater
            )
        )

        reqServicePort.upsertLimsReport(
            LimsReportUpsertCommand(
                tstReqDt = tstReqDt,
                tstReqNo = tstReqNo,
                tstCd = tstCd,
                limsRcvDtime = LocalDateTime.now(),
                updater = effectiveUpdater
            )
        )

       /* 재단 의뢰 연동된 항목일지라도,  마이그레이션 진행중이어서 검증 단계 제거 20260507
       if (command.statusCd == FINAL_STATUS) {
            sendGenomeApis(tstReqDtNo, tstCd, tstReqDt, tstReqNo, effectiveUpdater)
        }*/
    }

    /**
     * 최종 상태(RQST_F) 전환 시 GCLabs Genome 연동 API 두 건을 순차 호출.
     * 오류 발생 시 상태 변경을 롤백하지 않고 로그만 기록 (fire-and-forget).
     */
    private suspend fun sendGenomeApis(
        tstReqDtNo: String,
        tstCd: String,
        tstReqDt: LocalDate,
        tstReqNo: Long,
        @Suppress("unused") updater: String
    ) {
        val custTstReqNoResponse = try {
            reqServicePort.getCustTstReqNo(tstReqDt, tstReqNo, tstCd)
        } catch (e: Exception) {
            logger.error(e) { "GCLabs Genome API 데이터 조회 실패 [$tstReqDtNo/$tstCd]" }
            return
        }
        if (custTstReqNoResponse == null) {
            logger.warn { "[$tstReqDtNo/$tstCd] 의뢰번호가 없습니다. Genome API 전송 스킵." }
            return
        }
        val custTstReqNo = custTstReqNoResponse.custTstReqNo
            ?: run { logger.warn { "[$tstReqDtNo/$tstCd] 의뢰번호가 없습니다. Genome API 전송 스킵." }; return }
        val custTstCd = custTstReqNoResponse.custTstCd
            ?: run { logger.warn { "[$tstReqDtNo/$tstCd] 거래처 검사코드가 없습니다. Genome API 전송 스킵." }; return }
        val custCd = custTstReqNoResponse.custCd ?: ""

        val report = reqServicePort.getLimsReport(tstReqDt, tstReqNo, tstCd)

        val allFiles = report?.atchGrupId
            ?.let { baseServicePort.getFilesByGroupId(it) }
            ?: emptyList()

        fun effectiveExt(info: BaseAttachedFileInfo): String? =
            info.fileExtension?.lowercase()?.takeIf { it.isNotBlank() }
                ?: info.orgFileName.substringAfterLast('.', "").lowercase().takeIf { it.isNotBlank() }

        fun normalizeCode(code: String): String = if (code.startsWith("L0")) code.removePrefix("L0") else code

        val normalizedCustTstCd = normalizeCode(custTstCd)
        val normalizedCustCd = normalizeCode(custCd)

        fun seqFromFileName(orgFileName: String): Int {
            val name = orgFileName.substringBeforeLast('.')
            return name.reversed().takeWhile { it.isDigit() }.reversed().toIntOrNull() ?: Int.MAX_VALUE
        }

        fun buildFileName(seq: Int, ext: String): String =
            "$custTstReqNo$normalizedCustTstCd${seq.toString().padStart(2, '0')}$normalizedCustCd.$ext"

        val imageExtensions = setOf("jpg", "jpeg", "png")
        val pdfFiles = allFiles.filter { effectiveExt(it) == "pdf" }
        val imageFiles = allFiles.filter { effectiveExt(it) in imageExtensions }
        val inputdate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
        val linkRstList = reqServicePort.getTstLinkRstList(tstReqDt, tstReqNo, tstCd)

        // 1) GenomeResult (검사결과 입력)
        try {
            val resultFileData = pdfFiles.mapNotNull { fileInfo ->
                try {
                    val (_, bytes) = baseServicePort.downloadFile(fileInfo.attachedFileId)
                    val ext = effectiveExt(fileInfo) ?: "pdf"
                    GcgnFileData(
                        filename = buildFileName(1, ext),
                        filedata = Base64.getEncoder().encodeToString(bytes)
                    )
                } catch (e: Exception) {
                    logger.warn(e) { "GenomeResult 파일 다운로드 실패: ${fileInfo.attachedFileId}" }
                    null
                }
            }
            val ngsFiles = linkRstList?.mapIndexed { idx, link ->
                GcgnNgsFileData(
                    seqno = (idx + 1).toString(),
                    gubun = link.fileExt?.uppercase() ?: "",
                    filename = listOfNotNull(link.fileNm, link.fileExt).joinToString("."),
                    filepath = link.url
                )
            }
            val labsExtensions = reqServicePort.getLabsExtensions(tstReqDt, tstReqNo, tstCd, custTstCd, custCd)
            val extensions = labsExtensions.map { ext ->
                GcgnExtensionData(
                    code = ext.refCd,
                    name = ext.refNm,
                    value = ext.refCont
                )
            }
            gcgnServicePort.submitGenomeResult(
                GcgnGenomeResultCommand(
                    reqno = custTstReqNo,
                    itemcd = custTstCd,
                    textresult = report?.rstTxt,
                    ctextresult = report?.rstShort,
                    inputdate = inputdate,
                    inputid = "Interface",
                    files = resultFileData,
                    ngsfiles = ngsFiles ?: emptyList(),
                    extensions = extensions,
                )
            )
        } catch (e: Exception) {
            logger.error(e) { "GenomeResult 전송 실패 (custTstReqNo=$custTstReqNo, custTstCd=$custTstCd)" }
        }

        // 2) GenomeFileResult (파일결과 입력) ─ 파일 링크가 있을 때만 호출
        if (!linkRstList.isNullOrEmpty()) {
            try {
                gcgnServicePort.submitGenomeFileResult(
                    GcgnGenomeFileResultCommand(
                        reqno = custTstReqNo,
                        itemcd = custTstCd,
                        fileItems = linkRstList.mapIndexed { idx, link ->
                            GcgnFileResultItemData(
                                seqno = (idx + 1).toString(),
                                gubun = link.fileExt?.uppercase() ?: "",
                                filename = listOfNotNull(link.fileNm, link.fileExt).joinToString("."),
                                filepath = link.url
                            )
                        }
                    )
                )
            } catch (e: Exception) {
                logger.error(e) { "GenomeFileResult 전송 실패 (custTstReqNo=$custTstReqNo, custTstCd=$custTstCd)" }
            }
        }

        // 3) GenomeImageResult (결과이미지 입력) ─ 이미지 파일이 있을 때만 호출
        if (imageFiles.isNotEmpty()) {
            try {
                val pageImages = imageFiles.filter { it.fileType != "LIMS_MERGED_IMAGE" }
                    .sortedBy { seqFromFileName(it.orgFileName) }
                val mergedImages = imageFiles.filter { it.fileType == "LIMS_MERGED_IMAGE" }

                val imageFileData = (pageImages.mapIndexed { idx, it -> Pair(idx + 1, it) } +
                    mergedImages.map { Pair(99, it) })
                    .mapNotNull { (seq, fileInfo) ->
                        try {
                            val (_, bytes) = baseServicePort.downloadFile(fileInfo.attachedFileId)
                            val ext = effectiveExt(fileInfo) ?: "jpg"
                            GcgnFileData(
                                filename = buildFileName(seq, ext),
                                filedata = Base64.getEncoder().encodeToString(bytes)
                            )
                        } catch (e: Exception) {
                            logger.warn(e) { "GenomeImageResult 파일 다운로드 실패: ${fileInfo.attachedFileId}" }
                            null
                        }
                    }
                if (imageFileData.isNotEmpty()) {
                    gcgnServicePort.submitGenomeImageResult(
                        GcgnGenomeImageResultCommand(
                            reqno = custTstReqNo,
                            itemcd = custTstCd,
                            files = imageFileData
                        )
                    )
                }
            } catch (e: Exception) {
                logger.error(e) { "GenomeImageResult 전송 실패 (custTstReqNo=$custTstReqNo, custTstCd=$custTstCd)" }
            }
        }
    }
    override suspend fun changeTat(
        tstReqDtNo: String,
        tstCd: String,
        command: LimsTatChangeCommand,
        updater: String
    ) {
        if (limsProperties.bypassMode) {
            logger.warn { "[LIMS bypass] changeTat skip: $tstReqDtNo/$tstCd" }
            return
        }
        val (tstReqDt, tstReqNo) = TstReqDtNoParser.parse(tstReqDtNo)

        reqServicePort.updateTstItemTat(
            tstReqDt,
            tstReqNo,
            tstCd,
            LimsTatUpdateCommand(
                tat = command.tat,
                updater = updater.ifBlank { LIMS_UPDATER }
            )
        )
    }

    override suspend fun resetReport(tstReqDtNo: String, tstCd: String, updater: String) {
        checkTransmittable(tstReqDtNo, tstCd)
        val (tstReqDt, tstReqNo) = TstReqDtNoParser.parse(tstReqDtNo)
        val existing = reqServicePort.getLimsReport(tstReqDt, tstReqNo, tstCd) ?: return
        existing.atchGrupId?.let { grupId ->
            baseServicePort.getFilesByGroupId(grupId)
                .forEach { baseServicePort.deleteFile(it.attachedFileId, updater.ifBlank { LIMS_UPDATER }) }
        }
        reqServicePort.deleteLimsReport(tstReqDt, tstReqNo, tstCd)
    }

    override suspend fun getReport(tstReqDtNo: String, tstCd: String): LimsReportResponse? {
        if (limsProperties.bypassMode) {
            logger.warn { "[LIMS bypass] getReport skip: $tstReqDtNo/$tstCd" }
            val (tstReqDt, tstReqNo) = TstReqDtNoParser.parse(tstReqDtNo)
            return LimsReportResponse(
                tstReportId = "BYPASS",
                tstReqDt = tstReqDt,
                tstReqNo = tstReqNo,
                tstCd = tstCd,
                memo = null,
                limsRcvDtime = null,
                rstShort = null,
                rstTxt = null,
                files = emptyList(),
                statusCd = "RQST_S",
                deliveryYn = false,
                creator = "BYPASS",
                createDtime = LocalDateTime.now(),
                updater = "BYPASS",
                updateDtime = LocalDateTime.now(),
                subResults = null
            )
        }
        checkFinalStatus(tstReqDtNo, tstCd)
        val (tstReqDt, tstReqNo) = TstReqDtNoParser.parse(tstReqDtNo)
        val inner = reqServicePort.getLimsReport(tstReqDt, tstReqNo, tstCd) ?: return null

        return coroutineScope {
            val filesDeferred = async {
                inner.atchGrupId?.let { baseServicePort.getFilesByGroupId(it) } ?: emptyList()
            }
            val statusDeferred = async {
                reqServicePort.getTstItemStatus(tstReqDt, tstReqNo, tstCd)
            }

            val files = filesDeferred.await()
            val statusCd = statusDeferred.await()?.tstReqStatCd

            LimsReportResponse(
                tstReportId = inner.tstReportId,
                tstReqDt = inner.tstReqDt,
                tstReqNo = inner.tstReqNo,
                tstCd = inner.tstCd,
                memo = inner.memo,
                limsRcvDtime = inner.limsRcvDtime,
                rstShort = inner.rstShort,
                rstTxt = inner.rstTxt,
                files = files.map {
                    LimsFileInfo(
                        fileName = it.orgFileName,
                        url = "/api/lims/files/${it.attachedFileId}/download"
                    )
                },
                statusCd = statusCd,
                deliveryYn = inner.deliveryYn,
                creator = inner.creator,
                createDtime = inner.createDtime,
                updater = inner.updater,
                updateDtime = inner.updateDtime,
                subResults = inner.subResults?.map { LimsSubResult(tstSubCd = it.tstSubCd, tstRst = it.tstRst) }
            )
        }
    }

    override suspend fun downloadFile(attachedFileId: String): Pair<String, ByteArray> =
        baseServicePort.downloadFile(attachedFileId)

    override suspend fun resendGenomeApis(tstReqDtNo: String, tstCd: String, updater: String) {
        val (tstReqDt, tstReqNo) = TstReqDtNoParser.parse(tstReqDtNo)
        sendGenomeApis(tstReqDtNo, tstCd, tstReqDt, tstReqNo, updater.ifBlank { LIMS_UPDATER })
    }

    override suspend fun publishReport(
        tstReqDtNo: String,
        tstCd: String,
        pdfBytes: ByteArray,
        command: LimsResultTextCommand,
        updater: String
    ) {
        if (limsProperties.bypassMode) {
            logger.warn { "[LIMS bypass] publishReport skip: $tstReqDtNo/$tstCd" }
            return
        }
        checkTransmittable(tstReqDtNo, tstCd)
        val (tstReqDt, tstReqNo) = TstReqDtNoParser.parse(tstReqDtNo)
        val effectiveUpdater = updater.ifBlank { LIMS_UPDATER }

        // 1. PDF → 이미지 변환
        val conversion = PdfImageConverter.convert(pdfBytes)
        logger.info { "[publish] $tstReqDtNo/$tstCd PDF 변환 완료: ${conversion.pageCount}페이지" }

        // 2. 파일 업로드 + 그룹 생성 (순차 — 같은 grupId에 누적)
        var grupId: String? = null

        // 2-1. PDF
        val pdfFilePart = Base64DecodedFilePart.fromBytes(pdfBytes, "${tstReqDtNo}_${tstCd}.pdf")
        val pdfInfo = baseServicePort.uploadFileToStorage("LIMS_PDF", pdfFilePart)
        grupId = baseServicePort.createOrAddToFileGroup(grupId, pdfInfo, "LIMS_PDF", effectiveUpdater)

        // 2-2. 낱장이미지
        conversion.pageImages.forEachIndexed { index, imgBytes ->
            val pageNo = index + 1
            val imgFilePart = Base64DecodedFilePart.fromBytes(imgBytes, "${tstReqDtNo}_${tstCd}_${pageNo}.jpg")
            val pathParams = mapOf("pageNo" to pageNo.toString(), "totalPageCount" to conversion.pageCount.toString())
            val imgInfo = baseServicePort.uploadFileToStorage("LIMS_PAGE_IMAGE", imgFilePart, pathParams)
            grupId = baseServicePort.createOrAddToFileGroup(grupId, imgInfo, "LIMS_PAGE_IMAGE", effectiveUpdater)
        }

        // 2-3. 통이미지
        val mergedFilePart = Base64DecodedFilePart.fromBytes(conversion.mergedImage, "${tstReqDtNo}_${tstCd}_merged.jpg")
        val mergedInfo = baseServicePort.uploadFileToStorage("LIMS_MERGED_IMAGE", mergedFilePart)
        grupId = baseServicePort.createOrAddToFileGroup(grupId, mergedInfo, "LIMS_MERGED_IMAGE", effectiveUpdater)

        logger.info { "[publish] $tstReqDtNo/$tstCd 파일 업로드 완료: grupId=$grupId" }

        // 3. 기존 report가 있으면 replace (hst 스냅샷 + 이전 파일 그룹 보존), 없으면 upsert
        val existingReport = reqServicePort.getLimsReport(tstReqDt, tstReqNo, tstCd)
        val finalGrupId = grupId!!
        if (existingReport != null) {
            reqServicePort.replaceLimsReport(
                tstReqDt, tstReqNo, tstCd,
                LimsReportReplaceCommand(
                    transmissionId = "",
                    atchGrupId = finalGrupId,
                    updater = effectiveUpdater
                )
            )
            // replace 후 결과텍스트 + subResults 업데이트 (replace는 atchGrupId만 교체)
            reqServicePort.upsertLimsReport(
                LimsReportUpsertCommand(
                    tstReqDt = tstReqDt,
                    tstReqNo = tstReqNo,
                    tstCd = tstCd,
                    rstShort = command.rstShort,
                    rstTxt = command.rstTxt,
                    updater = effectiveUpdater,
                    subResults = command.subResults?.map {
                        TstSubRstItemCommand(tstSubCd = it.tstSubCd, tstRst = it.tstRst)
                    },
                    urls = command.urls,
                    geneResults = command.geneResults?.map { GeneRstItemCommand(rstData = it.rstData) }
                )
            )
        } else {
            reqServicePort.upsertLimsReport(
                LimsReportUpsertCommand(
                    tstReqDt = tstReqDt,
                    tstReqNo = tstReqNo,
                    tstCd = tstCd,
                    atchGrupId = grupId,
                    rstShort = command.rstShort,
                    rstTxt = command.rstTxt,
                    updater = effectiveUpdater,
                    subResults = command.subResults?.map {
                        TstSubRstItemCommand(tstSubCd = it.tstSubCd, tstRst = it.tstRst)
                    },
                    urls = command.urls,
                    geneResults = command.geneResults?.map { GeneRstItemCommand(rstData = it.rstData) }
                )
            )
        }

        logger.info { "[publish] $tstReqDtNo/$tstCd 발행 완료" }
    }

    override suspend fun getStatus(tstReqDtNo: String, tstCd: String): LimsStatusResponse {
        if (limsProperties.bypassMode) {
            logger.warn { "[LIMS bypass] getStatus skip: $tstReqDtNo/$tstCd" }
            return LimsStatusResponse(tstReqStatCd = "RQST_S", closingCd = null)
        }
        if (limsProperties.migrationMode) {
            return LimsStatusResponse(tstReqStatCd = "RQST_S", closingCd = null)
        }
        val (tstReqDt, tstReqNo) = TstReqDtNoParser.parse(tstReqDtNo)
        val info = reqServicePort.getTstItemStatus(tstReqDt, tstReqNo, tstCd)
            ?: throw NotFoundException("[$tstReqDtNo/$tstCd] 검사항목이 존재하지 않습니다.")
        return LimsStatusResponse(
            tstReqStatCd = info.tstReqStatCd,
            closingCd = info.closingCd
        )
    }
}
