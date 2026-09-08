package com.idrsys.ailis.fotst.application.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.fotst.application.dto.request.excelInfo.ExcelInfoDeleteCommand
import com.idrsys.ailis.fotst.application.dto.request.excelInfo.ExcelInfoSearchParam
import com.idrsys.ailis.fotst.application.dto.request.excelInfo.ExcelProcessUploadCommand
import com.idrsys.ailis.fotst.application.dto.response.ExcelInfoDeleteResponse
import com.idrsys.ailis.fotst.application.dto.response.ExcelInfoListResponse
import com.idrsys.ailis.fotst.application.dto.response.ExcelProcessSummary
import com.idrsys.ailis.fotst.application.dto.response.ExcelProcessUploadResponse
import com.idrsys.ailis.fotst.application.dto.response.ExcelReqInfoRowResponse
import com.idrsys.ailis.fotst.application.dto.response.SkippedItem
import com.idrsys.ailis.fotst.application.required.external.BaseServicePort
import com.idrsys.ailis.fotst.application.required.external.SalesServicePort
import com.idrsys.ailis.fotst.application.required.repository.excelReqInfo.ExcelInfoRepository
import com.idrsys.ailis.fotst.application.required.repository.excelReqInfo.ExcelReqInfoRepository
import com.idrsys.ailis.fotst.application.usecase.ExcelInfoUseCase
import com.idrsys.ailis.fotst.domain.model.ExcelInfo
import com.idrsys.ailis.fotst.domain.model.ExcelReqInfo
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
    private val excelRowValidationService: ExcelRowValidationService,
    private val objectMapper: ObjectMapper
) : ExcelInfoUseCase {

    private val log = LoggerFactory.getLogger(javaClass)

    override suspend fun getExcelInfoPage(searchParam: ExcelInfoSearchParam, pageable: Pageable): Page<ExcelInfoListResponse> {
        return PageImpl(emptyList(), pageable, 0)
    }

    @Transactional
    override suspend fun processUpload(
        command: ExcelProcessUploadCommand,
        userId: String,
        frgnAcctYn: Boolean
    ): ExcelProcessUploadResponse {
        val now = LocalDateTime.now()

        val config = salesServiceClient.getInterfaceConfig(command.custCd)
        val fieldInfos = salesServiceClient.getExcelFields(command.custCd).toList()

        val files = baseServiceClient.getAttachedFilesByGroupId(command.atchFileGrupId)
        val fileInfo = files?.firstOrNull()
            ?: throw UserDefinedException("EXC001", "첨부파일을 찾을 수 없습니다.")

        val fileBytes = baseServiceClient.downloadFile(fileInfo.attachedFileId!!)

        val excelRows = excelParseService.parseExcel(
            fileBytes,
            fileInfo.fileExtension ?: "xlsx",
            config.headerInclYn,
            config.skipRowCnt
        )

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

        val transformResults = excelRows.map { row ->
            row to excelTransformService.transform(row, fieldInfos)
        }

        // 검사코드 매핑 + 생년월일 형식 등 후속 검증 (공용 서비스로 위임 - revalidateRows와 동일 로직 재사용)
        val validationResults = excelRowValidationService.finalizeValidation(
            command.custCd,
            transformResults.map { (row, result) ->
                ExcelRowValidationInput(row.rowNo, result.payload, result.procStatCd, result.errEntries)
            },
            frgnAcctYn
        )

        var successCount = 0
        var failCount = 0

        val reqInfos = transformResults.map { (row, result) ->
            val validated = validationResults.getValue(row.rowNo)
            val errMsg = validated.errEntries?.let { objectMapper.writeValueAsString(it) }

            if (validated.procStatCd == "VALID_OK") successCount++ else failCount++

            ExcelReqInfo(
                excelInfoId = excelInfoId,
                tstReqDt = LocalDate.now(),
                rowNo = row.rowNo,
                procStatCd = validated.procStatCd,
                errMsg = errMsg,
                tstReqNo = null,
                payload = Json.of(result.payload),
                creator = userId,
                createDtime = now,
                updater = userId,
                updateDtime = now
            )
        }

        val savedReqInfos = excelReqInfoRepository.saveAll(reqInfos).toList()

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

        for (excelInfoId in command.excelInfoIds) {
            val excelInfo = excelInfoRepository.findById(excelInfoId) ?: continue

            if (excelInfo.reqCreateYn) {
                skippedItems.add(SkippedItem(excelInfo.uploadFileNm, "이미 의뢰등록된 파일입니다."))
            } else {
                deletedIds.add(excelInfoId)
                excelInfo.atchFileGrupId?.let { fileGroupIdsToDelete.add(it) }
            }
        }

        for (excelInfoId in deletedIds) {
            excelReqInfoRepository.deleteByExcelInfoId(excelInfoId)
            excelInfoRepository.deleteById(excelInfoId)
        }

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

    override suspend fun downloadExcelFile(excelInfoId: String): Pair<ByteArray, String> {
        val excelInfo = excelInfoRepository.findById(excelInfoId)
            ?: throw UserDefinedException("EXC002", "엑셀 정보를 찾을 수 없습니다: $excelInfoId")

        val atchFileGrupId = excelInfo.atchFileGrupId
            ?: throw UserDefinedException("EXC003", "첨부파일 그룹 ID가 없습니다.")

        val files = baseServiceClient.getAttachedFilesByGroupId(atchFileGrupId)
        val fileInfo = files?.firstOrNull()
            ?: throw UserDefinedException("EXC004", "첨부파일을 찾을 수 없습니다.")

        val fileBytes = baseServiceClient.downloadFile(fileInfo.attachedFileId!!)
        return Pair(fileBytes, fileInfo.orgFileName)
    }
}
