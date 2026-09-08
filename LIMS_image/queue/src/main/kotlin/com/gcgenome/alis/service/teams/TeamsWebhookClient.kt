package com.gcgenome.alis.service.teams

import com.greencross.lims.jandiwebhook.dto.ConnectInfo
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.web.client.RestOperations
import org.springframework.web.client.RestTemplate
import java.io.IOException
import java.net.URI

class TeamsWebhookClient internal constructor(
    private val webhookUrl: String,
    private val restOperations: RestOperations
) {
    constructor(webhookUrl: String) : this(webhookUrl, restTemplate())

    @Throws(IOException::class)
    fun send(source: String, title: String, details: List<ConnectInfo>) {
        if (webhookUrl.isBlank()) return
        try {
            restOperations.postForEntity(
                URI.create(webhookUrl),
                payload(source, title, details),
                Void::class.java
            )
        } catch (exception: RuntimeException) {
            throw IOException("Microsoft Teams webhook notification failed", exception)
        }
    }

    internal fun payload(source: String, title: String, details: List<ConnectInfo>): Map<String, Any?> {
        val body = mutableListOf<Map<String, Any?>>(textBlock(title, true))
        details.forEach { detail ->
            val items = mutableListOf<Map<String, Any?>>(textBlock(detail.title(), true))
            if (!detail.description().isNullOrBlank()) items += textBlock(detail.description(), false)
            body += linkedMapOf("type" to "Container", "separator" to true, "items" to items)
        }

        val content = linkedMapOf<String, Any?>(
            "\$schema" to "http://adaptivecards.io/schemas/adaptive-card.json",
            "type" to "AdaptiveCard",
            "version" to "1.2",
            "body" to body
        )
        val attachment = linkedMapOf<String, Any?>(
            "contentType" to ADAPTIVE_CARD_CONTENT_TYPE,
            "contentUrl" to null,
            "content" to content
        )
        return linkedMapOf(
            "type" to "message",
            "source" to source,
            "attachments" to listOf(attachment)
        )
    }

    private fun textBlock(text: String?, bold: Boolean): MutableMap<String, Any?> = linkedMapOf<String, Any?>(
        "type" to "TextBlock",
        "text" to (text ?: ""),
        "wrap" to true
    ).also { block -> if (bold) block["weight"] = "Bolder" }

    companion object {
        private const val ADAPTIVE_CARD_CONTENT_TYPE = "application/vnd.microsoft.card.adaptive"

        private fun restTemplate(): RestTemplate {
            val requestFactory = SimpleClientHttpRequestFactory().apply {
                setConnectTimeout(5_000)
                setReadTimeout(20_000)
            }
            return RestTemplate(requestFactory)
        }
    }
}
