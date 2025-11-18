package com.idrsys.reactive.config

import com.idrsys.reactive.exception.ReactiveGlobalExceptionHandler
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Reactive 전역 예외 처리 설정 속성
 */
@ConfigurationProperties(prefix = "comm-on.reactive.exception-handler")
data class ReactiveExceptionProperties(
    var enabled: Boolean = true
)

/**
 * Auto-configuration for Reactive Exception Handling.
 *
 * This configuration is automatically loaded via AutoConfiguration.imports.
 * It registers the global exception handler for RFC 9457 compliant error responses.
 *
 * Registered Beans:
 * - ReactiveGlobalExceptionHandler: Global exception handler with ProblemDetail support
 */
@Configuration
@EnableConfigurationProperties(ReactiveExceptionProperties::class)
@ConditionalOnProperty(
    prefix = "comm-on.reactive.exception-handler",
    name = ["enabled"],
    havingValue = "true"
)
class ReactiveExceptionAutoConfiguration {

    /**
     * Register ReactiveGlobalExceptionHandler bean.
     *
     * Provides:
     * - RFC 9457 (Problem Details for HTTP APIs) compliant error responses
     * - Suspend function-based handlers for reactive environments
     * - Comprehensive exception coverage
     */
    @Bean
    @ConditionalOnMissingBean
    fun reactiveGlobalExceptionHandler(): ReactiveGlobalExceptionHandler {
        return ReactiveGlobalExceptionHandler()
    }
}
