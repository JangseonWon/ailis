package com.idrsys.ailis.actionlog.application.dto

import java.time.LocalDateTime
import java.time.ZoneId

/**
 * bo-gateway의 ActionLogWebFilter가 발행하는 DomainEvent.body를 역직렬화한 형태.
 * 필드 구성은 bo-gateway의 ActionLogDto와 동일해야 한다.
 */
data class ActionLogEvent(
    val pageUrl: String,
    val requestUrl: String,
    val apiMethod: String,
    val reqParam: String? = null,
    val accessIpAddr: String? = null,
    val timestamp: LocalDateTime,
    val reqUser: String,
    // 옵저버빌리티 Phase 2 전까지는 항상 null로 들어온다.
    val traceId: String? = null,
) {
    companion object {
        /**
         * timestamp에는 타임존 정보가 없다. 발행하는 bo-gateway가 KST로 도는 것을 전제로 해석한다.
         *
         * bo-gateway Dockerfile에는 `-Duser.timezone=UTC`로 적혀 있으나 prod/dev 실데이터는 KST로 확인됐다
         * (즉 배포가 Dockerfile과 다르다). 이 전제가 깨지면 색인 시각이 9시간 어긋나므로,
         * 소비 시점에 Kafka 레코드 시각과 비교해 감시한다(ActionLogEventSubscriber.isTimestampSkewed).
         */
        val EVENT_ZONE: ZoneId = ZoneId.of("Asia/Seoul")
    }
}
