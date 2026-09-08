package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.request.excelInfo.ExcelInfoDeleteCommand
import com.idrsys.ailis.req.application.dto.request.excelInfo.ExcelInfoSearchParam
import com.idrsys.ailis.req.application.dto.request.excelInfo.ExcelProcessUploadCommand
import com.idrsys.ailis.req.application.dto.response.ExcelInfoDeleteResponse
import com.idrsys.ailis.req.application.dto.response.ExcelInfoListResponse
import com.idrsys.ailis.req.application.dto.response.ExcelProcessSummary
import com.idrsys.ailis.req.application.dto.response.ExcelProcessUploadResponse
import com.idrsys.ailis.req.application.dto.response.ExcelReqInfoRowResponse
import com.idrsys.ailis.req.application.dto.response.SkippedItem
import com.idrsys.ailis.req.application.dto.response.TransformResult
import com.idrsys.ailis.req.application.required.external.BaseServicePort
import com.idrsys.ailis.req.application.required.external.SalesServicePort
import com.idrsys.ailis.req.application.required.repository.excelReqInfo.ExcelInfoRepository
import com.idrsys.ailis.req.application.required.repository.excelReqInfo.ExcelReqInfoRepository
import com.idrsys.ailis.req.application.usecase.ExcelInfoUseCase
import com.idrsys.ailis.req.domain.model.ExcelInfo
import com.idrsys.ailis.req.domain.model.ExcelReqInfo
import com.idrsys.web.exception.UserDefinedException
import io.r2dbc.postgresql.codec.Json
import kotlinx.coroutines.flow.toList
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.LocalDateTime

