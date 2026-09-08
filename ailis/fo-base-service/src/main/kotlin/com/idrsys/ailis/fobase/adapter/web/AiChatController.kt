package com.idrsys.ailis.fobase.adapter.web

import com.idrsys.ailis.fobase.adapter.external.ClaudeApiClient
import com.idrsys.ailis.fobase.application.dto.request.ai.AiChatRequest
import com.idrsys.ailis.fobase.application.dto.response.AiChatResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/ai")
@Tag(name = "AiChatController", description = "AI 도우미 Controller")
class AiChatController(
    private val claudeApiClient: ClaudeApiClient,
) {
    @PostMapping("/chat")
    suspend fun chat(@RequestBody request: AiChatRequest): AiChatResponse {
        return claudeApiClient.chat(request)
    }
}
