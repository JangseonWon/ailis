package com.idrsys.ailis.datacoll.infrastructure.config

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.asCoroutineDispatcher
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.TaskScheduler
import org.springframework.scheduling.annotation.EnableScheduling
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler

@Configuration
@EnableScheduling
class SchedulingConfig {

    // Scheduler thread pool 설정
    // - 코루틴 기반 배치 작업 실행을 위한 스레드 풀
    // - Mutex를 통한 중복 실행 방지로 동시성 제어
    // - poolSize는 동시 실행 가능한 배치 작업 수를 결정
    @Bean
    fun taskScheduler(): TaskScheduler {
        return ThreadPoolTaskScheduler().apply {
            poolSize = 10
            setThreadNamePrefix("batch-scheduler-")
            setWaitForTasksToCompleteOnShutdown(true)
            setAwaitTerminationSeconds(60)
            initialize()
        }
    }

    /**
     * TaskScheduler의 ExecutorService를 CoroutineDispatcher로 변환
     * 코루틴 기반 배치 작업에서 ThreadPoolTaskScheduler의 스레드 풀을 재사용
     */
    @Bean
    fun schedulerDispatcher(taskScheduler: TaskScheduler): CoroutineDispatcher {
        val threadPoolScheduler = taskScheduler as ThreadPoolTaskScheduler
        return threadPoolScheduler.scheduledExecutor.asCoroutineDispatcher()
    }
}
