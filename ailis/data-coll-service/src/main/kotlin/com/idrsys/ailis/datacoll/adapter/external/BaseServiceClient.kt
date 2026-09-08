package com.idrsys.ailis.datacoll.adapter.external

import com.idrsys.ailis.datacoll.application.dto.ActionLogDto
import com.idrsys.ailis.datacoll.application.dto.LoginLogFailCommand
import com.idrsys.ailis.datacoll.application.dto.LoginLogSuccessCommand
import com.idrsys.ailis.datacoll.application.dto.bankdeposit.BankInfoDto
import com.idrsys.ailis.datacoll.application.dto.bankdeposit.BzValDto
import com.idrsys.ailis.datacoll.application.dto.bankdeposit.toBankInfo
import com.idrsys.ailis.datacoll.application.dto.batch.BatchJobInfoDto
import com.idrsys.ailis.datacoll.application.dto.batch.BatchRunResultInsertCommand
import com.idrsys.ailis.datacoll.application.dto.batch.BatchRunResultInsertResponse
import com.idrsys.ailis.datacoll.application.dto.batch.BatchRunResultUpdateCommand
import com.idrsys.ailis.datacoll.application.dto.batch.BatchRunResultUpdateResponse
import com.idrsys.ailis.datacoll.application.required.external.ActionLogPort
import com.idrsys.ailis.datacoll.application.required.external.LoginLogPort
import com.idrsys.ailis.datacoll.infrastructure.config.AppConfig
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBodyOrNull
import org.springframework.web.reactive.function.client.bodyToFlux
import kotlin.Long

@Component
class BaseServiceClient(
    webClientBuilder: WebClient.Builder, serviceEndpointList: AppConfig.ServiceEndpointList
) : ActionLogPort, LoginLogPort {
    private val log = KotlinLogging.logger {}

    private val client = webClientBuilder.baseUrl("${serviceEndpointList.services.find { it.name == "base-service"}?.endPoint ?: ""}").build()

    override suspend fun save(actionLog: ActionLogDto) {
        log.debug { "base-service Action log 저장 - ${actionLog}" }

        client.post()
            .uri("/api/inner/action-logs")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(actionLog)
            .retrieve()
            .awaitBodyOrNull<Unit>()
    }

    override suspend fun saveLoginLog(command: LoginLogSuccessCommand) {
        log.debug { "base-service login log 저장 - ${command}" }

        client.post()
            .uri("/api/inner/admin/login-succ")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(command)
            .retrieve()
            .awaitBodyOrNull<Unit>()
    }

    override suspend fun increaseFailureCount(command: LoginLogFailCommand) {
        log.debug { "base-service login 비밀번호 실패. 비밀번호 오류 횟수 증가 - ${command}" }

        client.put()
            .uri("/api/inner/admin/pwdwrong/${command.adminId}/increment")
            .contentType(MediaType.APPLICATION_JSON)
            .retrieve()
            .awaitBodyOrNull<Unit>()
    }

    /**
     * 활성화된 자동 실행 배치 작업 목록 조회
     * (useYn=true, batchTypeCd=BT_SC)
     */
    suspend fun getActiveScheduledBatchJobs(): Flow<BatchJobInfoDto> {
        log.debug { "base-service 활성화된 스케줄 배치 작업 목록 조회" }

        return client.get()
            .uri("/api/inner/batch-jobs/scheduled/active")
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .bodyToFlux<BatchJobInfoDto>()
            .asFlow()
    }

    /**
     * 배치 실행 시작 기록
     * @param command 배치 실행 시작 정보 (batchJobId, batchStatCd, startDtime, creator)
     * @return 생성된 배치 실행 결과 (batchJobRunId 포함)
     */
    suspend fun registerBatchRunResult(command: BatchRunResultInsertCommand): BatchRunResultInsertResponse {
        log.debug { "base-service 배치 실행 시작 기록: batchJobId=${command.batchJobId}, status=${command.batchStatCd}" }

        return client.post()
            .uri("/api/inner/batch-run-results")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(command)
            .retrieve()
            .awaitBodyOrNull<BatchRunResultInsertResponse>()
            ?: throw RuntimeException("배치 실행 시작 기록 실패")
    }

    /**
     * 배치 실행 종료 기록
     * @param batchJobRunId 배치 실행 결과 ID
     * @param command 배치 실행 종료 정보 (batchStatCd, endDtime, procCnt, batchRunRslt, updater)
     * @return 업데이트된 배치 실행 결과
     */
    /**
     * base-service BzVal 분류코드별 목록 조회 후 은행 정보로 변환
     *
     * Endpoint: GET /api/inner/bz-vals/category/{cateCd}
     */
    suspend fun getBankInfoList(cateCd: String): List<BankInfoDto> {
        log.debug { "base-service BzVal 조회: cateCd=$cateCd" }

        return client.get()
            .uri("/api/inner/bz-vals/category/$cateCd")
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .bodyToFlux<BzValDto>()
            .filter { it.useYn }
            .handle<BankInfoDto> { item, sink -> item.toBankInfo()?.let { sink.next(it) } }
            .collectList()
            .awaitSingle()
    }

    suspend fun updateBatchRunResult(batchJobRunId: Long, command: BatchRunResultUpdateCommand): BatchRunResultUpdateResponse {
        log.debug { "base-service 배치 실행 종료 기록: runId=$batchJobRunId, status=${command.batchStatCd}" }

        return client.put()
            .uri("/api/inner/batch-run-results/$batchJobRunId")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(command)
            .retrieve()
            .awaitBodyOrNull<BatchRunResultUpdateResponse>()
            ?: throw RuntimeException("배치 실행 종료 기록 실패")
    }
}
