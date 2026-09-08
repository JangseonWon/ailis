package com.idrsys.ailis.datacoll.infrastructure.config

import com.idrsys.event.config.EnableCommonKafkaConsumer
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.http.codec.LoggingCodecSupport
import org.springframework.scheduling.TaskScheduler
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler
import org.springframework.web.reactive.function.client.ExchangeFilterFunction
import org.springframework.web.reactive.function.client.ExchangeStrategies
import org.springframework.web.reactive.function.client.WebClient
import reactor.core.publisher.Mono

@Configuration
@EnableCommonKafkaConsumer
@EnableConfigurationProperties(value=[AppConfig.ServiceEndpointList::class, AppConfig.DatasourceList::class, AppConfig.LimsConfig::class])
class AppConfig {
    private val log = KotlinLogging.logger {}

    @ConfigurationProperties(prefix = "uri")
    data class ServiceEndpointList(val services: List<ServiceUri>)

    data class ServiceUri(val name: String, val endPoint: String)

    @ConfigurationProperties(prefix = "datasource")
    data class DatasourceList(val databases: Map<String, Map<String, DatasourceProperty>>? = null)

    data class DatasourceProperty(val url: String, val username: String, val password: String)

    @ConfigurationProperties(prefix = "lims")
    data class LimsConfig(val api: LimsApiConfig = LimsApiConfig())

    data class LimsApiConfig(val url: String = "")

    @Bean
    fun webClient(): WebClient {
        // https://medium.com/@odysseymoon/spring-webclient-%EC%82%AC%EC%9A%A9%EB%B2%95-5f92d295edc0 참고
        val exchangeStrategies: ExchangeStrategies = ExchangeStrategies.builder()
            .codecs {
                // Spring WebFlux에서는 어플리케이션 메모리 문제를 피하기 위해 codec 처리를 위한 in-memory buffer 값이 256KB로 기본 설정되어 있음
                // 이로 인해 256KB 보다 큰 http 메시지 처리 시 DataBufferLimitException 에러 발생하는데, 이를 방지하기 위해 아래에서 10M로 값을 늘려
                    configurer -> configurer.defaultCodecs().maxInMemorySize(1024 * 1024 * 10)
            }
            .build()

        // form data와 header 정보는 민감한 정보를 포함하고 있기 때문에, 기본 WebClient 설정에서는 로그에서 확인할 수 없음
        // 개발 진행 시 Request/Response 정보를 상세히 확인하기 위해 ExchangeStrategies를 통해 enableLoggingRequestDeatils를 true로 설정해주고
        // 개발 profile에 대한 yaml 설정에 로깅레벨을 debug로 설정해주면 확인 가능하다고 함
        // loggin:
        //   level:
        //     org.springframework.web.reactive.function.client.ExchangeFunctions: DEBUG
        exchangeStrategies
            .messageWriters().stream()
            .filter { it is LoggingCodecSupport }
            .forEach { (it as LoggingCodecSupport).isEnableLoggingRequestDetails = true }

        return WebClient.builder()
            .exchangeStrategies(exchangeStrategies)
            .filter(
                // Request 데이터에 대한 조작을 하거나 추가 작업을 하기 위해 설정
                ExchangeFilterFunction.ofRequestProcessor {
                    log.debug { "Request: ${it.method()} ${it.url()}" }
                    it.headers().forEach { name, values ->
                        values.forEach { value -> log.debug { "${name} : ${value}" } }
                    }
                    Mono.just(it)
                }
            )
            .filter(
                // Response 데이터에 대한 조작을 하거나 추가 작업을 하기 위해 설정
                ExchangeFilterFunction.ofResponseProcessor {
                    it.headers().asHttpHeaders().forEach {
                            name, values -> values.forEach { value -> log.debug { "${name} : ${value}" } }
                    }
                    Mono.just(it)
                }
            )
            .defaultHeader("user-agent", "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_14_6) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/78.0.3904.87 Safari/537.3")
            .build()
    }
}
