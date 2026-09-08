package com.gcgenome.alis.service.configuration

import org.jsoup.Jsoup
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class JsoupClientConfig(val alisConfigParams : AlisConfigParams) {
    @Bean
    fun client() = Jsoup.connect(alisConfigParams.url)
}