package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.application.dto.response.ScheduledBatchJobResponse
import com.idrsys.ailis.base.application.usecase.BatchJobInfoUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/inner/batch-jobs")
@Tag(name = "BatchJobInfoInnerController", description = "내부용 배치작업정보 Controller")
class BatchJobInfoInnerController(
    private val batchJobInfoUseCase: BatchJobInfoUseCase
) {

    @GetMapping("/scheduled/active")
    @Operation(
        summary = "getActiveScheduledBatchJobs",
        description = "자동실행 활성화 배치작업 목록 조회 (useYn=true, batchTypeCd=BT_SC) - 경량 응답"
    )
    suspend fun getActiveScheduledBatchJobs(): Flow<ScheduledBatchJobResponse> {
        return batchJobInfoUseCase.getActiveScheduledBatchJobs()
    }
}
