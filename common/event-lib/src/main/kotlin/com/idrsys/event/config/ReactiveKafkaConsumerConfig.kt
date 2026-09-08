package com.idrsys.event.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.event.reactive.kafka.consumer.ConsumerTemplate
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.autoconfigure.kafka.KafkaProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import reactor.kafka.receiver.KafkaReceiver
import reactor.kafka.receiver.ReceiverOptions

@Configuration
@EnableConfigurationProperties(KafkaProperties::class)
@ConditionalOnProperty(prefix = "spring.kafka.consumer.properties", name=["enabled"], havingValue = "true")
class ReactiveKafkaConsumerConfig {

    @Bean
    @ConditionalOnMissingBean
    fun consumerTemplate(objectMapper: ObjectMapper, prop: KafkaProperties): ConsumerTemplate {
        val topics = prop.consumer.properties.entries.firstOrNull { it.key == "topics" }?.value?.split(",")?.map { it.trim() } ?: throw IllegalStateException("Properties missing: event topic")
        val consumerProperties = prop.buildConsumerProperties()
        val receiverOptions = ReceiverOptions.create<String, String>(consumerProperties).subscription(topics)
        return ConsumerTemplate(KafkaReceiver.create(receiverOptions), objectMapper)
    }
}
