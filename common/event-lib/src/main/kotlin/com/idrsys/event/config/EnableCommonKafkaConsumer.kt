package com.idrsys.event.config

import org.springframework.context.annotation.Import

@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.TYPE, AnnotationTarget.CLASS)
@Import(ReactiveKafkaConsumerConfig::class)
annotation class EnableCommonKafkaConsumer
