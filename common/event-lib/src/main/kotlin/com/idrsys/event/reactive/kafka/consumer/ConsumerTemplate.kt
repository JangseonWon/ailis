package com.idrsys.event.reactive.kafka.consumer

import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.reactive.asFlow
import reactor.kafka.receiver.KafkaReceiver

class ConsumerTemplate(val kafkaReceiver: KafkaReceiver<String, String>, val objectMapper: ObjectMapper) {
    val log = LoggerFactory.getLogger(ConsumerTemplate::class.java)
}

// 제너릭 타입 T는 컴파일 타임에만 존재하고 런타임에는 Type erasure로 인해 T에 대한 Type 정보를 알 수 없기 때문에 T::class.java로 Class<T> 정보를 구할 수 없다.
// (일반 제너릭 타임 T에 대해 T::class.java를 사용하면 "Cannot use 'R' as refied type parameter. Use a class instead" 오류 발생)
// 이를 해결하기 위해서는 "fun <T : Any> genericFunc(c: KClass<T>): T" 형태로 정의해야 하는데, 호출 시 "genericFunc(Foo::class)" 형태로 class 정보를 전달해야 함
// 또는 아래처럼 reified T와 함께 inline 함수를 사용하면 일반적인 제너릭 함수 호출 처럼 "consumerTemplate.receive<Foo>()" 형태로 호출할 수 있다.
// 참고 : https://sungjk.github.io/2019/09/07/kotlin-reified.html , https://hs-archive.tistory.com/3 ,
inline fun <reified T : Any> ConsumerTemplate.receive(): Flow<Result<T>> =
    kafkaReceiver.receive()
        .asFlow()
        .map { rec ->
            log.debug("Consuming Message : topic - {}, key - {}, offset - {}", rec.topic(), rec.key(), rec.offset())
            val receiveRec = rec.value()
            runCatching {
                objectMapper.readValue(receiveRec, T::class.java)
            }.onFailure {
                log.error("${it.message} : receive data: $receiveRec")
                throw it
            }.also {
                rec.receiverOffset().acknowledge()
            }
        }