@Service
@Transactional(readOnly = true)
class ExcelInfoService(
    private val excelInfoRepository: ExcelInfoRepository,
    private val excelReqInfoRepository: ExcelReqInfoRepository,
    private val salesServiceClient: SalesServicePort,
    private val baseServiceClient: BaseServicePort,
    private val excelParseService: ExcelParseService,
    private val excelTransformService: ExcelTransformService,
    private val excelRowValidationService: ExcelRowValidationService
) : ExcelInfoUseCase {

    private val log = LoggerFactory.getLogger(javaClass)

    override suspend fun getExcelInfoPage(searchParam: ExcelInfoSearchParam, pageable: Pageable): Page<ExcelInfoListResponse> {
        return PageImpl(emptyList(), pageable, 0)
    }

    @Transactional
    override suspend fun processUpload(
        command: ExcelProcessUploadCommand,
        userId: String
    ): ExcelProcessUploadResponse {
        val now = LocalDateTime.now()

        // 1. 고객 설정 조회 (sales-service)
        val config = salesServiceClient.getInterfaceConfig(command.custCd)
        val fieldInfos = salesServiceClient.getExcelFields(command.custCd).toList()

        // 2. 첨부파일 정보 조회 (base-service)
        val files = baseServiceClient.getAttachedFilesByGroupId(command.atchFileGrupId)
        val fileInfo = files?.firstOrNull()
            ?: throw UserDefinedException("EXC001", "첨부파일을 찾을 수 없습니다.")

        // 3. 파일 다운로드 (base-service)
        val fileBytes = baseServiceClient.downloadFile(fileInfo.attachedFileId!!)

        // 4. 엑셀 파싱 (POI - Dispatchers.IO)
        val excelRows = excelParseService.parseExcel(
            fileBytes,
            fileInfo.fileExtension ?: "xlsx",
            config.headerInclYn,
            config.skipRowCnt
        )

        // 5. ExcelInfo 먼저 저장 → excelInfoId 확보
        val excelInfo = ExcelInfo(
            custCd = command.custCd,
            reqCreateYn = false,
            uploadFileNm = fileInfo.orgFileName,
            uploadFilePath = fileInfo.filePath,
            saveFileNm = fileInfo.fileName,
            uploadDtime = now,
            uploadUserId = userId,
            fileExt = fileInfo.fileExtension ?: "",
            fileSize = fileInfo.fileSize.toInt(),
            atchFileGrupId = command.atchFileGrupId,
            creator = userId,
            createDtime = now,
            updater = userId,
            updateDtime = now
        )
        val savedExcelInfo = excelInfoRepository.save(excelInfo)
        val excelInfoId = savedExcelInfo.excelInfoId!!

        // 6. 행별 변환
        val transformResults = excelRows.map { row ->
            row to excelTransformService.transform(row, fieldInfos)
        }

        // 7. 검사코드 매핑 + 생년월일 형식 등 후속 검증 (공용 서비스로 위임 - revalidateRows와 동일 로직 재사용)
        val validationResults = excelRowValidationService.finalizeValidation(
            command.custCd,
            transformResults.map { (row, result) ->
                ExcelRowValidationInput(row.rowNo, result.payload, result.procStatCd, result.errMsg)
            }
        )

        // 8. ExcelReqInfo 생성 (검증 결과 반영)
        var successCount = 0
        var failCount = 0

        val reqInfos = transformResults.map { (row, result) ->
            val validated = validationResults.getValue(row.rowNo)
            if (validated.procStatCd == "VALID_OK") successCount++ else failCount++

            ExcelReqInfo(
                excelInfoId = excelInfoId,
                tstReqDt = LocalDate.now(),
                rowNo = row.rowNo,
                procStatCd = validated.procStatCd,
                errMsg = validated.errMsg,
                tstReqNo = null,
                payload = Json.of(result.payload),  // String → Json 변환
                creator = userId,
                createDtime = now,
                updater = userId,
                updateDtime = now
            )
        }

        // 9. ExcelReqInfo 배치 저장
        val savedReqInfos = excelReqInfoRepository.saveAll(reqInfos).toList()

        // 10. Response 반환
        return ExcelProcessUploadResponse(
            excelInfoId = excelInfoId,
            summary = ExcelProcessSummary(
                totalRowCount = excelRows.size,
                successRowCount = successCount,
                failRowCount = failCount
            ),
            rows = savedReqInfos.map { info ->
                ExcelReqInfoRowResponse(
                    excelReqInfoId = info.excelReqInfoId!!,
                    rowNo = info.rowNo,
                    procStatCd = info.procStatCd,
                    errMsg = info.errMsg,
                    payload = info.getPayloadAsString()
                )
            }
        )
    }

    @Transactional
    override suspend fun deleteExcelInfos(command: ExcelInfoDeleteCommand): ExcelInfoDeleteResponse {
        val deletedIds = mutableListOf<String>()
        val skippedItems = mutableListOf<SkippedItem>()
        val fileGroupIdsToDelete = mutableListOf<String>()

        // 1. 삭제/스킵 대상 분류
        for (excelInfoId in command.excelInfoIds) {
            val excelInfo = excelInfoRepository.findById(excelInfoId) ?: continue

            if (excelInfo.reqCreateYn) {
                skippedItems.add(SkippedItem(excelInfo.uploadFileNm,  "이미 의뢰등록된 파일입니다."))
            } else {
                deletedIds.add(excelInfoId)
                excelInfo.atchFileGrupId?.let { fileGroupIdsToDelete.add(it) }
            }
        }

        // 2. DB 데이터 삭제 (A 트랜잭션)
        for (excelInfoId in deletedIds) {
            excelReqInfoRepository.deleteByExcelInfoId(excelInfoId)
            excelInfoRepository.deleteById(excelInfoId)
        }

        // 3. 물리 파일 삭제 (B 트랜잭션 - 외부 호출)
        // A 트랜잭션이 성공적으로 커밋된 후에 실행됨
        // 여기서 에러 발생해도 롤백되지 않음 (계획대로)
        for (groupId in fileGroupIdsToDelete) {
            try {
                baseServiceClient.logicallyDeleteAttachedFileGroup(groupId)
            } catch (e: Exception) {
                log.warn("첨부 파일 그룹($groupId) 논리적 삭제 실패: ${e.message}", e)
            }
        }

        return ExcelInfoDeleteResponse(
            deletedCount = deletedIds.size,
            skippedCount = skippedItems.size,
            skippedItems = skippedItems
        )
    }
}
