package com.idrsys.reactive.config

import com.idrsys.reactive.resolver.JwtAuthorizationArgumentResolver
import com.idrsys.web.jwt.JwtProvider
import com.idrsys.web.jwt.JwtTokenProvider
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication.Type
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.reactive.config.WebFluxConfigurer
import org.springframework.web.reactive.result.method.annotation.ArgumentResolverConfigurer

/**
 * Reactive WebFlux 설정 속성
 */
@ConfigurationProperties(prefix = "comm-on.reactive.webflux-config")
data class WebfluxProperties(
    var enabled: Boolean = true
)

/**
 * Auto-configuration for WebFlux settings.
 *
 * This configuration is automatically loaded via AutoConfiguration.imports.
 * It registers JwtProvider and custom argument resolvers.
 */
@Configuration
@EnableConfigurationProperties(WebfluxProperties::class)
@ConditionalOnProperty(
    prefix = "comm-on.reactive.webflux-config",
    name = ["enabled"],
    havingValue = "true"
)
@ConditionalOnWebApplication(type = Type.REACTIVE)
class WebfluxAutoConfiguration() : WebFluxConfigurer {
    @Value("\${jwt.secretkey}")
    private val jwtSecretKey: String =""

    @Bean
    fun jwtProvider(): JwtProvider = JwtTokenProvider(jwtSecretKey)

    override fun configureArgumentResolvers(configurer: ArgumentResolverConfigurer) {
        configurer.addCustomResolver(JwtAuthorizationArgumentResolver(jwtProvider()))
    }
}
