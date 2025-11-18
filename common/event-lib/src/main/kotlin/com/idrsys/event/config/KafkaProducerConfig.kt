package com.idrsys.event.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.event.kafka.producer.EventProducer
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.autoconfigure.kafka.KafkaProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.core.KafkaOperations
import org.springframework.kafka.core.KafkaTemplate

@Configuration
@ConditionalOnClass(KafkaOperations::class)
@EnableConfigurationProperties(KafkaProperties::class)
@ConditionalOnProperty(prefix = "spring.kafka.producer.properties", name=["type"], havingValue = "sync")
class KafkaProducerConfig {

    @Bean
    @ConditionalOnMissingBean
    fun eventProducer(template: KafkaTemplate<String, String>, mapper: ObjectMapper, prop: KafkaProperties): EventProducer = EventProducer(template, mapper, prop)
}
