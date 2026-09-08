package com.idrsys.event.kafka.producer

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.event.reactive.kafka.producer.ProducerTemplate
import com.idrsys.event.reactive.kafka.producer.send
import com.idrsys.event.vo.DomainEvent
import com.idrsys.event.vo.EventDataType
import kotlinx.coroutines.reactor.awaitSingle
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.kafka.KafkaProperties
import reactor.core.publisher.Mono
import java.time.ZonedDateTime

class ReactiveEventProducer(private val producerTemplate: ProducerTemplate, private val mapper: ObjectMapper, private val props: KafkaProperties) {
    private val log = LoggerFactory.getLogger(ReactiveEventProducer::class.java)

    init {
        inst = this
    }

    private fun findTopic(routingKey: String): String =
//        val topic = this.props.producer.properties.entries.firstOrNull { (key, _) -> routingKey.startsWith(key) }?.value
//            ?: throw IllegalStateException("Properties missing: event topic")
//        log.debug("kafka properties.properties[$routingKey] : $topic")
        // 최초 운영 시에는 "lfchk.event" topic 으로 고정
        this.props.producer.properties["topic"] ?: throw IllegalStateException("Properties missing: event topic")

    companion object {
        private lateinit var inst: ReactiveEventProducer

        fun <T: VersionDto> runWithEvent(routingKey: String, key: String?, func: () -> T): Mono<T> {
            val topic = inst.findTopic(routingKey)

            val result = func()
            val payload = inst.mapper.writeValueAsString(
                DomainEvent(
                    entityType = result::class.java.simpleName,
                    routingKey = routingKey,
                    bodyPkey = key,
                    body = inst.mapper.writeValueAsString(result),
                    version = result.getVersion(),
                    timestamp = ZonedDateTime.now().toEpochSecond(),
                    dataType = EventDataType.JSON
                )
            )

            return inst.producerTemplate.send(topic, key ?: "", payload)
                .then(Mono.just(result))
        }

        fun <T: VersionDto> pubEvent(routingKey: String, key: String?, eventSource: T): Mono<T> {
            val topic = inst.findTopic(routingKey)

            val payload = inst.mapper.writeValueAsString(
                DomainEvent(
                    entityType = eventSource::class.java.simpleName,
                    routingKey = routingKey,
                    bodyPkey = key,
                    body = inst.mapper.writeValueAsString(eventSource),
                    version = eventSource.getVersion(),
                    timestamp = ZonedDateTime.now().toEpochSecond(),
                    dataType = EventDataType.JSON
                )
            )

            return inst.producerTemplate.send(topic, key ?: "", payload)
                .then(Mono.just(eventSource))
        }

        suspend fun <T: VersionDto> coRunWithEvent(routingKey: String, key: String?, func: () -> T): T = runWithEvent(routingKey, key, func).awaitSingle()

        suspend fun <T: VersionDto> coPubEvent(routingKey: String, key: String?, eventSource: T): T = pubEvent(routingKey, key, eventSource).awaitSingle()
    }
}

interface VersionDto {
    fun getVersion(): String
}