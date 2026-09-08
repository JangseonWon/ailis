package com.idrsys.ailis.base.infrastructure.config

import io.netty.channel.ChannelOption
import io.netty.handler.timeout.ReadTimeoutHandler
import io.netty.handler.timeout.WriteTimeoutHandler
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.client.reactive.ReactorClientHttpConnector
import org.springframework.web.reactive.function.client.WebClient
import reactor.netty.http.client.HttpClient
import java.time.Duration
import java.util.concurrent.TimeUnit

private const val CONNECT_TIMEOUT_MILLIS = 5000
private const val RESPONSE_TIMEOUT_SECONDS = 60L

@Configuration
class WebClientConfig {

    @Bean
    fun webClientBuilder(): WebClient.Builder {
        val httpClient = HttpClient.create()
            .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, CONNECT_TIMEOUT_MILLIS)
            .responseTimeout(Duration.ofSeconds(RESPONSE_TIMEOUT_SECONDS))
            .doOnConnected { conn ->
                conn.addHandlerLast(
                    ReadTimeoutHandler(RESPONSE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                )
                conn.addHandlerLast(
                    WriteTimeoutHandler(RESPONSE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                )
            }

        return WebClient.builder()
            .clientConnector(ReactorClientHttpConnector(httpClient))
    }
}
