package com.gcgenome.alis.service.http

import kotlinx.coroutines.channels.Channel
import org.jsoup.Connection
import org.jsoup.nodes.Document
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "alis.requests")
class AlisRequestHandlerConfig {
    var concurrency : String = "40"

    @Bean
    fun requestSender() : Channel<Pair<Connection, Channel<Document>>>{
        return Channel()
    }

    @Bean
    fun workers(requestSender : Channel<Pair<Connection, Channel<Document>>>) : List<AlisRequestWorker>{
        var id = 0
        return buildList{ repeat(concurrency.toInt()){ add(AlisRequestWorker(requestSender, ++id, 30)) } }
    }
}