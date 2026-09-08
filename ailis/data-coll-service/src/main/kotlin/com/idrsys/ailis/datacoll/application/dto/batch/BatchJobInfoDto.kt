package com.idrsys.ailis.datacoll.application.dto.batch

/**
 * 배치 작업 정보 DTO (경량화)
 * base-service의 ScheduledBatchJobResponse와 매핑
 * 스케줄링에 필요한 최소 정보만 포함
 */
data class BatchJobInfoDto(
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
)
