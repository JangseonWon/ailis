package com.idrsys.ailis.actionlog.adapter.external

import com.idrsys.ailis.actionlog.application.dto.ActionLogSearchPage
import com.idrsys.ailis.actionlog.application.dto.ActionLogSearchParam
import com.idrsys.ailis.actionlog.application.required.external.ActionLogSearchPort
import com.idrsys.ailis.actionlog.infrastructure.config.AppConfig
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.boot.autoconfigure.web.reactive.function.client.WebClientSsl
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.bodyToMono

/**
 * 색인된 액션로그를 조회한다.
 *
 * **색인용 ElasticsearchClient와 달리 재시도·서킷브레이커를 걸지 않는다.**
 * 조회는 사용자가 화면 앞에서 기다리는 요청이라 재시도가 응답만 늦추고,
 * 무엇보다 조회 실패가 색인용 서킷을 열어 **적재를 멈추게 하는 것을 막아야 한다**.
 * ES가 죽으면 조회는 그냥 실패하고 사용자에게 오류가 보이는 것이 맞다.
 */
@Component
class ElasticsearchSearchClient(
    webClientBuilder: WebClient.Builder,
    webClientSsl: WebClientSsl,
    private val properties: AppConfig.ElasticsearchProperties,
) : ActionLogSearchPort {

    // ElasticsearchClient와 같은 방식으로 만든다(자체 서명 CA라 트러스트스토어 지정 필요).
    // 생성자를 공유하지 않는 이유는 색인 클라이언트에 걸린 서킷브레이커를 조회가 함께 쓰지 않기 위해서다.
    private val client = webClientBuilder
        .baseUrl(properties.endpoint)
        .apply(webClientSsl.fromBundle(SSL_BUNDLE))
        .defaultHeaders { it.setBasicAuth(properties.username, properties.password) }
        .build()

    override suspend fun search(param: ActionLogSearchParam, page: Int, size: Int): ActionLogSearchPage {
        val response = client.post()
            // write alias가 아니라 인덱스 패턴으로 조회해야 rollover된 과거 인덱스까지 함께 검색된다.
            .uri("/{index}/_search", properties.searchIndex)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(ActionLogSearchQuery.build(param, page, size))
            .retrieve()
            .bodyToMono<SearchResponse>()
            .awaitSingle()

        return ActionLogSearchPage.of(
            content = response.toItems(),
            page = page,
            size = size,
            totalElements = response.hits.total.value,
        )
    }

    companion object {
        private const val SSL_BUNDLE = "elasticsearch"
    }
}
