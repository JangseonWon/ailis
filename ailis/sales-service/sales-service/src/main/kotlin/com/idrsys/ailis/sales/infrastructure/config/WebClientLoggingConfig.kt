package com.idrsys.ailis.sales.infrastructure.config

import org.slf4j.LoggerFactory
import org.springframework.boot.web.reactive.function.client.WebClientCustomizer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.reactive.function.client.ClientRequest
import org.springframework.web.reactive.function.client.ExchangeFilterFunction

@Configuration
class WebClientLoggingConfig {

    companion object {
        private val logger = LoggerFactory.getLogger(WebClientLoggingConfig::class.java)
        private const val URL_LOG_LIMIT = 300
    }

    @Bean
    fun errorLoggingWebClientCustomizer() = WebClientCustomizer { builder ->
        builder.filter(errorLoggingFilter())
    }

    private fun errorLoggingFilter() = ExchangeFilterFunction { request, next ->
        next.exchange(request)
            .doOnNext { response ->
                val status = response.statusCode()
                if (status.isError) {
                    val message = "inner call status={} method={} urlLen={} url={}"
                    val method = request.method()
                    val urlLength = request.url().toString().length
                    val url = abbreviate(request)
                    if (status.is4xxClientError) {
                        logger.warn(message, status.value(), method, urlLength, url)
                    } else {
                        logger.error(message, status.value(), method, urlLength, url)
                    }
                }
            }
            .doOnError { ex ->
                logger.error(
                    "inner call failed method={} urlLen={} url={} cause={}",
                    request.method(),
                    request.url().toString().length,
                    abbreviate(request),
                    ex.toString()
                )
                if (logger.isDebugEnabled) {
                    logger.debug(
                        "inner call failed stack method={} url={}",
                        request.method(),
                        abbreviate(request),
                        ex
                    )
                }
            }
    }

    private fun abbreviate(request: ClientRequest): String {
        val url = request.url().toString()
        return if (url.length <= URL_LOG_LIMIT) url else url.take(URL_LOG_LIMIT) + "...(${url.length}B)"
    }
}
