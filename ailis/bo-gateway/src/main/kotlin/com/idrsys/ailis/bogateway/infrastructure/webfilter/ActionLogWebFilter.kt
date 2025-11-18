package com.idrsys.ailis.bogateway.infrastructure.webfilter

import com.idrsys.ailis.bogateway.infrastructure.dto.ActionLogDto
import com.idrsys.ailis.bogateway.infrastructure.dto.LoginAdmin
import com.idrsys.event.kafka.producer.ReactiveEventProducer
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.reactor.awaitSingleOrNull
import kotlinx.coroutines.reactor.mono
import org.springframework.core.Ordered
import org.springframework.security.core.Authentication
import org.springframework.stereotype.Component
import org.springframework.web.server.ServerWebExchange
import org.springframework.web.server.WebFilter
import org.springframework.web.server.WebFilterChain
import reactor.core.publisher.Mono

@Component
class ActionLogWebFilter : WebFilter, Ordered {
    private val log = KotlinLogging.logger {}

    companion object {
        private const val PAGE_URL_HEADER = "pageurl"
        private const val ROUTING_KEY = "active-log.api-called"
    }

    override fun filter(exchange: ServerWebExchange, chain: WebFilterChain): Mono<Void> = mono {
        val request = exchange.request

        val pageUrl = request.headers.getFirst(PAGE_URL_HEADER)

        val authentication = exchange.getPrincipal<Authentication>().awaitSingleOrNull()
        val authUser = if (authentication?.isAuthenticated == true) {
            authentication.details as LoginAdmin
        } else null

        if (!pageUrl.isNullOrBlank()) {
            val clientIp = exchange.request.remoteAddress?.address?.hostAddress ?: ""

            // Request Body가 없는 경우 (GET 등)
            val reqParam = if (request.queryParams.isNotEmpty())
                request.queryParams.toString()
            else
                null

            val actionLog = ActionLogDto(
                pageUrl = pageUrl,
                requestUrl = request.path.value(),
                apiMethod = request.method.name(),
                reqParam = reqParam,
                accessIpAddr = clientIp,
                reqUser = authUser?.authAdmin?.adminId ?: "UNKNOWN"
            )

            try {
                ReactiveEventProducer.coPubEvent(ROUTING_KEY, null, actionLog)
                log.debug { "Action log published: pageUrl=${actionLog.pageUrl}, requestUrl=${actionLog.requestUrl}" }
            } catch (error: Exception) {
                log.warn { "Failed to publish action log: ${error.message}" }
            }
        }
    }.then(chain.filter(exchange))

    override fun getOrder(): Int = Ordered.LOWEST_PRECEDENCE - 100 // 보안 필터 이후에 실행
}
