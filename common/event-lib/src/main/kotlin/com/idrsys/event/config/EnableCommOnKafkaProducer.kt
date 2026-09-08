package com.idrsys.event.config

import org.springframework.context.annotation.Import

@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.TYPE, AnnotationTarget.CLASS)
@Import(value = [KafkaProducerConfig::class, ReactiveKafkaProducerConfig::class])
annotation class EnableCommOnKafkaProducer
