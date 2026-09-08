package com.idrsys.ailis.datacoll.application.usecase

import com.idrsys.ailis.datacoll.application.dto.batch.BatchJobInfoDto

interface BatchJobSchedulingUseCase {
    /**
     * 배치 작업을 스케줄에 등록
     */
    suspend fun scheduleJob(batchJobInfo: BatchJobInfoDto)

    /**
     * 배치 작업 스케줄 취소
     */
    fun cancelJob(batchJobId: Long)

    /**
     * 배치 작업 스케줄 재등록
     */
    suspend fun rescheduleJob(batchJobInfo: BatchJobInfoDto)

    /**
     * 현재 스케줄된 작업 목록 조회
     */
    fun getScheduledJobIds(): Set<Long>

    /**
     * 모든 배치 작업 스케줄 취소
     */
    fun cancelAllJobs()
}
