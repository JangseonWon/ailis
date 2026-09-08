package com.idrsys.ailis.exgateway.infrastructure.security

import com.idrsys.ailis.exgateway.application.required.external.SalesServicePort
import com.idrsys.ailis.exgateway.infrastructure.config.LimsProperties
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.reactor.mono
import org.springframework.core.annotation.Order
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import org.springframework.web.server.ServerWebExchange
import org.springframework.web.server.WebFilter
import org.springframework.web.server.WebFilterChain
import reactor.core.publisher.Mono

private val logger = KotlinLogging.logger {}

@Component
@Order(1)
class ApiKeyAuthenticationFilter(
    private val salesServicePort: SalesServicePort,
    private val limsProperties: LimsProperties
) : WebFilter {

    companion object {
        const val AUTHORIZATION_HEADER = "Authorization"
        const val CLIENT_INFO_ATTRIBUTE = "clientInfo"
        private val EXCLUDED_PATHS = listOf("/actuator", "/health", "/api-docs", "/swagger-ui", "/webjars", "/doc")
    }

    override fun filter(exchange: ServerWebExchange, chain: WebFilterChain): Mono<Void> {
        val path = exchange.request.uri.path

        // Skip authentication for excluded paths and CORS preflight
        if (EXCLUDED_PATHS.any { path.startsWith(it) }) {
            return chain.filter(exchange)
        }
        if (exchange.request.method == HttpMethod.OPTIONS) {
            return chain.filter(exchange)
        }

        // Only apply to /labs/** and /api/** endpoints
        if (!path.startsWith("/labs") &&
            !path.startsWith("/api") &&
            !path.startsWith("/samples")
            ) {
            return chain.filter(exchange)
        }

        // bypassMode 활성화 시 LIMS 경로는 인증 없이 통과 (개발/테스트 목적)
        if (limsProperties.bypassMode && path.startsWith("/api/lims")) {
            logger.warn { "[LIMS bypass] Skipping auth for path: $path" }
            exchange.attributes[CLIENT_INFO_ATTRIBUTE] = ClientInfo(
                apiKey = "BYPASS",
                organizationSerial = "LIMS",
                organizationName = "BYPASS",
                custMstId = "BYPASS"
            )
            return chain.filter(exchange)
        }

        val authHeader = exchange.request.headers.getFirst(AUTHORIZATION_HEADER)

        if (authHeader.isNullOrBlank()) {
            logger.warn { "Missing Authorization header for path: $path" }
            return handleUnauthorized(exchange, "Missing Authorization header")
        }

        val apiKey = if (isPartnerApiPath(path)) {
            if (authHeader.startsWith("Bearer ", ignoreCase = true)) authHeader.substring(7).trim()
            else authHeader.trim()
        } else {
            if (!authHeader.startsWith("Bearer ", ignoreCase = true)) {
                logger.warn { "Invalid Authorization header format for path: $path" }
                return handleUnauthorized(exchange, "Missing or Invalid Authorization header format")
            }
            authHeader.substring(7).trim()
        }

        if (apiKey.isNullOrBlank()) {
            logger.warn { "Missing API Key for path: $path" }
            return handleUnauthorized(exchange, "Missing API Key")
        }

        // Validate API Key through sales-service
        return mono {
            val clientInfo = validateAndExtractClientInfo(apiKey)
            if (clientInfo == null) {
                logger.warn { "Invalid API Key for path: $path" }
                return@mono handleUnauthorized(exchange, "Invalid API Key")
            }

            // Store client info in exchange attributes for later use
            exchange.attributes[CLIENT_INFO_ATTRIBUTE] = clientInfo

            chain.filter(exchange)
        }.flatMap { it }
    }

    private suspend fun validateAndExtractClientInfo(apiKey: String): ClientInfo? {
        // sales-service Inner API 호출
        val response = salesServicePort.validateAuthKey(apiKey)
            ?: return null

        // 거래처 상태 검증 (이미 service에서 했지만 이중 체크)
        if (response.custStatCd != "CSST_N") {
            logger.warn { "Invalid customer state: custCd=${response.custCd}" }
            return null
        }

        return ClientInfo(
            apiKey = apiKey,
            organizationSerial = response.custCd,
            organizationName = response.custNm,
            custMstId = response.custMstId
        )
    }

    private fun isPartnerApiPath(path: String) =
        path.startsWith("/api") || path.startsWith("/samples")

    private fun handleUnauthorized(exchange: ServerWebExchange, message: String): Mono<Void> {
        exchange.response.statusCode = HttpStatus.UNAUTHORIZED
        exchange.response.headers.add("Content-Type", "application/json")
        val body = """{"message":"Unauthorized","reason":"$message"}"""
        val buffer = exchange.response.bufferFactory().wrap(body.toByteArray())
        return exchange.response.writeWith(Mono.just(buffer))
    }

    data class ClientInfo(
        val apiKey: String,
        val organizationSerial: String,
        val organizationName: String,
        val custMstId: String
    )
}
