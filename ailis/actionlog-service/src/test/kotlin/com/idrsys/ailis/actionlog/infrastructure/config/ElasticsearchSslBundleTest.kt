package com.idrsys.ailis.actionlog.infrastructure.config

import org.junit.jupiter.api.Test
import org.springframework.boot.autoconfigure.AutoConfigurations
import org.springframework.boot.autoconfigure.ssl.SslAutoConfiguration
import org.springframework.boot.ssl.SslBundles
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import kotlin.test.assertTrue

/**
 * ES 접속에 쓰는 트러스트스토어 번들이 실제로 만들어지는지 확인한다.
 *
 * 프로퍼티 키를 잘못 적거나 인증서 파일이 깨져 있으면 기동 시점에야 터지는데,
 * 그 시점은 Kafka/ES까지 갖춘 실환경이라 확인이 늦다. 그래서 빌드 단계에서 잡는다.
 *
 * 프로퍼티 값은 app-config의 actionlog-service.yml과 같은 내용을 옮겨 적은 것이다
 * (설정 파일이 별도 레포에 있어 여기서 직접 읽을 수 없다).
 */
class ElasticsearchSslBundleTest {

    private val contextRunner = ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(SslAutoConfiguration::class.java))
        .withPropertyValues(
            "spring.ssl.bundle.pem.elasticsearch.truststore.certificate=classpath:http_ca.crt"
        )

    @Test
    fun `http_ca crt로 elasticsearch 트러스트스토어 번들이 만들어진다`() {
        contextRunner.run { context ->
            val bundle = context.getBean(SslBundles::class.java).getBundle("elasticsearch")

            val trustManagers = bundle.managers.trustManagers
            assertTrue(trustManagers.isNotEmpty(), "CA 인증서를 신뢰하는 트러스트 매니저가 만들어져야 한다")
        }
    }
}
