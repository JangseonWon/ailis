package com.idrsys.ailis.fobase.adapter.external

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.fobase.application.dto.request.ai.AiChatRequest
import com.idrsys.ailis.fobase.application.dto.response.AiChatResponse
import com.idrsys.ailis.fobase.infrastructure.config.ClaudeApiConfig
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Component
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider
import software.amazon.awssdk.core.SdkBytes
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelRequest

private val log = KotlinLogging.logger {}

@Component
class ClaudeApiClient(
    private val config: ClaudeApiConfig,
    private val objectMapper: ObjectMapper,
) {
    private val client: BedrockRuntimeClient = BedrockRuntimeClient.builder()
        .region(Region.of(config.region))
        .credentialsProvider(DefaultCredentialsProvider.create())
        .build()

    private val baseSystemPrompt: String = run {
        val knowledge = objectMapper.readTree(ClassPathResource("ai-knowledge.json").inputStream)
        val base = knowledge["systemPrompt"].asText()
        val menus = knowledge["menus"].joinToString("\n") { menu ->
            "- [${menu["name"].asText()}] (${menu["path"].asText()}): ${menu["description"].asText()}"
        }
        val faq = knowledge["faq"].joinToString("\n") { item ->
            "Q: ${item["question"].asText()}\nA: ${item["answer"].asText()}"
        }
        val guidelines = knowledge["guidelines"].joinToString("\n") { "- ${it.asText()}" }
        val userContextFields = knowledge["userContextFields"]?.joinToString("\n") { field ->
            "- ${field["field"].asText()}: ${field["description"].asText()}"
        } ?: ""
        """
            $base

            ## AILIS 포털 주요 기능
            $menus

            ## 자주 묻는 질문
            $faq

            ## 안내 원칙
            $guidelines

            ## 사용자 컨텍스트 필드 설명
            $userContextFields
        """.trimIndent()
    }

    private val allowedContextKeys = setOf(
        "frgnAcctYn", "excelReqProcCd", "custNm", "useLangCd", "natnCd", "spcmPickupMethodCd"
    )

    private fun buildSystemPrompt(userContext: Map<String, Any?>): String {
        if (userContext.isEmpty()) return baseSystemPrompt
        val contextInfo = userContext
            .filter { it.key in allowedContextKeys }
            .map { "${it.key}=${it.value.toString().replace(Regex("[\\r\\n]"), "").take(50)}" }
            .joinToString(", ")
        if (contextInfo.isEmpty()) return baseSystemPrompt
        return "$baseSystemPrompt\n\n## 현재 사용자 정보\n$contextInfo"
    }

    suspend fun chat(request: AiChatRequest): AiChatResponse = withContext(Dispatchers.IO) {
        val messages = request.history.map {
            ClaudeMessage(role = it.role, content = it.content)
        } + ClaudeMessage(role = "user", content = request.message)

        val body = ClaudeRequest(
            anthropicVersion = "bedrock-2023-05-31",
            maxTokens = config.maxTokens,
            system = buildSystemPrompt(request.userContext),
            messages = messages,
        )

        log.debug { "Bedrock Claude API 요청: message=${request.message}" }

        val jsonBody = objectMapper.writeValueAsString(body)

        val invokeRequest = InvokeModelRequest.builder()
            .modelId(config.modelId)
            .contentType("application/json")
            .accept("application/json")
            .body(SdkBytes.fromUtf8String(jsonBody))
            .build()

        val response = client.invokeModel(invokeRequest)
        val responseBody = response.body().asUtf8String()
        val claudeResponse = objectMapper.readValue(responseBody, ClaudeResponse::class.java)

        val answer = claudeResponse.content.firstOrNull()?.text ?: "답변을 가져올 수 없습니다."
        AiChatResponse(answer = answer)
    }

    private data class ClaudeRequest(
        @JsonProperty("anthropic_version") val anthropicVersion: String,
        @JsonProperty("max_tokens") val maxTokens: Int,
        val system: String,
        val messages: List<ClaudeMessage>,
    )

    private data class ClaudeMessage(
        val role: String,
        val content: String,
    )

    private data class ClaudeResponse(
        val content: List<ClaudeContent>,
    )

    private data class ClaudeContent(
        val type: String,
        val text: String,
    )
}
