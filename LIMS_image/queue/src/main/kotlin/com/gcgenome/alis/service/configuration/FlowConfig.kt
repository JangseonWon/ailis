package com.gcgenome.alis.service.configuration

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import com.gcgenome.alis.models.AlisResponse
import com.gcgenome.alis.models.Medium
import com.gcgenome.alis.models.RequestBundle
import com.gcgenome.alis.service.QueueSerializer
import jakarta.annotation.PostConstruct
import kotlinx.coroutines.flow.MutableSharedFlow
import org.apache.kafka.clients.consumer.ConsumerConfig.*
import org.apache.kafka.streams.StreamsConfig.BOOTSTRAP_SERVERS_CONFIG
import org.slf4j.LoggerFactory
import org.springframework.cloud.stream.config.BindingServiceProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.DependsOn
import org.springframework.kafka.config.KafkaStreamsConfiguration
import org.springframework.kafka.core.ConsumerFactory
import org.springframework.kafka.core.DefaultKafkaConsumerFactory
import org.springframework.kafka.core.KafkaTemplate

@Configuration
@DependsOn("streamConfigGlobalProperties")
class FlowConfig(
    private val queueSerializer: QueueSerializer,
    private val kafkaTemplate: KafkaTemplate<String, String>,
    private val objectMapper: ObjectMapper,
    streamsConfig : KafkaStreamsConfiguration,
    bindingServiceProps: BindingServiceProperties
) {

    init {
        kafkaTemplate.setConsumerFactory(consumerFactory(streamsConfig, bindingServiceProps))
    }

    private val logger = LoggerFactory.getLogger(FlowConfig::class.java)
    @Bean
    fun publisher() = MutableSharedFlow<AlisResponse>(replay = 20)
    @Bean
    fun subscriber() = MutableSharedFlow<RequestBundle>(replay = 100)

    @PostConstruct
    fun initCancelledMessages(){
        var fileList : List<Pair<Int, Long>>? = null
        try {
            fileList = objectMapper.readValue(queueSerializer.queueFile, object : TypeReference<List<Pair<Int, Long>>>() {})
        }catch (e : Exception){
            logger.info("셧다운 백업 대기열 업로드 실패. ${queueSerializer.queueFile.absolutePath}에 해당 파일 존재하지 않을 수 있습니다.")
            e.printStackTrace()
        }
        if(fileList != null){
            Thread{
                var tries = 10
                while (tries > 0){
                    try {
                        putCancelledMessages(fileList)
                        tries = 0
                    } catch (e: Exception) {
                        tries--
                        if(tries == 0){
                            logger.info("셧다운 백업 대기열 업로드 실패! 해당 대기열 분실 위험 있음. 로그에 대기열 남김. 로그 분실시 대기열 완전 분실.")
                            logger.info(objectMapper.writeValueAsString(fileList))
                        }
                        e.printStackTrace()
                        Thread.sleep(3000)
                    }
                }
            }.start()
        }
    }

    fun putCancelledMessages(fileList : List<Pair<Int, Long>>){
        fileList
            .map { (partition, offset) -> kafkaTemplate.receive("alis-pdf-publisher", partition, offset)!! }
            .map { objectMapper.readValue(it.value(), RequestBundle::class.java) }.zip(fileList)
            .map {(bundle, pair) -> bundle.apply { medium = Medium.KAFKA; kafkaInfo = pair } }
            .forEach { subscriber().tryEmit(it) }
    }

    @Suppress("IMPLICIT_CAST_TO_ANY")
    private final fun consumerFactory(streamsConfig : KafkaStreamsConfiguration, bindingServiceProps: BindingServiceProperties) : ConsumerFactory<String, String> {
        val props = streamsConfig.asProperties()
        val hosts = if(props[BOOTSTRAP_SERVERS_CONFIG] is List<*> ){
            (props[BOOTSTRAP_SERVERS_CONFIG] as List<String>).map { "$it:9092" }
        }else{
            val host = (props[BOOTSTRAP_SERVERS_CONFIG] as String)
            if(host.contains(":")){
                host
            }else{
                "$host:9092"
            }
        }
        val newProps = mapOf(
            BOOTSTRAP_SERVERS_CONFIG to hosts,
            KEY_DESERIALIZER_CLASS_CONFIG to "org.apache.kafka.common.serialization.StringDeserializer",
            VALUE_DESERIALIZER_CLASS_CONFIG to "org.apache.kafka.common.serialization.StringDeserializer",
            GROUP_ID_CONFIG to bindingServiceProps.bindings["consuming-request-in-0"]!!.group
        )
        return DefaultKafkaConsumerFactory(newProps)
    }
}
