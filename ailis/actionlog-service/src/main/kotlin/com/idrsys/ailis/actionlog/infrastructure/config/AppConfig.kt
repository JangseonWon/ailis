package com.idrsys.ailis.actionlog.infrastructure.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Configuration
import java.time.Duration

@Configuration
@EnableConfigurationProperties(
    value = [
        AppConfig.ConsumerBatchProperties::class,
        AppConfig.ServiceEndpointList::class,
        AppConfig.ElasticsearchProperties::class,
        AppConfig.ResilienceProperties::class,
    ]
)
class AppConfig {

    /**
     * 외부 호출(ES, base-service) 실패 대응 설정.
     *
     * ES는 단일 노드라 유지보수 다운타임이 예정되어 있다. 재시도만으로 버티면 다운타임 내내
     * 응답 없는 대상에 계속 요청을 보내게 되므로, 서킷브레이커로 호출 자체를 잠시 끊는다.
     */
    @ConfigurationProperties(prefix = "actionlog.resilience")
    data class ResilienceProperties(
        /** 한 번의 호출을 몇 번까지 시도할지(최초 시도 포함). */
        val maxAttempts: Int = 3,
        val initialBackoff: Duration = Duration.ofMillis(500),
        val backoffMultiplier: Double = 2.0,
        /** 이 비율 이상 실패하면 서킷을 연다. */
        val failureRateThreshold: Float = 50f,
        val slidingWindowSize: Int = 10,
        /** 이 횟수만큼 호출이 쌓이기 전에는 실패율을 계산하지 않는다. */
        val minimumNumberOfCalls: Int = 5,
        val waitDurationInOpenState: Duration = Duration.ofSeconds(30),
        val permittedCallsInHalfOpenState: Int = 2,
        /** 인프라 장애로 배치를 보류할 때 다시 시도하기까지의 최대 간격. */
        val maxBatchRetryBackoff: Duration = Duration.ofSeconds(60),
        /**
         * bulk 응답에서 문서 단위로 실패한 것을 다시 보내기 전 대기 시간.
         * 색인 큐 포화처럼 잠시 뒤면 풀리는 실패가 많아, 간격 없이 재시도하면 살릴 수 있는 문서를 버리게 된다.
         */
        val documentRetryBackoff: Duration = Duration.ofSeconds(1),
    )

    /**
     * ES 접속 정보. 계정은 action-log-* 인덱스에 append-only 권한만 갖는다.
     * writeAlias는 ILM rollover가 붙는 write alias라, 실제 인덱스가 바뀌어도 앱은 이 이름만 쓴다.
     */
    @ConfigurationProperties(prefix = "elasticsearch")
    data class ElasticsearchProperties(
        val endpoint: String,
        val username: String,
        val password: String,
        val writeAlias: String,
        /**
         * 조회 대상 인덱스 패턴(예: `action-log-dev-*`).
         *
         * writeAlias는 ILM이 현재 쓰는 인덱스 하나만 가리키므로 조회에 쓰면 **rollover된 과거 로그가
         * 통째로 안 보인다**. 조회는 반드시 패턴으로 해야 한다.
         * 색인과 마찬가지로 환경별로 값이 달라야 하며, 기본값을 두지 않아 미설정 시 기동이 실패한다.
         */
        val searchIndex: String,
    )

    /** app-config의 공통 `uri.services` 목록. 여기서 base-service 주소를 찾아 쓴다. */
    @ConfigurationProperties(prefix = "uri")
    data class ServiceEndpointList(val services: List<ServiceUri>)

    data class ServiceUri(val name: String, val endPoint: String)

    /**
     * Kafka 레코드를 몇 건(max-size) 또는 몇 초(max-wait) 단위로 묶어서 처리할지 결정한다.
     * 배치 하나당 base-service 조회 1회 + ES bulk 색인 1회가 수행되므로,
     * 너무 작으면 조회가 잦아지고 너무 크면 컨슈머 렉이 생긴다. 실제 트래픽을 보고 조정해야 하는 값.
     */
    @ConfigurationProperties(prefix = "actionlog.consumer.batch")
    data class ConsumerBatchProperties(
        val maxSize: Int = 500,
        val maxWait: Duration = Duration.ofSeconds(5),
    )
}
