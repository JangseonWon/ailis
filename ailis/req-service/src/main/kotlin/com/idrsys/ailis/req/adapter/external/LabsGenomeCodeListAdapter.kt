package com.idrsys.ailis.req.adapter.external

import com.fasterxml.jackson.annotation.JsonProperty
import com.idrsys.ailis.req.application.required.external.LabsCodeListItem
import com.idrsys.ailis.req.application.required.external.LabsGenomeCodeListPort
import com.idrsys.ailis.req.infrastructure.config.LabsGenomeApiConfig
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody

private val log = KotlinLogging.logger {}

private data class GenomeCodeListResponse(
    @JsonProperty("CodeList") val codeList: List<GenomeCodeListItem>
)

private data class GenomeCodeListItem(
    val itemcd: String,
    val itemname: String,
    val extensions: List<GenomeCodeListExtension>
)

private data class GenomeCodeListExtension(
    val cstcd: String,
    val typecode: String,
    val typename: String
)

@Component
class LabsGenomeCodeListAdapter(
    webClientBuilder: WebClient.Builder,
    private val labsGenomeApiConfig: LabsGenomeApiConfig
) : LabsGenomeCodeListPort {

    private val client: WebClient = webClientBuilder
        .baseUrl(labsGenomeApiConfig.url)
        .build()

    override suspend fun fetchCodeList(): List<LabsCodeListItem> {
        val response = client.get()
            .uri("/GenomeCodeList")
            .retrieve()
            .awaitBody<GenomeCodeListResponse>()

        log.info { "GenomeCodeList API 호출 완료: ${response.codeList.size}건" }

        return response.codeList
            .filter { it.itemcd != "." }
            .flatMap { item ->
                item.extensions.map { ext ->
                    LabsCodeListItem(
                        itemcd = item.itemcd,
                        itemname = item.itemname,
                        cstcd = ext.cstcd,
                        typecode = ext.typecode,
                        typename = ext.typename
                    )
                }
            }
    }
}
