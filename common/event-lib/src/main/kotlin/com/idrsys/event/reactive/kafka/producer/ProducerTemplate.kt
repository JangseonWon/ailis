package com.idrsys.event.reactive.kafka.producer

import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.kafka.core.reactive.ReactiveKafkaProducerTemplate
import reactor.core.publisher.Mono
import reactor.kafka.sender.SenderResult

class ProducerTemplate(val producerTemplate: ReactiveKafkaProducerTemplate<String, String>)

fun ProducerTemplate.send(topic: String, key: String, record: String): Mono<SenderResult<Void>> = this.producerTemplate.send(topic, key, record)

//
//suspend fun <V> ProducerTemplate<V>.send(topic: String, rows: List<Pair<String, DomainEvent<V>>>): Flow<SenderResult<Void>> =
//    rows.asFlow()
//        .map { (key, value) ->
//            producerTemplate.send(topic, key, value).awaitSingle()
//        }
//
