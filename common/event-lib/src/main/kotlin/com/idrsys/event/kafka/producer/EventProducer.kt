package com.idrsys.event.kafka.producer

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.event.vo.DomainEvent
import com.idrsys.event.vo.EventDataType
import org.springframework.boot.autoconfigure.kafka.KafkaProperties
import org.springframework.kafka.core.KafkaTemplate
import java.time.ZonedDateTime
import org.slf4j.LoggerFactory

class EventProducer(
    private val template: KafkaTemplate<String, String>, private val mapper: ObjectMapper, private val props: KafkaProperties
) {
    private val log = LoggerFactory.getLogger(EventProducer::class.java)

    init {
        inst = this
    }

    private fun findTopic(routingKey: String): String =
//        val topic = this.props.producer.properties.entries.firstOrNull { (key, _) -> routingKey.startsWith(key) }?.value
//            ?: throw IllegalStateException("Properties missing: event topic")
//        log.debug("kafka properties.properties[$routingKey] : $topic")
        // 최초 운영 시에는 "lfchk.event" topic 으로 고정
        this.props.producer.properties["topic"]
            ?: (this.props.producer.properties["topics"]?.split(",")?.first()?.trim())
            ?: throw IllegalStateException("Properties missing: event topic")

    companion object {
        private lateinit var inst: EventProducer

        fun <T: VersionDto> runWithEvent(routingKey: String, key: String?, func: () -> T): T {
            val result = func()
            this.pubEvent(routingKey,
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

            return result
        }

        fun <T: VersionDto> pubEvent(routingKey: String, key: String?, eventSource: T): T {
            this.pubEvent(routingKey,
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

            return eventSource
        }

        fun pubEvent(routingKey: String, domainEvent: DomainEvent): Unit {
            val topic = inst.findTopic(routingKey)

            val payload = inst.mapper.writeValueAsString(domainEvent)

            inst.template.send(topic, domainEvent.bodyPkey ?: "", payload)
                .thenApply { result ->
                    inst.log.debug("Sent message=[${domainEvent.entityType} : ${domainEvent.bodyPkey}] with offset=[${result!!.recordMetadata.offset()}]")
                }.exceptionally { ex ->
                    inst.log.error("Unable to send message=[${domainEvent.bodyPkey} : $payload] due to : + ${ex.message}")
                }
        }
    }
}
