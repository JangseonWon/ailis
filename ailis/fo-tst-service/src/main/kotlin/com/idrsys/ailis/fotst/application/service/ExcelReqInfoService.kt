package com.idrsys.ailis.fotst.application.service

import com.idrsys.ailis.fotst.application.dto.query.ExcelReqInfoRowInfo
import com.idrsys.ailis.fotst.application.dto.request.excelReqInfo.ExcelReqInfoRegisterAllCommand
import com.idrsys.ailis.fotst.application.dto.request.excelReqInfo.ExcelReqInfoRegisterCommand
import com.idrsys.ailis.fotst.application.dto.request.excelReqInfo.ExcelReqInfoRevalidateCommand
import com.idrsys.ailis.fotst.application.dto.request.excelReqInfo.ExcelReqInfoSearchParam
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.RefItemSaveCommand
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.TstItemSaveCommand
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.TstRequestSaveCommand
import com.idrsys.ailis.fotst.application.dto.response.ExcelInfoResponse
import com.idrsys.ailis.fotst.application.dto.response.ExcelProcessSummary
import com.idrsys.ailis.fotst.application.dto.response.ExcelRegisterAllResponse
import com.idrsys.ailis.fotst.application.dto.response.ExcelReqInfoListResponse
import com.idrsys.ailis.fotst.application.dto.response.ExcelReqInfoRevalidateResponse
import com.idrsys.ailis.fotst.application.dto.response.ExcelReqInfoRowResponse
import com.idrsys.ailis.fotst.application.dto.response.TstRequestSaveResponse
import com.idrsys.ailis.fotst.application.required.external.BaseServicePort
import com.idrsys.ailis.fotst.application.required.external.SalesServicePort
import com.idrsys.ailis.fotst.application.required.repository.excelReqInfo.ExcelInfoRepository
import com.idrsys.ailis.fotst.application.required.repository.excelReqInfo.ExcelReqInfoCustomRepository
import com.idrsys.ailis.fotst.application.required.repository.excelReqInfo.ExcelReqInfoRepository
import com.idrsys.ailis.fotst.application.required.repository.reqNoMst.ReqNoMstRepository
import com.idrsys.ailis.fotst.application.required.repository.spcm.SpcmCustomRepository
import com.idrsys.ailis.fotst.application.usecase.ExcelReqInfoUseCase
import com.idrsys.ailis.fotst.application.usecase.LimsSendRuleUseCase
import com.idrsys.ailis.fotst.application.usecase.TstRequestUseCase
import com.idrsys.ailis.fotst.domain.model.ExcelReqInfo
import com.idrsys.ailis.fotst.shared.mapper.ExcelInfoMapper
import com.idrsys.ailis.fotst.shared.util.PatBdayParser
import com.idrsys.web.exception.UserDefinedException
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import io.r2dbc.postgresql.codec.Json
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.LocalDateTime

