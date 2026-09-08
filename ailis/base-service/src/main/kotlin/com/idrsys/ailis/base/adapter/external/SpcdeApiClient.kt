package com.idrsys.ailis.base.adapter.external

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.base.application.required.external.SpcdeApiPort
import com.idrsys.ailis.base.domain.model.spcde.SpcdeHoliday
import com.idrsys.ailis.base.domain.model.spcde.SpcdeResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import reactor.core.publisher.Flux

@Component
class SpcdeApiClient( // 한국천문연구원 API
    webClientBuilder: WebClient.Builder,
    @Value("\${spcde.api.url}") private val spcdeApiUrl: String,
    @Value("\${spcde.api.service-key}") private val serviceKey: String,
    objectMapper: ObjectMapper
) : SpcdeApiPort {
    private val webClient = webClientBuilder.build()
    private val objectMapper: ObjectMapper = objectMapper.copy()
        .configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true)

    override fun fetchHolidays(solYear: String): Flow<SpcdeHoliday> {
        val jacksonType = object : TypeReference<SpcdeResponse<SpcdeHoliday>>() {}
        return webClient.get()
            .uri(spcdeApiUrl) { builder ->
                builder.queryParam("ServiceKey", serviceKey)
                    .queryParam("solYear", solYear)
                    .queryParam("numOfRows", 150)
                    .queryParam("_type", "json")
                    .build()
            }
            .retrieve()
            .bodyToMono(String::class.java)
            .map { json -> objectMapper.readValue(json, jacksonType) as SpcdeResponse<SpcdeHoliday> }
            .flatMapMany { spcdeData ->
                val items = spcdeData.response.body?.items?.item ?: emptyList()
                Flux.fromIterable(items)
            }
            .asFlow()
    }
}
