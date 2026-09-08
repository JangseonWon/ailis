package com.idrsys.ailis.datacoll.infrastructure.config

import com.idrsys.ailis.datacoll.adapter.external.BaseServiceClient
import com.idrsys.ailis.datacoll.application.usecase.BatchJobSchedulingUseCase
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.runBlocking
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.context.annotation.Profile
import org.springframework.context.event.EventListener
import org.springframework.integration.leader.event.OnGrantedEvent
import org.springframework.integration.leader.event.OnRevokedEvent
import org.springframework.stereotype.Component

/**
 * 로컬 환경 배치 작업 초기화
 * ApplicationRunner를 구현하여 Spring 부팅 완료 후 자동 실행
 */
@Component
@Profile("local")
class LocalBatchJobInitializer(
    @Value("\${local.batch.exec:true}")
    private val localBatchExec: Boolean,
    private val baseServiceClient: BaseServiceClient,
    private val batchJobSchedulingUseCase: BatchJobSchedulingUseCase
) : ApplicationRunner {

    private val log = KotlinLogging.logger {}

    override fun run(args: ApplicationArguments) {
        runBlocking {
            if (!localBatchExec) {
                log.info { "========================================" }
                log.info { "로컬 환경 배치 작업이 비활성화되었습니다." }
                log.info { "설정 변경: local.batch.exec=true" }
                log.info { "========================================" }
                return@runBlocking
            }

            try {
                log.info { "========================================" }
                log.info { "로컬 환경 배치 작업 스케줄 초기화 시작" }
                log.info { "========================================" }

                var registeredCount = 0

                baseServiceClient.getActiveScheduledBatchJobs()
                    .catch { e ->
                        log.error(e) { "배치 작업 목록 조회 중 오류 발생" }
                    }
                    .collect { batchJobInfo ->
                        try {
                            batchJobSchedulingUseCase.scheduleJob(batchJobInfo)
                            registeredCount++
                            log.info {
                                "배치 작업 등록 완료: ${batchJobInfo.batchJobNm} " +
                                        "(jobId: ${batchJobInfo.jobId}, cron: ${batchJobInfo.runSche})"
                            }
                        } catch (e: Exception) {
                            log.error(e) {
                                "배치 작업 등록 실패: ${batchJobInfo.batchJobNm} " +
                                        "(jobId: ${batchJobInfo.jobId})"
                            }
                        }
                    }

                log.info { "========================================" }
                log.info { "로컬 환경 배치 작업 스케줄 초기화 완료 (등록: ${registeredCount}개)" }
                log.info { "========================================" }
            } catch (e: Exception) {
                log.error(e) { "로컬 환경 배치 작업 스케줄 초기화 중 오류 발생" }
            }
        }
    }
}

/**
 * Kubernetes 환경 배치 작업 초기화
 *
 * Spring Cloud Kubernetes Leader Election을 사용하여 다중 Pod 환경에서
 * 단 하나의 Pod만 배치 작업을 스케줄링하도록 합니다.
 *
 * ## 동작 원리
 * 1. Spring Cloud Kubernetes가 `spring.cloud.kubernetes.leader` 설정을 읽고 Leader Election 시작
 * 2. Leader 획득 시 `OnGrantedEvent` 이벤트 발행
 * 3. `@EventListener`가 이벤트를 자동으로 감지하여 `onBecomeLeader()` 호출
 * 4. 배치 작업 스케줄 구성
 *
 * @see org.springframework.integration.leader.event.OnGrantedEvent
 * @see org.springframework.integration.leader.event.OnRevokedEvent
 * @see LocalBatchJobInitializer
 */
@Component
@Profile("!local")
class KubernetesBatchJobInitializer(
    private val baseServiceClient: BaseServiceClient,
    private val batchJobSchedulingUseCase: BatchJobSchedulingUseCase
) {
    private val log = KotlinLogging.logger {}

    /**
     * Leader 권한 획득 시 호출
     *
     * Spring Cloud Kubernetes가 Leader가 되면 OnGrantedEvent를 발행하고,
     * @EventListener가 파라미터 타입(OnGrantedEvent)을 기준으로 이 메서드를 자동 호출합니다.
     */
    @EventListener
    fun onBecomeLeader(event: OnGrantedEvent) {
        runBlocking {
            log.info { "========================================" }
            log.info { "Leader 권한 획득! 배치 작업 스케줄 구성 시작" }
            log.info { "Role: ${event.role}" }
            log.info { "========================================" }

            try {
                var registeredCount = 0

                baseServiceClient.getActiveScheduledBatchJobs()
                    .catch { e ->
                        log.error(e) { "배치 작업 목록 조회 중 오류 발생" }
                    }
                    .collect { batchJobInfo ->
                        try {
                            batchJobSchedulingUseCase.scheduleJob(batchJobInfo)
                            registeredCount++
                            log.info {
                                "배치 작업 등록 완료: ${batchJobInfo.batchJobNm} " +
                                        "(jobId: ${batchJobInfo.jobId}, cron: ${batchJobInfo.runSche})"
                            }
                        } catch (e: Exception) {
                            log.error(e) {
                                "배치 작업 등록 실패: ${batchJobInfo.batchJobNm} " +
                                        "(jobId: ${batchJobInfo.jobId})"
                            }
                        }
                    }

                log.info { "========================================" }
                log.info { "배치 작업 스케줄 구성 완료 (등록: ${registeredCount}개)" }
                log.info { "========================================" }
            } catch (e: Exception) {
                log.error(e) { "배치 작업 스케줄 구성 중 오류 발생" }
            }
        }
    }

    /**
     * Leader 권한 상실 시 호출
     *
     * Spring Cloud Kubernetes가 Leader를 잃으면 OnRevokedEvent를 발행하고,
     * @EventListener가 파라미터 타입(OnRevokedEvent)을 기준으로 이 메서드를 자동 호출합니다.
     */
    @EventListener
    fun onLoseLeadership(event: OnRevokedEvent) {
        log.info { "========================================" }
        log.info { "Leader 권한 상실! 배치 작업 스케줄 해제" }
        log.info { "Role: ${event.role}" }
        log.info { "========================================" }

        try {
            batchJobSchedulingUseCase.cancelAllJobs()
            log.info { "모든 배치 작업 스케줄 해제 완료" }
        } catch (e: Exception) {
            log.error(e) { "배치 작업 스케줄 해제 중 오류 발생" }
        }
    }
}
