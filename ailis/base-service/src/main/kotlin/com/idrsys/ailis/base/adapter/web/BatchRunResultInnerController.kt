package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.application.dto.request.batchjob.BatchRunResultInsertCommand
import com.idrsys.ailis.base.application.dto.request.batchjob.BatchRunResultUpdateCommand
import com.idrsys.ailis.base.application.dto.response.BatchRunResultInsertResponse
import com.idrsys.ailis.base.application.dto.response.BatchRunResultUpdateResponse
import com.idrsys.ailis.base.application.usecase.BatchRunResultUseCase
import com.idrsys.ailis.base.shared.mapper.BatchRunResultMapper
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/inner/batch-run-results")
@Tag(name = "BatchRunResultInnerController", description = "배치실행결과 내부 Controller")
class BatchRunResultInnerController(
    private val batchRunResultUseCase: BatchRunResultUseCase,
    private val batchRunResultMapper: BatchRunResultMapper
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
        summary = "registerBatchRunResult",
        description = "배치 실행 시작 기록 (batchStatCd=BS_RUN)"
    )
    suspend fun registerBatchRunResult(
        @RequestBody command: BatchRunResultInsertCommand
    ): BatchRunResultInsertResponse {
        val batchRunResult = batchRunResultUseCase.registerBatchRunResult(command)
        return batchRunResultMapper.toInsertResponse(batchRunResult)
    }

    @PutMapping("/{batchJobRunId}")
    @Operation(
        summary = "updateBatchRunResult",
        description = "배치 실행 종료 기록 (batchStatCd=BS_COMP/BS_FAIL)"
    )
    suspend fun updateBatchRunResult(
        @PathVariable batchJobRunId: Long,
        @RequestBody command: BatchRunResultUpdateCommand
    ): BatchRunResultUpdateResponse {
        val batchRunResult = batchRunResultUseCase.updateBatchRunResult(batchJobRunId, command)
        return batchRunResultMapper.toUpdateResponse(batchRunResult)
    }
}