@Service
@Transactional(readOnly = true)
class ExcelReqInfoService(
    private val excelReqInfoCustomRepository: ExcelReqInfoCustomRepository,
    private val excelReqInfoRepository: ExcelReqInfoRepository,
    private val excelInfoMapper: ExcelInfoMapper,
    private val reqNoMstRepository: ReqNoMstRepository,
    private val salesServicePort: SalesServicePort,
    private val baseServicePort: BaseServicePort,
    private val tstRequestUseCase: TstRequestUseCase,
    private val excelInfoRepository: ExcelInfoRepository,
    private val spcmCustomRepository: SpcmCustomRepository,
    private val excelTransformService: ExcelTransformService,
    private val excelRowValidationService: ExcelRowValidationService,
    private val objectMapper: ObjectMapper,
    private val limsSendRuleUseCase: LimsSendRuleUseCase,
) : ExcelReqInfoUseCase {

    override suspend fun getExcelReqInfoPage(searchParam: ExcelReqInfoSearchParam, pageable: Pageable): Page<ExcelReqInfoListResponse> {
        return PageImpl(emptyList(), pageable, 0)
    }

    override fun getFilesByCustCd(custCd: String, reqCreateYn: Boolean?, fromDt: LocalDate?, toDt: LocalDate?): Flow<ExcelInfoResponse> {
        return excelReqInfoCustomRepository.findFilesByCustCd(custCd, reqCreateYn, fromDt, toDt)
            .map { excelInfoMapper.toResponse(it) }
    }

    override suspend fun getRowsByExcelInfoId(excelInfoId: String): List<ExcelReqInfoRowInfo> {
        return excelReqInfoCustomRepository.findRowsByExcelInfoId(excelInfoId)
    }

    @Transactional
    override suspend fun registerExcelRequest(
        command: ExcelReqInfoRegisterCommand,
        creator: String,
        frgnAcctYn: Boolean
    ): TstRequestSaveResponse {
        val custInfo = salesServicePort.getCustList(custCds = listOf(command.custCd))?.firstOrNull()
        val bzoffiCd = custInfo?.bzoffiCd
            ?: throw UserDefinedException("BZOFFI_CD_NOT_FOUND", "고객(${command.custCd})의 영업소코드를 찾을 수 없습니다.")

        val dept = baseServicePort.findDepartmentById(bzoffiCd)
            ?: throw UserDefinedException("DEPT_NOT_FOUND", "부서($bzoffiCd)를 찾을 수 없습니다.")
        val branchBcd = dept.branchBcd
            ?: throw UserDefinedException("BRANCH_BCD_NOT_FOUND", "부서($bzoffiCd)의 영업소 3자리 코드를 찾을 수 없습니다.")

        val tstReqDt = LocalDate.now()
        val tstReqNo = reqNoMstRepository.getNextTstReqNo(tstReqDt, branchBcd)

        val convertedTstItems = command.tstItems.map { item ->
            val custTstCd = item.tstCd
            val tstCdResponse = salesServicePort.getTstCdByCustTstCd(command.custCd, custTstCd)
            val internalTstCd = tstCdResponse?.tstCd
                ?: throw UserDefinedException("TST_CD_NOT_FOUND", "고객검사코드($custTstCd)에 매핑된 내부검사코드를 찾을 수 없습니다.")

            val spcmCd = spcmCustomRepository.findRepresentativeSpcmCdByTstCd(internalTstCd)

            TstItemSaveCommand(
                tstCd = internalTstCd,
                spcmCd = spcmCd,
                awbCom = command.awbCom,
                awbNo = command.awbNo,
                tstReqStatCd = if (!command.awbNo.isNullOrBlank()) "RQST_S" else null,
            )
        }

        // → 매핑 변환: command의 원본값을 내부코드로 변환
        val fieldInfos = salesServicePort.getExcelFields(command.custCd).toList()
        val payloadForMapping = mutableMapOf<String, Any?>(
            "patGenderCd" to command.patGenderCd,
            "patRrn1" to command.patRrn1,
            "hospChartNo" to command.hospChartNo,
            "mediSbjtNm" to command.mediSbjtNm,
            "drNm" to command.drNm,
            "sikRoom" to command.sikRoom,
        )
        if (command.refItems != null) {
            payloadForMapping["refItems"] = command.refItems.map { ref ->
                mutableMapOf("refCd" to ref.refCd, "refCont" to ref.refCont)
            }.toMutableList()
        }
        excelTransformService.applyMappings(payloadForMapping, fieldInfos)

        // 주민번호 뒷자리로 세기 판별 (patRrn1만 command에 있으므로, payload에서 patRrn2 추출)
        val mappedPatRrn2 = payloadForMapping["patRrn2"] as? String
        val patBday = parsePatBday(command.patBday, mappedPatRrn2)

        @Suppress("UNCHECKED_CAST")
        val mappedRefItems = payloadForMapping["refItems"] as? List<Map<String, String?>>

        val saveCommand = TstRequestSaveCommand(
            custCd = command.custCd,
            directAcctCd = command.directAcctCd,
            tstReqDt = tstReqDt,
            tstReqNo = tstReqNo,
            tstReqPathCd = "RITP_HPEX",
            tstReqDivCd = command.tstReqDivCd,
            tstReqStatCd = command.tstReqStatCd,
            patNm = command.patNm,
            patRrn1 = payloadForMapping["patRrn1"] as? String,
            patGenderCd = payloadForMapping["patGenderCd"] as? String,
            patBday = patBday,
            patAge = command.patAge,
            hospChartNo = payloadForMapping["hospChartNo"] as? String,
            memo = command.memo,
            reportLanCd = command.reportLanCd,
            mediSbjtNm = payloadForMapping["mediSbjtNm"] as? String,
            drNm = payloadForMapping["drNm"] as? String,
            sikRoom = payloadForMapping["sikRoom"] as? String,
            spcmTakeDt = command.spcmTakeDt,
            spcmStatCd = "SPCM_ST_S00",
            tstItems = convertedTstItems,
            refItems = mappedRefItems?.mapNotNull { ref ->
                val refCd = ref["refCd"] ?: return@mapNotNull null
                val refCont = ref["refCont"] ?: return@mapNotNull null
                RefItemSaveCommand(refCd = refCd, refCont = refCont)
            },
            hstCd = "HST_C",
            hstMemo = "엑셀의뢰등록"
        )

        if (frgnAcctYn) {
            limsSendRuleUseCase.validateAndThrow(saveCommand)
        }

        val result = tstRequestUseCase.saveTstRequest(saveCommand, creator)

        val excelInfo = excelInfoRepository.findById(command.excelInfoId)
            ?: throw IllegalArgumentException("ExcelInfo not found: ${command.excelInfoId}")
        excelInfo.markAsReqCreated(creator)
        excelInfoRepository.save(excelInfo)

        return result
    }

    @Transactional
    override suspend fun revalidateRows(
        command: ExcelReqInfoRevalidateCommand,
        updater: String,
        frgnAcctYn: Boolean
    ): ExcelReqInfoRevalidateResponse {
        // 1. 고객 설정 조회 - excelInfo에 저장된 custCd를 신뢰 (프론트가 보낸 값 사용 안 함)
        val excelInfo = excelInfoRepository.findById(command.excelInfoId)
            ?: throw IllegalArgumentException("ExcelInfo not found: ${command.excelInfoId}")
        val fieldInfos = salesServicePort.getExcelFields(excelInfo.custCd).toList()

        // 2. 행별 변환 (업로드 시점과 동일한 로직 재사용)
        val transformResults = command.rows.map { row ->
            row to excelTransformService.transform(ExcelRowData(row.rowNo, row.cells), fieldInfos)
        }

        // 3. 검사코드 매핑 + 생년월일 형식 + LIMS 필수값 후속 검증
        val validationResults = excelRowValidationService.finalizeValidation(
            excelInfo.custCd,
            transformResults.map { (row, result) ->
                ExcelRowValidationInput(row.rowNo, result.payload, result.procStatCd, result.errEntries)
            },
            frgnAcctYn
        )

        // 4. 결과 반영 및 저장
        var successCount = 0
        var failCount = 0
        val updatedRows = mutableListOf<ExcelReqInfoRowResponse>()

        for ((row, result) in transformResults) {
            val validated = validationResults.getValue(row.rowNo)
            val errMsg = validated.errEntries?.let { objectMapper.writeValueAsString(it) }
            if (validated.procStatCd == "VALID_OK") successCount++ else failCount++

            val excelReqInfo = excelReqInfoRepository.findById(row.excelReqInfoId)
                ?: throw IllegalArgumentException("ExcelReqInfo not found: ${row.excelReqInfoId}")
            excelReqInfo.updatePayloadAndStat(Json.of(result.payload), validated.procStatCd, errMsg, updater)
            excelReqInfoRepository.save(excelReqInfo)

            updatedRows.add(ExcelReqInfoRowResponse(row.excelReqInfoId, row.rowNo, validated.procStatCd, errMsg, result.payload))
        }

        return ExcelReqInfoRevalidateResponse(
            summary = ExcelProcessSummary(
                totalRowCount = command.rows.size,
                successRowCount = successCount,
                failRowCount = failCount
            ),
            rows = updatedRows
        )
    }

    /**
     * 엑셀 파일 전체 행 의뢰 일괄 등록 (해외 FO 저장 시)
     * - 전체 행 VALID_OK 확인 → 파일 등록 마킹 선점(중복 방지) → 행별 1의뢰를 의뢰대기(RQST_W)로 생성
     * - 전 과정이 한 트랜잭션: 중간 실패 시 의뢰/마킹/행 기록 전부 롤백
     */
    @Transactional
    override suspend fun registerAllExcelRequests(
        command: ExcelReqInfoRegisterAllCommand,
        directAcctCd: String,
        creator: String
    ): ExcelRegisterAllResponse {
        val excelInfo = excelInfoRepository.findById(command.excelInfoId)
            ?: throw UserDefinedException("EXCEL_INFO_NOT_FOUND", "엑셀 파일 정보를 찾을 수 없습니다: ${command.excelInfoId}")

        val rows = excelReqInfoCustomRepository.findRowsByExcelInfoId(command.excelInfoId)
        if (rows.isEmpty()) {
            throw UserDefinedException("EXCEL_ROWS_EMPTY", "등록할 행이 없습니다.")
        }
        val invalidCount = rows.count { it.procStatCd != "VALID_OK" }
        if (invalidCount > 0) {
            throw UserDefinedException("EXCEL_ROWS_INVALID", "검증 실패 행이 ${invalidCount}건 있어 등록할 수 없습니다.")
        }

        // 미등록 파일만 마킹 성공 — 동시/중복 요청은 여기서 차단, 이후 실패 시 트랜잭션 롤백으로 마킹도 원복
        if (!excelInfoRepository.markAsReqCreatedIfNot(command.excelInfoId, creator)) {
            throw UserDefinedException("EXCEL_ALREADY_REGISTERED", "이미 의뢰 등록된 파일입니다.")
        }

        val custInfo = salesServicePort.getCustList(custCds = listOf(excelInfo.custCd))?.firstOrNull()
        val bzoffiCd = custInfo?.bzoffiCd
            ?: throw UserDefinedException("BZOFFI_CD_NOT_FOUND", "고객(${excelInfo.custCd})의 영업소코드를 찾을 수 없습니다.")
        val dept = baseServicePort.findDepartmentById(bzoffiCd)
            ?: throw UserDefinedException("DEPT_NOT_FOUND", "부서($bzoffiCd)를 찾을 수 없습니다.")
        val branchBcd = dept.branchBcd
            ?: throw UserDefinedException("BRANCH_BCD_NOT_FOUND", "부서($bzoffiCd)의 영업소 3자리 코드를 찾을 수 없습니다.")

        // → 매핑 변환용 필드 정보 조회
        val fieldInfos = salesServicePort.getExcelFields(excelInfo.custCd).toList()

        val tstReqDt = LocalDate.now()

        for (row in rows) {
            val payload: MutableMap<String, Any?> = objectMapper.readValue(row.payload)

            // → 매핑 원본값 → 내부코드 변환 (업로드 시점에서는 검증만, 여기서 실제 변환)
            excelTransformService.applyMappings(payload, fieldInfos)

            @Suppress("UNCHECKED_CAST")
            val payloadTstItems = payload["tstItems"] as? List<Map<String, String?>> ?: emptyList()
            @Suppress("UNCHECKED_CAST")
            val payloadRefItems = payload["refItems"] as? List<Map<String, String?>> ?: emptyList()

            val patNm = payload["patNm"] as? String
                ?: throw UserDefinedException("PAT_NM_REQUIRED", "수진자명이 없습니다. (행 ${row.rowNo})")

            // 고객검사코드 → 내부검사코드 변환 + 대표검체 세팅 (registerExcelRequest와 동일 로직)
            val convertedTstItems = payloadTstItems.mapNotNull { it["tstCd"] }.map { custTstCd ->
                val internalTstCd = salesServicePort.getTstCdByCustTstCd(excelInfo.custCd, custTstCd)?.tstCd
                    ?: throw UserDefinedException("TST_CD_NOT_FOUND", "고객검사코드($custTstCd)에 매핑된 내부검사코드를 찾을 수 없습니다.")
                val rowAwbCom = payload["awbCom"] as? String
                val rowAwbNo = payload["awbNo"] as? String
                TstItemSaveCommand(
                    tstCd = internalTstCd,
                    spcmCd = spcmCustomRepository.findRepresentativeSpcmCdByTstCd(internalTstCd),
                    awbCom = rowAwbCom,
                    awbNo = rowAwbNo,
                    tstReqStatCd = if (!rowAwbNo.isNullOrBlank()) "RQST_S" else null,
                )
            }

            val tstReqNo = reqNoMstRepository.getNextTstReqNo(tstReqDt, branchBcd)

            val saveCommand = TstRequestSaveCommand(
                custCd = excelInfo.custCd,
                directAcctCd = directAcctCd,
                tstReqDt = tstReqDt,
                tstReqNo = tstReqNo,
                tstReqPathCd = "RITP_HPEX",
                tstReqDivCd = command.tstReqDivCd,
                tstReqStatCd = "RQST_W", // 의뢰대기로 즉시 등록 — AWB/Carrier 입력·확정은 의뢰 목록에서 진행
                patNm = patNm,
                patRrn1 = payload["patRrn1"] as? String,
                patGenderCd = payload["patGenderCd"] as? String,
                patBday = parsePatBday(payload["patBday"] as? String, payload["patRrn2"] as? String),
                patAge = payload["patAge"]?.toString()?.toIntOrNull(),
                hospChartNo = payload["hospChartNo"] as? String,
                memo = payload["memo"] as? String,
                reportLanCd = command.reportLanCd,
                mediSbjtNm = payload["mediSbjtNm"] as? String,
                drNm = payload["drNm"] as? String,
                sikRoom = payload["sikRoom"] as? String,
                spcmTakeDt = (payload["spcmTakeDt"] as? String)?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
                spcmStatCd = "SPCM_ST_S00",
                tstItems = convertedTstItems,
                refItems = payloadRefItems.mapNotNull { ref ->
                    val refCd = ref["refCd"] ?: return@mapNotNull null
                    val refCont = ref["refCont"] ?: return@mapNotNull null
                    RefItemSaveCommand(refCd = refCd, refCont = refCont)
                },
                hstCd = "HST_C",
                hstMemo = "엑셀의뢰등록"
            )

            tstRequestUseCase.saveTstRequest(saveCommand, creator)

            // 채번된 의뢰번호를 행에 기록 (그리드 의뢰번호 컬럼 표시용)
            val rowEntity = excelReqInfoRepository.findById(row.excelReqInfoId)
                ?: throw UserDefinedException("EXCEL_ROW_NOT_FOUND", "엑셀 행을 찾을 수 없습니다: ${row.excelReqInfoId}")
            rowEntity.updateProcStat("VALID_OK", null, tstReqNo.toString(), creator)
            excelReqInfoRepository.save(rowEntity)
        }

        return ExcelRegisterAllResponse(registeredCount = rows.size)
    }

    /**
     * 생년월일 문자열을 LocalDate로 파싱 (실패 시 예외)
     * 실제 파싱 로직은 PatBdayParser로 위임 - ExcelRowValidationService의 사전 검증과 동일 로직 사용
     */
    private fun parsePatBday(raw: String?, patRrn2: String? = null): LocalDate? {
        if (raw.isNullOrBlank()) return null
        return PatBdayParser.tryParse(raw, patRrn2)
            ?: throw UserDefinedException("INVALID_PAT_BDAY", "생년월일 형식이 올바르지 않습니다: $raw")
    }
}
