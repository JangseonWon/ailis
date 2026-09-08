package com.idrsys.ailis.exgateway.infrastructure.config

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType
import io.swagger.v3.oas.annotations.security.SecurityScheme
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.security.SecurityRequirement
import io.swagger.v3.oas.models.servers.Server
import org.springdoc.core.models.GroupedOpenApi
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "API Key"
)
class OpenApiConfig {

    @Value("\${app.openapi.server-url:}")
    private lateinit var serverUrl: String

    @Bean
    fun openAPI(): OpenAPI {
        val api = OpenAPI()
            .addSecurityItem(SecurityRequirement().addList("bearerAuth"))
        if (serverUrl.isNotBlank()) {
            api.servers(listOf(Server().url(serverUrl)))
        }
        return api
    }

    @Bean
    fun limsApi(): GroupedOpenApi {
        return GroupedOpenApi.builder()
            .group("LIMS API")
            .pathsToMatch("/api/lims/**")
            .build()
    }

    @Bean
    fun imedApi(): GroupedOpenApi {
        return GroupedOpenApi.builder()
            .group("I-MED API")
            .pathsToMatch("/api/imed/**")
            .build()
    }
}
