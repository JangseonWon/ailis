package com.idrsys.ailis.fobase.infrastructure.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties(prefix = "claude.api")
class ClaudeApiConfig {
    var region: String = "ap-northeast-2"
    var modelId: String = "global.anthropic.claude-haiku-4-5-20251001-v1:0"
    var maxTokens: Int = 1024
}
