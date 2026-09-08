package com.idrsys.ailis.base.application.dto.response

import com.idrsys.event.kafka.producer.VersionDto

/**
 * 스케줄링용 경량 배치 작업 응답 DTO
 * Inner API 전용: data-coll-service의 배치 작업 스케줄링에 필요한 최소 정보만 포함
 */
data class ScheduledBatchJobResponse(
    /**
     * 배치 작업 ID (스케줄 관리용)
     */
    val batchJobId: Long,

    /**
     * 배치 작업명 (로깅용)
     */
    val batchJobNm: String,

    /**
     * Job ID (실제 실행할 배치 작업 Bean 이름)
     */
    val jobId: String,

    /**
     * 실행 스케줄 (Cron expression)
     */
    val runSche: String,

    /**
     * 담당자 아이디
     */
    val picId: String?,

    /**
     * 중복 실행 여부
     */
    val dupRunYn: Boolean
) : VersionDto {
    override fun getVersion(): String = "1.0"
}
