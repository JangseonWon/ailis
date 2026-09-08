package com.gcgenome.alis.service.teams

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class TeamsConfig {
    @Bean
    fun teamsWebhookClient(
        @Value("\${teams.webhook.url:}") webhookUrl: String
    ): TeamsWebhookClient = TeamsWebhookClient(webhookUrl)
}
