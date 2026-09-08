package com.idrsys.ailis.datacoll.adapter.batch.job

import com.idrsys.ailis.datacoll.application.usecase.LimsRequestSyncUseCase
import com.idrsys.ailis.datacoll.domain.model.lims.LimsDraftItemInfo
import com.idrsys.ailis.datacoll.domain.model.lims.LimsRequestCommand
import com.idrsys.common.batch.core.BatchJob
import com.idrsys.common.batch.core.BatchJobComponent
import com.idrsys.common.batch.core.BatchJobContext
import com.idrsys.common.batch.flow.flowBatchJob
import com.idrsys.common.batch.model.JobExecStatistics
import io.github.oshai.kotlinlogging.KotlinLogging

/**
 * LIMS 의뢰 데이터 동기화 배치
 *
 * Job ID: LIMS_REQUEST_SYNC_JOB
 *
 * 데이터 흐름:
 * 1. req-service에서 lims_apply_cd='LACD_DRAFT' 검사항목 조회
 * 2. LIMS API 전송 포맷으로 변환 (cust_nm은 writer에서 일괄 조회)
 * 3. LIMS PUT /requests 호출 후 lims_apply_cd 업데이트
 *    - 성공: LACD_SEND
 *    - 실패: LACD_FAIL
 */
@BatchJobComponent(jobId = "LIMS_REQUEST_SYNC_JOB")
class LimsRequestSyncJob(
    private val useCase: LimsRequestSyncUseCase
) : BatchJob {

    private val log = KotlinLogging.logger {}

    override fun makeParam(context: BatchJobContext): Map<String, Any> =
        context.params // 파라미터 없으면 빈 맵 (기존 스케줄 배치 동작), 있으면 그대로 전달

    private val executor = flowBatchJob<LimsDraftItemInfo, LimsRequestCommand> {
        config {
            chunkSize = 1               // 청크 크기 (한 번에 LIMS에 전송하는 최대 건수)
            skipOnError = false         // 오류 발생 시 중단 (writer에서 개별 처리)
            retryPredicate = { _, attempt -> attempt <= 3 }
        }

        pipeline {
            // ========================================
            // Reader: req-service에서 LIMS 미전송 항목 조회
            // ========================================
            reader { context ->
                val tstReqDt = context.getParamOrNull<String>("tstReqDt")
                log.info { "LIMS 조회 파라미터: tstReqDt=$tstReqDt" }
                useCase.readLimsDraftItems(tstReqDt)
            }

            // ========================================
            // Processor: LIMS API 전송 포맷으로 변환
            // ========================================
            processor { item, _ ->
                useCase.processLimsDraftItem(item)
                // null 반환 시 자동 skip
            }

            // ========================================
            // Writer: LIMS API 전송 + lims_apply_cd 업데이트
            // ========================================
            writer { chunk, _ ->
                useCase.writeLimsRequests(chunk)
                log.info { "LIMS 전송 chunk 완료: ${chunk.size}건" }
            }
        }
    }

    override suspend fun execute(context: BatchJobContext): JobExecStatistics {
        log.info { "LIMS 의뢰 데이터 동기화 배치 시작" }
        return executor.execute(context)
    }
}
