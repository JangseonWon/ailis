package com.idrsys.ailis.fobase.application.dto.request.ai

data class AiChatRequest(
    val message: String,
    val history: List<AiMessage> = emptyList(),
    val userContext: Map<String, Any?> = emptyMap(),
)

data class AiMessage(
    val role: String,
    val content: String,
)
