package com.idrsys.ailis.actionlog.infrastructure.config

import org.apache.kafka.clients.consumer.ConsumerConfig
import org.springframework.boot.autoconfigure.kafka.KafkaProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import reactor.kafka.receiver.KafkaReceiver
import reactor.kafka.receiver.ReceiverOptions

/**
 * event-lib의 ConsumerTemplate 대신 KafkaReceiver를 직접 등록한다.
 *
 * ConsumerTemplate.receive()는 메시지를 파싱한 직후 곧바로 acknowledge()를 호출하기 때문에,
 * 이후 단계(enrich, ES 색인)가 실패해도 offset이 커밋되어 메시지가 유실된다.
 * 이 서비스는 ES 색인이 끝난 뒤에만 ack해야 하므로 ack 시점을 직접 제어한다.
 */
@Configuration
@EnableConfigurationProperties(KafkaProperties::class)
class KafkaConsumerConfig {

    @Bean
    fun kafkaReceiver(prop: KafkaProperties): KafkaReceiver<String, String> {
        val topics = prop.consumer.properties["topics"]
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.takeIf { it.isNotEmpty() }
            ?: throw IllegalStateException("Properties missing: spring.kafka.consumer.properties.topics")

        val consumerProperties = prop.buildConsumerProperties().toMutableMap()
        // auto-commit이 켜져 있으면 처리 성공 여부와 무관하게 타이머로 offset이 커밋되어,
        // ES 색인에 실패한 메시지도 재전달받지 못하고 유실된다.
        // ReceiverOptions.create()가 내부적으로도 false로 덮어쓰지만, 유실과 직결되는 전제라 여기서도 명시해둔다.
        consumerProperties[ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG] = false

        val receiverOptions = ReceiverOptions.create<String, String>(consumerProperties).subscription(topics)
        return KafkaReceiver.create(receiverOptions)
    }
}
