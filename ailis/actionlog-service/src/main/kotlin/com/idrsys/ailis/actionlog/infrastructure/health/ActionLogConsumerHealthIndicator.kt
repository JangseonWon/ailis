package com.idrsys.ailis.actionlog.infrastructure.health

import com.idrsys.ailis.actionlog.adapter.kafka.ActionLogEventSubscriber
import org.springframework.boot.actuate.health.Health
import org.springframework.boot.actuate.health.HealthIndicator
import org.springframework.stereotype.Component

/**
 * 컨슈머 파이프라인 생사를 health에 반영한다.
 *
 * 이게 없으면 파이프라인이 끝나도 프로세스는 살아있어서 health가 계속 UP으로 나온다.
 * 즉 "설정 오류는 재시도하지 말고 드러낸다"는 원칙에 따라 파이프라인을 일부러 끊어놓고도,
 * 끊긴 사실을 아무도 모르는 상태가 된다. 로컬 테스트에서 실제로 겪은 문제다.
 *
 * DOWN이 되면 k8s liveness가 파드를 재기동하고, 설정 오류처럼 재기동해도 같은 이유로 죽는 경우는
 * CrashLoopBackOff로 드러난다.
 */
@Component
class ActionLogConsumerHealthIndicator(
    private val subscriber: ActionLogEventSubscriber,
) : HealthIndicator {

    override fun health(): Health =
        if (subscriber.isRunning) {
            Health.up().build()
        } else {
            Health.down()
                .withDetail("reason", "Kafka consumer 파이프라인이 동작하지 않습니다. 기동 실패이거나 중단된 상태입니다.")
                .build()
        }
}
