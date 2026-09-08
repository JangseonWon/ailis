package com.idrsys.ailis.cdcsync.adapter.kafka

import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.cdcsync.application.sync.TableSyncRegistry
import io.github.oshai.kotlinlogging.KotlinLogging
import io.r2dbc.spi.R2dbcException
import jakarta.annotation.PostConstruct
import kotlin.system.exitProcess
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.reactive.asFlow
import org.springframework.stereotype.Component
import reactor.kafka.receiver.KafkaReceiver

@Component
class DebeziumConsumer(
    private val kafkaReceiver: KafkaReceiver<String, String>,
    private val objectMapper: ObjectMapper,
    private val tableSyncRegistry: TableSyncRegistry
) {
    private val log = KotlinLogging.logger {}

    @PostConstruct
    fun consume() {
        kafkaReceiver.receive()
            .asFlow()
            .onEach { record ->
                val topic = record.topic()
                val value = record.value()
                try {
                    if (value != null) {
                        val envelope = objectMapper.readValue(value, DebeziumEnvelope::class.java)
                        val handlers = tableSyncRegistry.find(topic)
                        if (handlers != null) {
                            handlers.forEach { handler ->
                                when (envelope.payload.op) {
                                    "r", "c", "u" -> handler.upsert(envelope.payload.after ?: emptyMap())
                                    "d"           -> handler.delete(envelope.payload.before ?: emptyMap())
                                    else          -> log.warn { "Unknown op: ${envelope.payload.op}, topic: $topic" }
                                }
                            }
                        } else {
                            log.warn { "No handler found for topic: $topic" }
                        }
                    }
                    record.receiverOffset().acknowledge()
                } catch (e: JsonProcessingException) {
                    log.error(e) { "JSON parse error (unrecoverable), skipping: $topic | value: $value" }
                    record.receiverOffset().acknowledge()
                } catch (e: Exception) {
                    val r2dbcCause = generateSequence(e.cause) { it.cause }.filterIsInstance<R2dbcException>().firstOrNull()
                        ?: (e as? R2dbcException)
                    if (r2dbcCause?.sqlState == "23505") {
                        log.warn { "Duplicate key violation (skipping record): $topic" }
                        record.receiverOffset().acknowledge()
                    } else {
                        log.error(e) { "Transient error on topic: $topic — shutting down for restart" }
                        exitProcess(1)
                    }
                }
            }
            .launchIn(CoroutineScope(Dispatchers.IO))
    }
}
