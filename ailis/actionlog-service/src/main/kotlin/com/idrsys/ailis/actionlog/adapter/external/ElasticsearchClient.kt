package com.idrsys.ailis.actionlog.adapter.external

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.actionlog.application.dto.BulkIndexResult
import com.idrsys.ailis.actionlog.application.dto.EnrichedActionLog
import com.idrsys.ailis.actionlog.application.required.external.ActionLogIndexPort
import com.idrsys.ailis.actionlog.infrastructure.config.AppConfig
import com.idrsys.ailis.actionlog.infrastructure.resilience.ResilientExecutorFactory
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.boot.autoconfigure.web.reactive.function.client.WebClientSsl
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.bodyToMono

@Component
class ElasticsearchClient(
    webClientBuilder: WebClient.Builder,
    webClientSsl: WebClientSsl,
    executorFactory: ResilientExecutorFactory,
    private val properties: AppConfig.ElasticsearchProperties,
    private val objectMapper: ObjectMapper,
) : ActionLogIndexPort {

    private val executor = executorFactory.create(RESILIENCE_NAME)

    private val client = webClientBuilder
        .baseUrl(properties.endpoint)
        // ES는 자체 서명 CA를 쓰므로 http_ca.crt를 신뢰하도록 트러스트스토어를 지정한다.
        // 인증서 검증을 끄는 방식은 쓰지 않는다.
        .apply(webClientSsl.fromBundle(SSL_BUNDLE))
        .defaultHeaders { it.setBasicAuth(properties.username, properties.password) }
        .build()

    override suspend fun bulkIndex(actionLogs: List<EnrichedActionLog>): BulkIndexResult {
        if (actionLogs.isEmpty()) return BulkIndexResult(0, 0, emptyList())

        val body = toNdjson(actionLogs)

        val response = executor.execute {
            client.post()
                .uri("/{alias}/_bulk", properties.writeAlias)
                .contentType(MediaType.APPLICATION_NDJSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono<BulkResponse>()
                .awaitSingle()
        }

        // ES는 보낸 액션 하나당 결과 하나를 돌려준다. 개수가 어긋나면 어느 문서가 처리됐는지 알 수 없으므로,
        // 성공으로 오인해 ack하는 일이 없도록 실패로 끝낸다.
        check(response.items.size == actionLogs.size) {
            "ES bulk 응답 개수 불일치: 요청 ${actionLogs.size}건, 응답 ${response.items.size}건"
        }

        return classify(actionLogs, response)
    }

    /**
     * bulk 본문은 "액션 줄 + 문서 줄"을 번갈아 놓고 각 줄을 개행으로 끝내는 NDJSON이다.
     * 계정이 append-only라 덮어쓰기(index)는 못 쓰고 create만 가능하다.
     */
    internal fun toNdjson(actionLogs: List<EnrichedActionLog>): String = buildString {
        actionLogs.forEach { actionLog ->
            append(objectMapper.writeValueAsString(mapOf("create" to mapOf("_id" to actionLog.documentId))))
            append('\n')
            append(objectMapper.writeValueAsString(ActionLogDocument.from(actionLog)))
            append('\n')
        }
    }

    /**
     * bulk 응답의 items는 요청한 순서를 그대로 지킨다. 응답에 담긴 _id를 쓰지 않고 순서로 짝지어야,
     * create 결과가 통째로 빠진 항목도 어느 문서인지 알 수 있다.
     * ID로 짝지으면 그런 항목이 "어느 문서에도 해당되지 않는 실패"가 되어 재시도 대상에서 조용히 사라진다.
     */
    internal fun classify(actionLogs: List<EnrichedActionLog>, response: BulkResponse): BulkIndexResult {
        var succeeded = 0
        var alreadyExists = 0
        val failures = mutableListOf<BulkIndexResult.Failure>()

        actionLogs.forEachIndexed { index, actionLog ->
            val result = response.items[index].create
            when {
                result == null ->
                    failures += BulkIndexResult.Failure(actionLog.documentId, 0, "create 결과가 응답에 없음")
                result.status == CONFLICT -> alreadyExists++
                result.status in SUCCESS_STATUSES -> succeeded++
                else -> failures += BulkIndexResult.Failure(
                    documentId = actionLog.documentId,
                    status = result.status,
                    reason = result.error?.reason,
                )
            }
        }

        return BulkIndexResult(succeeded, alreadyExists, failures)
    }

    companion object {
        private const val SSL_BUNDLE = "elasticsearch"

        // base-service와 이름을 분리해야 ES 장애가 사용자 조회까지 막지 않는다.
        private const val RESILIENCE_NAME = "elasticsearch"
        private const val CONFLICT = 409
        private val SUCCESS_STATUSES = 200..299
    }
}
