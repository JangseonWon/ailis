package com.idrsys.ailis.req.adapter.external

import com.idrsys.ailis.req.application.dto.query.LabsApiItem
import com.idrsys.ailis.req.application.required.external.LabsExternalApiPort
import com.idrsys.ailis.req.infrastructure.config.LabsApiConfig
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody
import org.w3c.dom.Element
import org.xml.sax.InputSource
import java.io.StringReader
import java.math.BigDecimal
import javax.xml.parsers.DocumentBuilderFactory

private val log = KotlinLogging.logger {}

@Component
class LabsExternalApiAdapter(
    webClientBuilder: WebClient.Builder,
    private val labsApiConfig: LabsApiConfig,
) : LabsExternalApiPort {

    private val client: WebClient = webClientBuilder
        .codecs { it.defaultCodecs().maxInMemorySize(50 * 1024 * 1024) } // 50MB
        .build()

    override suspend fun fetchRequestData(startDt: String, endDt: String): List<LabsApiItem> {
        val requestBody = buildXmlRequest(startDt, endDt)

        val responseBody = client.post()
            .uri(labsApiConfig.url)
            .contentType(MediaType.APPLICATION_XML)
            .accept(MediaType.ALL)
            .bodyValue(requestBody)
            .retrieve()
            .awaitBody<String>()

        return parseXmlResponse(responseBody)
    }

    private fun buildXmlRequest(startDt: String, endDt: String): String {
        return """
            <Request>
                <account>
                    <id>${labsApiConfig.id}</id>
                    <pwd>${labsApiConfig.pwd}</pwd>
                </account>
                <search>
                    <startdate>$startDt</startdate>
                    <enddate>$endDt</enddate>
                </search>
            </Request>
        """.trimIndent()
    }

    private fun parseXmlResponse(xml: String): List<LabsApiItem> {
        return try {
            val factory = DocumentBuilderFactory.newInstance()
            val builder = factory.newDocumentBuilder()
            val doc = builder.parse(InputSource(StringReader(xml)))
            doc.documentElement.normalize()

            val requestNodes = doc.getElementsByTagName("request")
            val items = mutableListOf<LabsApiItem>()

            for (i in 0 until requestNodes.length) {
                val node = requestNodes.item(i) as? Element ?: continue

                val reqno = node.getElementsByTagName("reqno").item(0)?.textContent?.trim() ?: continue
                val itemcd = node.getElementsByTagName("itemcd").item(0)?.textContent?.trim() ?: continue
                val itmamt = node.getElementsByTagName("itmamt").item(0)?.textContent?.trim()?.toBigDecimalOrNull() ?: BigDecimal.ZERO
                val stepri = node.getElementsByTagName("stepri").item(0)?.textContent?.trim()?.toBigDecimalOrNull() ?: BigDecimal.ZERO
                val canyn = node.getElementsByTagName("canyn").item(0)?.textContent?.trim() ?: "N"

                items.add(LabsApiItem(reqno = reqno, itemcd = itemcd, itmamt = itmamt, stepri = stepri, canyn = canyn))
            }

            log.info { "Labs API parsed ${items.size} items" }
            items
        } catch (e: Exception) {
            log.error(e) { "Failed to parse Labs XML response" }
            emptyList()
        }
    }
}
