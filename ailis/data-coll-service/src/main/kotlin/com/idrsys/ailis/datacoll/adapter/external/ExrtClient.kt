package com.idrsys.ailis.datacoll.adapter.external

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.datacoll.application.required.external.ExrtPort
import com.idrsys.ailis.datacoll.domain.model.exrt.ExrtInfo
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import reactor.core.publisher.Flux

/**
 * 한국수출입은행 환율 API Adapter
 *
 * API 예시: GET https://oapi.koreaexim.go.kr/site/program/financial/exchangeJSON
 *               ?authkey={key}&data=AP01&searchdate=20251124
 */
@Component
class ExrtClient(
    webClientBuilder: WebClient.Builder,
    @Value("\${exim.api.url}") private val eximApiUrl: String,
    @Value("\${exim.api.key}") private val eximApiKey: String,
    private val globalObjectMapper: ObjectMapper
) : ExrtPort {

    private val log = KotlinLogging.logger {}

    private val webClient = webClientBuilder.build()

    // ObjectMapper 복사본 (빈 문자열을 null로 처리)
    private val objectMapper: ObjectMapper = globalObjectMapper.copy()
        .configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true)

    override fun fetchExrtData(searchDate: String): Flow<ExrtInfo> {
        log.debug { "환율 API 호출: searchDate=$searchDate" }

        val jacksonType = object : TypeReference<List<ExrtInfo>>() {}

        return webClient.get()
            .uri(eximApiUrl) { builder ->
                builder.queryParam("authkey", eximApiKey)
                    .queryParam("data", "AP01")  // AP01: 전체 환율
                    .queryParam("searchdate", searchDate)
                    .build()
            }
            .retrieve()
            .bodyToFlux(String::class.java)
            .flatMap { jsonListString ->
                // API는 JSON 배열을 직접 반환 (래퍼 객체 없음)
                try {
                    val exrtList: List<ExrtInfo> = objectMapper.readValue(jsonListString, jacksonType)
                    log.debug { "환율 API 응답: ${exrtList.size}개 통화" }
                    Flux.fromIterable(exrtList)
                } catch (e: Exception) {
                    log.error(e) { "환율 API 응답 파싱 실패: $jsonListString" }
                    Flux.error(e)
                }
            }
            .asFlow()
    }
}
