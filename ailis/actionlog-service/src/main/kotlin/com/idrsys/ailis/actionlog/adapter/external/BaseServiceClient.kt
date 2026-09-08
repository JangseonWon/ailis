package com.idrsys.ailis.actionlog.adapter.external

import com.idrsys.ailis.actionlog.application.dto.UserSummary
import com.idrsys.ailis.actionlog.application.required.external.UserPort
import com.idrsys.ailis.actionlog.infrastructure.config.AppConfig
import com.idrsys.ailis.actionlog.infrastructure.resilience.ResilientExecutorFactory
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.bodyToFlux

@Component
class BaseServiceClient(
    webClientBuilder: WebClient.Builder,
    executorFactory: ResilientExecutorFactory,
    serviceEndpointList: AppConfig.ServiceEndpointList,
) : UserPort {

    private val executor = executorFactory.create(RESILIENCE_NAME)

    private val client = webClientBuilder
        .baseUrl(
            serviceEndpointList.services.find { it.name == BASE_SERVICE }?.endPoint
                ?: throw IllegalStateException("Properties missing: uri.services[name=$BASE_SERVICE]")
        )
        .build()

    override suspend fun findUsersByIds(userIds: Collection<String>): List<UserSummary> =
        // 비어 있으면 chunked 결과도 비어서 HTTP 호출 자체가 일어나지 않는다.
        userIds.chunked(MAX_IDS_PER_REQUEST).flatMap { chunk -> fetchUsers(chunk) }

    private suspend fun fetchUsers(userIds: List<String>): List<UserSummary> = executor.execute {
        client.get()
            .uri { builder ->
                builder.path("/api/inner/users/byids")
                    .queryParam("ids", userIds.joinToString(","))
                    .build()
            }
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .bodyToFlux<UserSummary>()
            .collectList()
            .awaitSingle()
    }

    companion object {
        private const val BASE_SERVICE = "base-service"

        // ES와 이름을 분리해야 한쪽 장애가 다른 쪽 호출까지 막지 않는다.
        private const val RESILIENCE_NAME = "base-service"

        // ID를 쿼리스트링에 싣기 때문에 요청 라인 길이 제한을 넘지 않도록 나눠 보낸다.
        // base-service(Netty)의 기본 maxInitialLineLength가 4096이고 user_id는 최대 50자라,
        // 한 번에 50개면 최악의 경우에도 2500자 수준이라 안전하다.
        private const val MAX_IDS_PER_REQUEST = 50
    }
}
