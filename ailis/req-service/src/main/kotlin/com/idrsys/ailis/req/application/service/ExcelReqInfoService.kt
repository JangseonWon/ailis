package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.query.ExcelReqInfoRowInfo
import com.idrsys.ailis.req.application.dto.request.excelReqInfo.ExcelReqInfoRegisterCommand
import com.idrsys.ailis.req.application.dto.request.excelReqInfo.ExcelReqInfoRevalidateCommand
import com.idrsys.ailis.req.application.dto.request.excelReqInfo.ExcelReqInfoSearchParam
import com.idrsys.ailis.req.application.dto.request.tstRequest.RefItemSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstItemSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstRequestSaveCommand
import com.idrsys.ailis.req.application.dto.response.ExcelInfoResponse
import com.idrsys.ailis.req.application.dto.response.ExcelProcessSummary
import com.idrsys.ailis.req.application.dto.response.ExcelReqInfoListResponse
import com.idrsys.ailis.req.application.dto.response.ExcelReqInfoRevalidateResponse
import com.idrsys.ailis.req.application.dto.response.ExcelReqInfoRowResponse
import com.idrsys.ailis.req.application.dto.response.TstRequestSaveResponse
import com.idrsys.ailis.req.application.required.external.BaseServicePort
import com.idrsys.ailis.req.application.required.external.SalesServicePort
import com.idrsys.ailis.req.application.required.repository.excelReqInfo.ExcelInfoRepository
import com.idrsys.ailis.req.application.required.repository.excelReqInfo.ExcelReqInfoCustomRepository
import com.idrsys.ailis.req.application.required.repository.excelReqInfo.ExcelReqInfoRepository
import com.idrsys.ailis.req.application.required.repository.reqNoMst.ReqNoMstRepository
import com.idrsys.ailis.req.application.required.repository.spcm.SpcmCustomRepository
import com.idrsys.ailis.req.domain.enums.HstCd
import com.idrsys.ailis.req.application.usecase.ExcelReqInfoUseCase
import com.idrsys.ailis.req.application.usecase.TstRequestUseCase
import com.idrsys.ailis.req.shared.mapper.ExcelInfoMapper
import com.idrsys.ailis.req.shared.util.PatBdayParser
import com.idrsys.web.exception.UserDefinedException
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
import java.time.format.DateTimeFormatter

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
    private val excelRowValidationService: ExcelRowValidationService
) : ExcelReqInfoUseCase {
    override suspend fun getExcelReqInfoPage(searchParam: ExcelReqInfoSearchParam, pageable: Pageable): Page<ExcelReqInfoListResponse> {
        return PageImpl(emptyList(), pageable, 0)
    }

    override fun getFilesByCustCd(custCd: String): Flow<ExcelInfoResponse> {
        return excelReqInfoCustomRepository.findFilesByCustCd(custCd)
            .map { excelInfoMapper.toResponse(it) }
    }

    override suspend fun getRowsByExcelInfoId(excelInfoId: String): List<ExcelReqInfoRowInfo> {
        return excelReqInfoCustomRepository.findRowsByExcelInfoId(excelInfoId)
    }

    @Transactional
    override suspend fun registerExcelRequest(
        command: ExcelReqInfoRegisterCommand,
        creator: String
    ): TstRequestSaveResponse {
        // 1. 고객 정보에서 영업소코드 조회
        val custInfo = salesServicePort.getCustList(custCds = listOf(command.custCd))?.firstOrNull()
        val bzoffiCd = custInfo?.bzoffiCd
            ?: throw UserDefinedException("BZOFFI_CD_NOT_FOUND", "고객(${command.custCd})의 영업소코드를 찾을 수 없습니다.")

        // 2. 부서 정보에서 영업소 3자리 코드 조회
        val dept = baseServicePort.findDepartmentById(bzoffiCd)
            ?: throw UserDefinedException("DEPT_NOT_FOUND", "부서($bzoffiCd)를 찾을 수 없습니다.")
        val branchBcd = dept.branchBcd
            ?: throw UserDefinedException("BRANCH_BCD_NOT_FOUND", "부서($bzoffiCd)의 영업소 3자리 코드를 찾을 수 없습니다.")

        // 3. 의뢰번호 채번 (영업소별/일자별)
        val tstReqDt = command.tstReqDt ?: LocalDate.now()
        val tstReqNo = reqNoMstRepository.getNextTstReqNo(tstReqDt, branchBcd)

        // 4. 고객검사코드 → 내부검사코드 변환 및 대표검체코드 조회
        val convertedTstItems = command.tstItems.map { item ->
            // 고객검사코드 → 내부검사코드 변환
            val custTstCd = item.tstCd
            val tstCdResponse = salesServicePort.getTstCdByCustTstCd(command.custCd, custTstCd)
            val internalTstCd = tstCdResponse?.tstCd
                ?: throw UserDefinedException("TST_CD_NOT_FOUND", "고객검사코드($custTstCd)에 매핑된 내부검사코드를 찾을 수 없습니다.")

            // 검체코드: 전달받은 값 사용, 없으면 대표검체코드 조회
            val spcmCd = spcmCustomRepository.findRepresentativeSpcmCdByTstCd(internalTstCd)

            TstItemSaveCommand(
                tstCd = internalTstCd,
                spcmCd = spcmCd
            )
        }

        // 5. → 매핑 변환: command의 원본값을 내부코드로 변환
        val fieldInfos = salesServicePort.getExcelFields(command.custCd).toList()
        val payloadForMapping = mutableMapOf<String, Any?>(
            "patGenderCd" to command.patGenderCd,
            "patRrn1" to command.patRrn1,
            "patRrn2" to command.patRrn2,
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

        // 6. 생년월일 파싱 (다양한 형식 지원, 주민번호 뒷자리로 세기 판별)
        val mappedPatRrn2 = payloadForMapping["patRrn2"] as? String
        val patBday = parsePatBday(command.patBday, mappedPatRrn2 ?: command.patRrn2)

        @Suppress("UNCHECKED_CAST")
        val mappedRefItems = payloadForMapping["refItems"] as? List<Map<String, String?>>

        // 7. TstRequestSaveCommand 생성 (하드코딩 값 포함)
        val saveCommand = TstRequestSaveCommand(
            custCd = command.custCd,
            directAcctCd = command.directAcctCd,
            tstReqDt = tstReqDt,
            tstReqNo = tstReqNo,
            tstReqPathCd = "RITP_HPEX",       // 의뢰경로: 홈페이지엑셀
            tstReqDivCd = command.tstReqDivCd,
            tstReqStatCd = "RQST_S",           // 확정 상태
            patNm = command.patNm,
            patRrn1 = payloadForMapping["patRrn1"] as? String,
            patRrn2 = payloadForMapping["patRrn2"] as? String,
            patGenderCd = payloadForMapping["patGenderCd"] as? String,
            patBday = patBday,
            patAge = command.patAge,
            patEmail = command.patEmail,
            directAcctBar = command.directAcctBar,
            hospChartNo = payloadForMapping["hospChartNo"] as? String,
            memo = command.memo,
            reportLanCd = command.reportLanCd,
            mediSbjtNm = payloadForMapping["mediSbjtNm"] as? String,
            drNm = payloadForMapping["drNm"] as? String,
            sikRoom = payloadForMapping["sikRoom"] as? String,
            spcmTakeDt = parseSpcmTakeDt(command.spcmTakeDt),
            spcmStatCd = "SPCM_ST_S00",        // 검체상태: 정상
            tstItems = convertedTstItems,
            refItems = mappedRefItems?.mapNotNull { ref ->
                val refCd = ref["refCd"] ?: return@mapNotNull null
                val refCont = ref["refCont"] ?: return@mapNotNull null
                RefItemSaveCommand(refCd = refCd, refCont = refCont)
            },
            hstCd = HstCd.CREATE.code,
            hstMemo = "엑셀의뢰등록"
        )

        // 7. 의뢰 서비스 호출
        val result = tstRequestUseCase.saveTstRequest(saveCommand, creator)

        // 8. 엑셀 파일 정보 업데이트
        val excelInfo = excelInfoRepository.findById(command.excelInfoId)
            ?: throw IllegalArgumentException("ExcelInfo not found: ${command.excelInfoId}")
        excelInfo.markAsReqCreated(creator)
        excelInfoRepository.save(excelInfo)

        // 9. 엑셀 행에 채번된 의뢰번호 반영 (FO/BO 그리드가 같은 행을 읽으므로 여기서 한 번만 저장하면 됨)
        val excelReqInfo = excelReqInfoRepository.findById(command.excelReqInfoId)
            ?: throw IllegalArgumentException("ExcelReqInfo not found: ${command.excelReqInfoId}")
        excelReqInfo.updateProcStat(excelReqInfo.procStatCd, excelReqInfo.errMsg, result.tstReqNo.toString(), creator)
        excelReqInfoRepository.save(excelReqInfo)

        return result
    }

    @Transactional
    override suspend fun revalidateRows(
        command: ExcelReqInfoRevalidateCommand,
        updater: String
    ): ExcelReqInfoRevalidateResponse {
        // 1. 고객 설정 조회 - excelInfo에 저장된 custCd를 신뢰 (프론트가 보낸 값 사용 안 함)
        val excelInfo = excelInfoRepository.findById(command.excelInfoId)
            ?: throw IllegalArgumentException("ExcelInfo not found: ${command.excelInfoId}")
        val fieldInfos = salesServicePort.getExcelFields(excelInfo.custCd).toList()

        // 2. 행별 변환 (업로드 시점과 동일한 로직 재사용)
        val transformResults = command.rows.map { row ->
            row to excelTransformService.transform(ExcelRowData(row.rowNo, row.cells), fieldInfos)
        }

        // 3. 검사코드 매핑 + 생년월일 형식 등 후속 검증 (공용 서비스로 위임 - processUpload와 동일 로직 재사용)
        val validationResults = excelRowValidationService.finalizeValidation(
            excelInfo.custCd,
            transformResults.map { (row, result) ->
                ExcelRowValidationInput(row.rowNo, result.payload, result.procStatCd, result.errMsg)
            }
        )

        // 4. 결과 반영 및 저장
        var successCount = 0
        var failCount = 0
        val updatedRows = mutableListOf<ExcelReqInfoRowResponse>()

        for ((row, result) in transformResults) {
            val validated = validationResults.getValue(row.rowNo)
            if (validated.procStatCd == "VALID_OK") successCount++ else failCount++

            val excelReqInfo = excelReqInfoRepository.findById(row.excelReqInfoId)
                ?: throw IllegalArgumentException("ExcelReqInfo not found: ${row.excelReqInfoId}")
            excelReqInfo.updatePayloadAndStat(Json.of(result.payload), validated.procStatCd, validated.errMsg, updater)
            excelReqInfoRepository.save(excelReqInfo)

            updatedRows.add(ExcelReqInfoRowResponse(row.excelReqInfoId, row.rowNo, validated.procStatCd, validated.errMsg, result.payload))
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
     * 검체채취일시 문자열을 LocalDate로 파싱
     * 지원 형식: YYYYMMDD, YYYY-MM-DD, YYYY-MM-DDTHH:mm:ss (앞 10자만 사용)
     */
    private fun parseSpcmTakeDt(raw: String?): LocalDate? {
        if (raw.isNullOrBlank()) return null
        val trimmed = raw.trim()
        // YYYYMMDD (8자리 숫자)
        if (trimmed.length == 8 && trimmed.all { it.isDigit() }) {
            return runCatching { LocalDate.parse(trimmed, DateTimeFormatter.BASIC_ISO_DATE) }.getOrNull()
        }
        // ISO DateTime or YYYY-MM-DD → 앞 10자리 사용
        return runCatching { LocalDate.parse(trimmed.take(10)) }.getOrNull()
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
