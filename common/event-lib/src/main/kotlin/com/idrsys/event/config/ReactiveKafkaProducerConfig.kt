package com.idrsys.event.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.event.kafka.producer.ReactiveEventProducer
import com.idrsys.event.reactive.kafka.producer.ProducerTemplate
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.autoconfigure.kafka.KafkaProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.core.reactive.ReactiveKafkaProducerTemplate
import reactor.kafka.sender.SenderOptions


@Configuration
@EnableConfigurationProperties(KafkaProperties::class)
@ConditionalOnProperty(prefix = "spring.kafka.producer.properties", name=["type"], havingValue = "reactive")
class ReactiveKafkaProducerConfig {

    @Bean
    @ConditionalOnMissingBean
    fun producerTemplate(props: KafkaProperties): ProducerTemplate {
        val producerProperties = props.buildProducerProperties()
        val producerOption = SenderOptions.create<String, String>(producerProperties)
        return ProducerTemplate(ReactiveKafkaProducerTemplate(producerOption))
    }

    @Bean
    @ConditionalOnMissingBean
    fun reactiveEventProducer(producerTemplate: ProducerTemplate, mapper: ObjectMapper, props: KafkaProperties): ReactiveEventProducer = ReactiveEventProducer(producerTemplate, mapper, props)
}
