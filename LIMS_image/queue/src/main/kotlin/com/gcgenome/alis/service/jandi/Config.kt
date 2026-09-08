package com.gcgenome.alis.service.jandi

import com.greencross.lims.jandiwebhook.JandiWebhook
import com.greencross.lims.jandiwebhook.Webhook
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@ConfigurationProperties(prefix = "webhook")
@Configuration
class Config {
    lateinit var url: Map<String, String>

    @Bean
    fun webhooks(): Map<String, Webhook> {
        return url.map { it.key to JandiWebhook(it.value) }.toMap()
    }
}