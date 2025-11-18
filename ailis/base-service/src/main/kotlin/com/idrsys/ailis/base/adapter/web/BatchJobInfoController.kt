package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.application.dto.request.batchjob.BatchJobInfoCreateCommand
import com.idrsys.ailis.base.application.dto.request.batchjob.BatchJobInfoSearchParam
import com.idrsys.ailis.base.application.dto.request.batchjob.BatchJobInfoUpdateCommand
import com.idrsys.ailis.base.application.dto.request.batchjob.BatchRunResultSearchParam
import com.idrsys.ailis.base.application.dto.response.BatchJobInfoResponse
import com.idrsys.ailis.base.application.dto.response.BatchRunResultResponse
import com.idrsys.ailis.base.application.usecase.BatchJobInfoUseCase
import com.idrsys.ailis.base.shared.mapper.BatchJobInfoMapper
import com.idrsys.ailis.base.shared.vo.AuthenticationAdmin
import com.idrsys.reactive.excel.ReactiveExcelWriter
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.enums.ParameterIn
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springdoc.core.annotations.ParameterObject
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/batch-jobs")
@Tag(name = "BatchJobInfoController", description = "배치작업정보 Controller")
class BatchJobInfoController(
    private val batchJobInfoUseCase: BatchJobInfoUseCase,
    private val batchJobInfoMapper: BatchJobInfoMapper,
    private val excelWriter: ReactiveExcelWriter,
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "createBatchJobInfo", description = "배치작업정보 생성")
    suspend fun createBatchJobInfo(
        @RequestBody command: BatchJobInfoCreateCommand,
        @JwtAuthorization auth: AuthenticationAdmin
    ): BatchJobInfoResponse {
        val batchJobInfo = batchJobInfoUseCase.createBatchJobInfo(command, auth.adminId)
        return batchJobInfoMapper.toResponse(batchJobInfo)
    }

    @GetMapping("/result")
    @Operation(summary = "searchBatchRunResultsPaged", description = "배치작업 실행결과 목록 조회")
    suspend fun searchBatchRunResultsPaged(
        @ParameterObject param: BatchRunResultSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<BatchRunResultResponse> {
        return batchJobInfoUseCase.searchBatchJobResultsPaged(param, pageable)
    }

    @GetMapping
    @Operation(summary = "searchBatchJobInfosPaged", description = "배치작업정보 페이징 목록 조회")
    @Parameter(name = "q", description = "배치작업정보 목록 조회 조건", `in` = ParameterIn.QUERY, schema = Schema(type = "string"))
    @Parameter(name = "page", description = "페이지번호(0부터 시작)", `in` = ParameterIn.QUERY, schema = Schema(type = "integer"))
    @Parameter(name = "size", description = "페이징 사이즈", `in` = ParameterIn.QUERY, schema = Schema(type = "integer"))
    @Parameter(name = "sort", description = "정렬 (예: id,asc)", `in` = ParameterIn.QUERY, schema = Schema(type = "string"))
    suspend fun searchBatchJobInfosPaged(
        @ParameterObject @Parameter(hidden = true) param: BatchJobInfoSearchParam,
        @PageableDefault(page = 0, size = 20) pageable: Pageable
    ): Page<BatchJobInfoResponse> {
        return batchJobInfoUseCase.searchBatchJobInfosPaged(param, pageable)
    }

    @GetMapping("/{jobId}")
    @Operation(summary = "getBatchJobInfo", description = "배치작업정보 단건 조회")
    suspend fun getBatchJobInfo(@PathVariable jobId: Long): BatchJobInfoResponse? {
        return batchJobInfoUseCase.getBatchJobInfo(jobId)
    }

    @PutMapping("/{jobId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "updateBatchJobInfo", description = "배치작업정보 수정")
    suspend fun updateBatchJobInfo(
        @PathVariable jobId: Long,
        @RequestBody command: BatchJobInfoUpdateCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): BatchJobInfoResponse {
        val batchJobInfo = batchJobInfoUseCase.updateBatchJobInfo(jobId, command, auth.adminId)
        return batchJobInfoMapper.toResponse(batchJobInfo)
    }

    @GetMapping("/excel")
    @Operation(summary = "downloadBatchJobInfos", description = "배치작업정보 Excel 다운로드")
    suspend fun downloadBatchJobInfos(
        @ParameterObject @Parameter(hidden = true) param: BatchJobInfoSearchParam
    ): ResponseEntity<Flow<DataBuffer>> {
        val excelInfos = batchJobInfoUseCase.searchBatchJobInfos(param)

        val excelFlow = excelWriter.generateExcel(
            excelInfos,
            BatchJobInfoResponse::class,
            "batch-job-report"
        )

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"batch-job-report.xlsx\"")
            .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
            .body(excelFlow)
    }
}
