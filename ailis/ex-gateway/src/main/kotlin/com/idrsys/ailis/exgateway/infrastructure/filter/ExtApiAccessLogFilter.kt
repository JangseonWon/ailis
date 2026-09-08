package com.idrsys.ailis.exgateway.infrastructure.filter

import com.idrsys.ailis.exgateway.application.dto.inner.ExtApiLogSaveCommand
import com.idrsys.ailis.exgateway.application.required.external.ReqServicePort
import com.idrsys.ailis.exgateway.infrastructure.security.ApiKeyAuthenticationFilter
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.reactivestreams.Publisher
import org.springframework.core.annotation.Order
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.core.io.buffer.DataBufferUtils
import org.springframework.http.MediaType
import org.springframework.http.server.reactive.ServerHttpRequestDecorator
import org.springframework.http.server.reactive.ServerHttpResponseDecorator
import org.springframework.stereotype.Component
import org.springframework.web.server.ServerWebExchange
import org.springframework.web.server.WebFilter
import org.springframework.web.server.WebFilterChain
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import java.time.LocalDateTime
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

private val logger = KotlinLogging.logger {}

@Component
@Order(2)
class ExtApiAccessLogFilter(
    private val reqServicePort: ReqServicePort
) : WebFilter {

    companion object {
        // /api/lims/{items|reports|files}/{tstReqDtNo}/{tstCd}/...
        private val LIMS_PATH_REGEX = Regex("/api/lims/[^/]+/([^/]+)/([^/]+).*")
        // /labs/requests/{labsServiceSerial}/{labsSampleSerial}
        private val LABS_PATH_REGEX = Regex("/labs/requests/([^/]+)/([^/]+).*")
        // /api/samples/{sample-serial}/requests/{request-serial}
        private val PARTNER_PATH_REGEX = Regex("/api/samples/([^/]+)/requests/([^/]+).*")

        private val LOG_PATH_PREFIXES = listOf("/api/lims/", "/labs/requests/", "/labs/organizations/", "/api/samples/", "/api/requests")
        private val logScope = CoroutineScope(Dispatchers.IO)
    }

    override fun filter(exchange: ServerWebExchange, chain: WebFilterChain): Mono<Void> {
        val path = exchange.request.uri.path
        if (LOG_PATH_PREFIXES.none { path.startsWith(it) }) {
            return chain.filter(exchange)
        }
        // 거래처 API는 PUT(등록/수정)만 로깅
        if (path.startsWith("/labs/organizations/") && exchange.request.method.name() != "PUT") {
            return chain.filter(exchange)
        }

        val startTime = System.currentTimeMillis()
        val reqDtime = LocalDateTime.now()
        val capturedReqBody = AtomicReference<String?>()
        val capturedResBody = AtomicReference<String?>()
        val logSaved = AtomicBoolean(false)

        val saveLog = {
            if (logSaved.compareAndSet(false, true)) {
                val duration = System.currentTimeMillis() - startTime
                val resStatus = exchange.response.statusCode?.value() ?: 0
                val clientInfo = exchange.attributes[ApiKeyAuthenticationFilter.CLIENT_INFO_ATTRIBUTE]
                    as? ApiKeyAuthenticationFilter.ClientInfo
                val (tstReqDtNo, tstCd) = parsePathIdentifiers(path)

                val command = ExtApiLogSaveCommand(
                    logId = UUID.randomUUID().toString(),
                    ifType = resolveIfType(path, exchange),
                    reqDtime = reqDtime,
                    httpMethod = exchange.request.method.name(),
                    reqPath = path,
                    tstReqDtNo = tstReqDtNo,
                    tstCd = tstCd,
                    reqBody = capturedReqBody.get(),
                    resStatus = resStatus,
                    resBody = capturedResBody.get(),
                    durationMs = duration,
                    custCd = clientInfo?.organizationSerial,
                    traceId = UUID.randomUUID().toString()
                )

                logScope.launch {
                    try {
                        reqServicePort.saveExtApiLog(command)
                    } catch (e: Exception) {
                        logger.warn(e) { "Failed to save ext api log: path=$path status=$resStatus" }
                    }
                }
            }
        }

        val isJson = exchange.request.headers.contentType?.let {
            it.isCompatibleWith(MediaType.APPLICATION_JSON) ||
                it.subtype.endsWith("+json", ignoreCase = true)
        } ?: false

        val decoratedRequest = if (isJson) {
            object : ServerHttpRequestDecorator(exchange.request) {
                override fun getBody(): Flux<DataBuffer> {
                    return DataBufferUtils.join(super.getBody()).flatMapMany { buf ->
                        val bytes = ByteArray(buf.readableByteCount())
                        try {
                            buf.read(bytes)
                            val charset = exchange.request.headers.contentType?.charset ?: Charsets.UTF_8
                            capturedReqBody.set(String(bytes, charset))
                        } catch (e: Exception) {
                            logger.warn(e) { "Failed to capture request body: $path" }
                        } finally {
                            DataBufferUtils.release(buf)
                        }
                        val factory = exchange.response.bufferFactory()
                        Flux.just(factory.wrap(bytes))
                    }
                }
            }
        } else {
            exchange.request
        }

        val decoratedResponse = object : ServerHttpResponseDecorator(exchange.response) {
            override fun writeWith(body: Publisher<out DataBuffer>): Mono<Void> {
                return super.writeWith(
                    Flux.from(body).doOnNext { buffer ->
                        try {
                            val readableCount = buffer.readableByteCount()
                            if (readableCount > 0) {
                                val bytes = ByteArray(readableCount)
                                val readPos = buffer.readPosition()
                                buffer.read(bytes)
                                buffer.readPosition(readPos)
                                capturedResBody.set(String(bytes, Charsets.UTF_8))
                            }
                        } catch (e: Exception) {
                            logger.warn(e) { "Failed to capture response body: $path" }
                        }
                    }
                ).doFinally { saveLog() }
            }
        }

        return chain.filter(exchange.mutate().request(decoratedRequest).response(decoratedResponse).build())
            .doFinally { saveLog() }
    }

    private fun resolveIfType(path: String, exchange: ServerWebExchange): String {
        return when {
            path.startsWith("/api/lims/") -> "LIMS"
            path.startsWith("/labs/organizations/") -> "LABS_ORG"
            path.startsWith("/labs/") -> "LABS"
            else -> {
                val contentType = exchange.request.headers.contentType?.toString() ?: ""
                if (contentType.contains("vnd.request.v2")) "PARTNER_V2" else "PARTNER_V1"
            }
        }
    }

    private fun parsePathIdentifiers(path: String): Pair<String?, String?> {
        if (path.startsWith("/api/lims/files/")) return Pair(null, null)
        LIMS_PATH_REGEX.find(path)?.let { return Pair(it.groupValues[1], it.groupValues[2]) }
        // LABS: group1=serviceSerial(→tstCd), group2=sampleSerial(→tstReqDtNo)
        LABS_PATH_REGEX.find(path)?.let { return Pair(it.groupValues[2], it.groupValues[1]) }
        PARTNER_PATH_REGEX.find(path)?.let { return Pair(it.groupValues[1], it.groupValues[2]) }
        return Pair(null, null)
    }
}
