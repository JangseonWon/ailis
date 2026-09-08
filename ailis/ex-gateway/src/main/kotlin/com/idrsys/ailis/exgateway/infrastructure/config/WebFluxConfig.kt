package com.idrsys.ailis.exgateway.infrastructure.config

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.context.annotation.Configuration
import org.springframework.http.MediaType
import org.springframework.http.codec.ServerCodecConfigurer
import org.springframework.http.codec.json.Jackson2JsonDecoder
import org.springframework.http.codec.json.Jackson2JsonEncoder
import org.springframework.web.reactive.config.WebFluxConfigurer

@Configuration
class WebFluxConfig(
    private val objectMapper: ObjectMapper
) : WebFluxConfigurer {
    override fun configureHttpMessageCodecs(configurer: ServerCodecConfigurer) {
        configurer.defaultCodecs().maxInMemorySize(10 * 1024 * 1024) // 10MB

        val customMediaTypes = arrayOf(
            MediaType.APPLICATION_JSON,
            MediaType.parseMediaType("application/vnd.request.v1"),
            MediaType.parseMediaType("application/vnd.request.v1+json"),
            MediaType.parseMediaType("application/vnd.request.v2+json"),
            MediaType.parseMediaType("application/vnd.report.v1")
        )

        configurer.customCodecs().register(
            Jackson2JsonEncoder(objectMapper, *customMediaTypes)
        )
        configurer.customCodecs().register(
            Jackson2JsonDecoder(objectMapper, *customMediaTypes)
        )
    }
}
