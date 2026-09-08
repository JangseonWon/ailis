package com.idrsys.ailis.datacoll.adapter.external

import com.idrsys.ailis.datacoll.application.required.external.ReqLimsServicePort
import com.idrsys.ailis.datacoll.domain.model.lims.LimsApplyUpdateCommand
import com.idrsys.ailis.datacoll.domain.model.lims.LimsDraftItemInfo
import com.idrsys.ailis.datacoll.domain.model.lims.LimsFailLogSaveCommand
import com.idrsys.ailis.datacoll.domain.model.lims.LimsSendRule
import com.idrsys.ailis.datacoll.infrastructure.config.AppConfig
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody
import org.springframework.web.reactive.function.client.awaitBodyOrNull

/**
 * req-service LIMS 관련 Inner API Client
 */
@Component
class ReqLimsServiceClient(
    webClientBuilder: WebClient.Builder,
    serviceEndpointList: AppConfig.ServiceEndpointList
) : ReqLimsServicePort {

    private val log = KotlinLogging.logger {}

    private val client = webClientBuilder
        .codecs { it.defaultCodecs().maxInMemorySize(1024 * 1024 * 10) } // 10MB
        .baseUrl(
            serviceEndpointList.services.find { it.name == "req-service" }?.endPoint
                ?: throw IllegalStateException("req-service endpoint가 설정되지 않았습니다")
        ).build()

    override fun getLimsDraftItems(tstReqDt: String?): Flow<LimsDraftItemInfo> {
        log.debug { "req-service LIMS 미전송 검사항목 조회 (tstReqDt=$tstReqDt)" }

        return client.get()
            .uri { builder ->
                builder.path("/api/inner/rbs/tst-items/lims-draft")
                if (tstReqDt != null) builder.queryParam("tstReqDt", tstReqDt)
                builder.build()
            }
            .retrieve()
            .bodyToFlux(LimsDraftItemInfo::class.java)
            .asFlow()
    }

    override suspend fun bulkUpdateLimsApplyCd(command: LimsApplyUpdateCommand) {
        log.debug { "req-service LIMS 적용 코드 벌크 업데이트: ${command.updates.size}건" }

        client.patch()
            .uri("/api/inner/rbs/tst-items/lims-apply")
            .header("X-Updater", "BATCH")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(command)
            .retrieve()
            .awaitBodyOrNull<Unit>()

        log.debug { "req-service LIMS 적용 코드 벌크 업데이트 완료" }
    }

    override suspend fun getLimsDraftItemsByIds(tstItemIds: List<String>): List<LimsDraftItemInfo> {
        log.debug { "req-service LIMS 재전송 대상 검사항목 조회: ${tstItemIds.size}건" }

        return client.post()
            .uri("/api/inner/rbs/tst-items/lims-draft-by-ids")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(tstItemIds)
            .retrieve()
            .awaitBody<List<LimsDraftItemInfo>>()
    }

    override suspend fun saveLimsFailLogs(commands: List<LimsFailLogSaveCommand>) {
        if (commands.isEmpty()) return
        log.debug { "req-service LIMS 전송 실패 로그 저장: ${commands.size}건" }

        client.post()
            .uri("/api/inner/rbs/lims-fail-logs")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(commands)
            .retrieve()
            .awaitBodyOrNull<Unit>()
    }

    override suspend fun getLimsSendRules(): List<LimsSendRule> {
        log.debug { "req-service LIMS 전송 규칙 조회" }

        return client.get()
            .uri("/api/inner/rbs/lims-send-rules")
            .retrieve()
            .awaitBody<List<LimsSendRule>>()
    }
}
