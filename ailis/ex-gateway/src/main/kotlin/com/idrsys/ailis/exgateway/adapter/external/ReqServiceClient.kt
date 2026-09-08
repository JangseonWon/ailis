package com.idrsys.ailis.exgateway.adapter.external

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.idrsys.ailis.exgateway.application.dto.inner.*
import com.idrsys.ailis.exgateway.application.required.external.ReqServicePort
import com.idrsys.ailis.exgateway.infrastructure.config.AppConfig
import com.idrsys.ailis.exgateway.shared.exception.ExternalServiceException
import com.idrsys.ailis.exgateway.shared.exception.TstDocRelayException
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientResponseException
import org.springframework.web.reactive.function.client.awaitBody
import org.springframework.web.reactive.function.client.awaitBodyOrNull
import kotlinx.coroutines.delay
import reactor.core.publisher.Mono
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val logger = KotlinLogging.logger {}

@Component
class ReqServiceClient(
    webClientBuilder: WebClient.Builder,
    appConfig: AppConfig
) : ReqServicePort {
    private val objectMapper = jacksonObjectMapper()
    private val client: WebClient = run {
        val serviceEndpoint = appConfig.services.find { it.name == "req-service" }?.endPoint
            ?: throw IllegalStateException("req-service endpoint not found in configuration")
        webClientBuilder.baseUrl(serviceEndpoint).build()
    }

    private fun handleError(response: org.springframework.web.reactive.function.client.ClientResponse): Mono<Throwable> {
        return response.bodyToMono(String::class.java).flatMap { errorBody ->
            val status = response.statusCode()
            val message = parseErrorMessage(errorBody)
            logger.error { "ReqService Error: status=$status, message=$message, body=$errorBody" }
            Mono.error(ExternalServiceException(HttpStatus.valueOf(status.value()), message))
        }
    }

    override suspend fun createRequest(wrapper: SaveExternalRequestWrapper): ExternalRequestCommand? {
        return client.post()
            .uri { it.path("/api/inner/rbs/api-requests").build() }
            .bodyValue(wrapper)
            .retrieve()
            .onStatus({ it.isError }, ::handleError)
            .bodyToMono(ExternalRequestCommand::class.java)
            .awaitSingleOrNull()
    }

    private fun parseErrorMessage(errorBody: String): String {
        return try {
            val node: JsonNode = objectMapper.readTree(errorBody)
            node.get("detail")?.asText()
                ?: node.get("message")?.asText()
                ?: node.get("error")?.asText()
                ?: errorBody
        } catch (e: Exception) {
            errorBody.takeIf { it.isNotBlank() } ?: "External service error"
        }
    }

    override suspend fun getRequest(custCd: String, labsServiceSerial: String, labsSampleSerial: String): InnerRequestCommand? {
        return client.get()
            .uri { uriBuilder ->
                uriBuilder.path("/api/inner/rbs/api-requests/{custCd}/{labsServiceSerial}/{labsSampleSerial}")
                    .build(custCd, labsServiceSerial, labsSampleSerial)
            }
            .exchangeToMono { response ->
                when {
                    response.statusCode() == HttpStatus.NOT_FOUND -> Mono.empty()
                    response.statusCode().isError -> handleError(response).flatMap { Mono.error(it) }
                    else -> response.bodyToMono(InnerRequestCommand::class.java)
                }
            }
            .awaitSingleOrNull()
    }

    override suspend fun getExternalRequest(custCd: String, labsServiceSerial: String, labsSampleSerial: String, tstCd: String?): ExternalRequestCommand? {
        return try {
            client.get()
                .uri { uriBuilder ->
                    uriBuilder.path("/api/inner/rbs/api-requests/ex/{custCd}/{labsServiceSerial}/{labsSampleSerial}")
                    if (tstCd != null) {
                        uriBuilder.queryParam("tstCd", tstCd)
                    }
                    uriBuilder.build(custCd, labsServiceSerial, labsSampleSerial)
                }
                .retrieve()
                .bodyToMono(ExternalRequestCommand::class.java)
                .awaitSingle()
        } catch (ex: Exception) {
            logger.error(ex) { "Failed to get request: $labsServiceSerial/$labsSampleSerial" }
            null
        }
    }

    override suspend fun searchRequests(param: InnerRequestSearchParam): List<InnerRequestCommand?> {
        return client.post()
            .uri("/api/inner/rbs/api-requests/search")
            .bodyValue(param)
            .retrieve()
            .awaitBodyOrNull<List<InnerRequestCommand>>() ?: emptyList()
    }

    override suspend fun updateRequest(wrapper: SaveExternalRequestWrapper): ExternalRequestCommand? {
        return client.patch()
            .uri { it.path("/api/inner/rbs/api-requests").build() }
            .bodyValue(wrapper)
            .retrieve()
            .onStatus({ it.isError }) { response ->
                response.bodyToMono(String::class.java).flatMap { errorBody ->
                    val message = parseErrorMessage(errorBody)
                    Mono.error(ExternalServiceException(HttpStatus.valueOf(response.statusCode().value()), message))
                }
            }
            .bodyToMono(ExternalRequestCommand::class.java)
            .awaitSingle()
    }

    override suspend fun deleteRequest(custCd: String, labsServiceSerial: String, labsSampleSerial: String) {
        client.delete()
            .uri { uriBuilder ->
                uriBuilder
                    .path("/api/inner/rbs/api-requests/{custCd}/{custTstCd}/{custTstReqNo}")
                    .build(custCd, labsServiceSerial, labsSampleSerial)
            }
            .retrieve()
            .onStatus({ it.isError }) { response ->
                response.bodyToMono(String::class.java).flatMap { errorBody ->
                    val message = parseErrorMessage(errorBody)
                    Mono.error(ExternalServiceException(HttpStatus.valueOf(response.statusCode().value()), message))
                }
            }
            .bodyToMono(Void::class.java)
            .awaitSingleOrNull()
    }


    // --- LIMS 결과 API ---

    private fun toTstReqDtNo(tstReqDt: LocalDate, tstReqNo: Long): String {
        return "${tstReqDt.format(DateTimeFormatter.ofPattern("yyyyMMdd"))}${tstReqNo.toString().padStart(7, '0')}"
    }

    override suspend fun getTstItemStatus(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): LimsInnerStatusResponse? {
        return try {
            client.get()
                .uri("/api/inner/rbs/tst-items/${toTstReqDtNo(tstReqDt, tstReqNo)}/$tstCd/status")
                .retrieve()
                .awaitBody<LimsInnerStatusResponse>()
        } catch (ex: Exception) {
            logger.error(ex) { "Failed to get tst item status: $tstReqDt/$tstReqNo/$tstCd" }
            null
        }
    }

    override suspend fun updateTstItemStatus(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        command: LimsStatusUpdateCommand
    ) {
        client.patch()
            .uri("/api/inner/rbs/tst-items/${toTstReqDtNo(tstReqDt, tstReqNo)}/$tstCd/status")
            .bodyValue(command)
            .retrieve()
            .onStatus({ it.isError }) { response ->
                response.bodyToMono(String::class.java).flatMap { errorBody ->
                    Mono.error(ExternalServiceException(HttpStatus.valueOf(response.statusCode().value()), parseErrorMessage(errorBody)))
                }
            }
            .awaitBodyOrNull<Unit>()
    }

    override suspend fun updateTstItemTat(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        command: LimsTatUpdateCommand
    ) {
        client.patch()
            .uri("/api/inner/rbs/tst-items/${toTstReqDtNo(tstReqDt, tstReqNo)}/$tstCd/tat")
            .bodyValue(command)
            .retrieve()
            .onStatus({ it.isError }) { response ->
                response.bodyToMono(String::class.java).flatMap { errorBody ->
                    Mono.error(ExternalServiceException(HttpStatus.valueOf(response.statusCode().value()), parseErrorMessage(errorBody)))
                }
            }
            .awaitBodyOrNull<Unit>()
    }

    override suspend fun upsertTstResample(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        command: LimsResampleUpsertCommand
    ) {
        // req-service 는 저장된 행을 200으로 돌려주지만 LIMS 응답은 204 이므로 본문은 버린다
        client.put()
            .uri("/api/inner/rbs/tst-resamples/${toTstReqDtNo(tstReqDt, tstReqNo)}/$tstCd")
            .bodyValue(command)
            .retrieve()
            .onStatus({ it.isError }, ::handleError)
            .awaitBodyOrNull<Unit>()
    }



    override suspend fun getLimsReport(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): LimsInnerReportResponse? {
        val maxRetries = 3
        val retryDelayMs = 300L
        repeat(maxRetries) { attempt ->
            try {
                return client.get()
                    .uri("/api/inner/rbs/tst-reports/${toTstReqDtNo(tstReqDt, tstReqNo)}/$tstCd")
                    .retrieve()
                    .awaitBody<LimsInnerReportResponse>()
            } catch (ex: WebClientResponseException.NotFound) {
                if (attempt < maxRetries - 1) {
                    logger.warn { "getLimsReport 404, retry ${attempt + 1}/$maxRetries: $tstReqDt/$tstReqNo/$tstCd" }
                    delay(retryDelayMs)
                } else {
                    logger.warn { "getLimsReport 404, all retries exhausted: $tstReqDt/$tstReqNo/$tstCd" }
                }
            } catch (ex: Exception) {
                logger.error(ex) { "Failed to get LIMS report: $tstReqDt/$tstReqNo/$tstCd" }
                return null
            }
        }
        return null
    }

    override suspend fun upsertLimsReport(command: LimsReportUpsertCommand): LimsInnerReportResponse {
        return client.post()
            .uri("/api/inner/rbs/tst-reports")
            .bodyValue(command)
            .retrieve()
            .onStatus({ it.isError }) { response ->
                response.bodyToMono(String::class.java).flatMap { errorBody ->
                    Mono.error(ExternalServiceException(HttpStatus.valueOf(response.statusCode().value()), parseErrorMessage(errorBody)))
                }
            }
            .awaitBody<LimsInnerReportResponse>()
    }

    override suspend fun patchLimsReportAttachment(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        command: LimsReportAttachmentPatchCommand
    ) {
        client.patch()
            .uri("/api/inner/rbs/tst-reports/${toTstReqDtNo(tstReqDt, tstReqNo)}/$tstCd/attachment")
            .bodyValue(command)
            .retrieve()
            .onStatus({ it.isError }) { response ->
                response.bodyToMono(String::class.java).flatMap { errorBody ->
                    Mono.error(ExternalServiceException(HttpStatus.valueOf(response.statusCode().value()), parseErrorMessage(errorBody)))
                }
            }
            .awaitBodyOrNull<Unit>()
    }

    override suspend fun patchLimsReportResultText(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        command: LimsReportResultTextPatchCommand
    ) {
        client.patch()
            .uri("/api/inner/rbs/tst-reports/${toTstReqDtNo(tstReqDt, tstReqNo)}/$tstCd/result-text")
            .bodyValue(command)
            .retrieve()
            .onStatus({ it.isError }) { response ->
                response.bodyToMono(String::class.java).flatMap { errorBody ->
                    Mono.error(ExternalServiceException(HttpStatus.valueOf(response.statusCode().value()), parseErrorMessage(errorBody)))
                }
            }
            .awaitBodyOrNull<Unit>()
    }

    override suspend fun deleteLimsReport(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String) {
        client.delete()
            .uri("/api/inner/rbs/tst-reports/${toTstReqDtNo(tstReqDt, tstReqNo)}/$tstCd")
            .retrieve()
            .onStatus({ it.isError }) { response ->
                response.bodyToMono(String::class.java).flatMap { errorBody ->
                    Mono.error(ExternalServiceException(HttpStatus.valueOf(response.statusCode().value()), parseErrorMessage(errorBody)))
                }
            }
            .awaitBodyOrNull<Unit>()
    }

    override suspend fun replaceLimsReport(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        command: LimsReportReplaceCommand
    ) {
        client.post()
            .uri("/api/inner/rbs/tst-reports/${toTstReqDtNo(tstReqDt, tstReqNo)}/$tstCd/replace")
            .bodyValue(command)
            .retrieve()
            .onStatus({ it.isError }) { response ->
                response.bodyToMono(String::class.java).flatMap { errorBody ->
                    Mono.error(ExternalServiceException(HttpStatus.valueOf(response.statusCode().value()), parseErrorMessage(errorBody)))
                }
            }
            .awaitBodyOrNull<Unit>()
    }

    override suspend fun saveTstLinkRst(command: BiFileLinkSaveCommand) {
        client.post()
            .uri("/api/inner/rbs/tst-link-rsts")
            .bodyValue(command)
            .retrieve()
            .onStatus({ it.isError }) { response ->
                response.bodyToMono(String::class.java).flatMap { errorBody ->
                    Mono.error(ExternalServiceException(HttpStatus.valueOf(response.statusCode().value()), parseErrorMessage(errorBody)))
                }
            }
            .awaitBodyOrNull<Unit>()
    }

    override suspend fun getTstLinkRstList(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): List<TstLinkRstInnerResponse>? {
        return try {
            client.get()
                .uri { uriBuilder ->
                    uriBuilder.path("/api/inner/rbs/tst-link-rsts")
                        .queryParam("tstReqDt", tstReqDt.toString())
                        .queryParam("tstReqNo", tstReqNo)
                        .queryParam("tstCd", tstCd)
                        .build()
                }
                .retrieve()
                .awaitBodyOrNull<List<TstLinkRstInnerResponse>>() ?: emptyList()
        } catch (ex: Exception) {
            logger.error(ex) { "Failed to get tst link rst list: $tstReqDt/$tstReqNo/$tstCd" }
            emptyList()
        }
    }

    override suspend fun getCustTstReqNo(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): CustTstReqNoInnerResponse? {
        return try {
            client.get()
                .uri("/api/inner/rbs/api-requests/${toTstReqDtNo(tstReqDt, tstReqNo)}/$tstCd/cust-req-no")
                .retrieve()
                .awaitBodyOrNull<CustTstReqNoInnerResponse>()
        } catch (ex: Exception) {
            logger.error(ex) { "Failed to get cust tst req no: $tstReqDt/$tstReqNo/$tstCd" }
            null
        }
    }

    override suspend fun saveExtApiLog(command: ExtApiLogSaveCommand) {
        client.post()
            .uri("/api/inner/ext-api-logs")
            .bodyValue(command)
            .retrieve()
            .awaitBodyOrNull<Unit>()
    }

    override suspend fun getImedFileStg(tstReqDtNo: String, transmissionId: String): ImedFileStgInnerResponse? {
        return try {
            client.get()
                .uri { uriBuilder ->
                    uriBuilder.path("/api/inner/imed/file-stg/{tstReqDtNo}/{transmissionId}")
                        .build(tstReqDtNo, transmissionId)
                }
                .retrieve()
                .awaitBodyOrNull<ImedFileStgInnerResponse>()
        } catch (ex: WebClientResponseException) {
            if (ex.statusCode == HttpStatus.NOT_FOUND) null
            else throw ExternalServiceException(HttpStatus.valueOf(ex.statusCode.value()), "req-service 오류: ${ex.message}")
        }
    }

    // =================================================================================
    // 제출서류(의뢰서/동의서) S3 매핑
    //
    // 본문 검증은 하지 않고 req-service inner API 로 그대로 전달한다.
    // 서류구분코드 유효성, 버킷 화이트리스트, S3 실물 확인은 모두 req-service 가 담당한다.
    // 게이트웨이가 같은 검증을 중복 구현하면 규칙이 두 곳으로 갈라진다.
    //
    // 오류는 [relayTstDocError] 로 DOCxxx 코드를 살려서 던진다.
    // 일반 ExternalServiceException 으로 감싸면 LIMS 가 세부 코드로 분기할 수 없다.
    // =================================================================================

    override suspend fun createTstDocMapping(
        tstReqDtNo: String,
        creator: String,
        request: TstDocCreateRequest
    ): TstDocCreateInnerResponse {
        return client.post()
            .uri { uriBuilder ->
                uriBuilder.path("/api/inner/tst-docs/{tstReqDtNo}")
                    .queryParam("creator", creator)
                    .build(tstReqDtNo)
            }
            .bodyValue(request)
            .retrieve()
            .onStatus({ it.isError }) { response -> relayTstDocError(response) }
            .awaitBody<TstDocCreateInnerResponse>()
    }

    override suspend fun deleteTstDocMapping(
        tstReqDtNo: String,
        updater: String,
        request: TstDocDeleteRequest
    ): TstDocDeleteInnerResponse {
        return client.method(org.springframework.http.HttpMethod.DELETE)
            .uri { uriBuilder ->
                uriBuilder.path("/api/inner/tst-docs/{tstReqDtNo}")
                    .queryParam("updater", updater)
                    .build(tstReqDtNo)
            }
            .bodyValue(request)
            .retrieve()
            .onStatus({ it.isError }) { response -> relayTstDocError(response) }
            .awaitBody<TstDocDeleteInnerResponse>()
    }

    override suspend fun getTstDocMappings(tstReqDtNo: String): TstDocListInnerResponse {
        return client.get()
            .uri { uriBuilder ->
                uriBuilder.path("/api/inner/tst-docs/{tstReqDtNo}")
                    .build(tstReqDtNo)
            }
            .retrieve()
            .onStatus({ it.isError }) { response -> relayTstDocError(response) }
            .awaitBody<TstDocListInnerResponse>()
    }

    /**
     * req-service 의 제출서류 오류 응답을 코드까지 살려서 전달한다.
     *
     * req-service 는 `{ status, error, code: "DOC103", message }` 형태로 내려준다.
     * code 를 잃어버리면 LIMS 가 "왜 실패했는지" 메시지 파싱으로 추측해야 한다.
     */
    private fun relayTstDocError(
        response: org.springframework.web.reactive.function.client.ClientResponse
    ): Mono<Throwable> {
        return response.bodyToMono(String::class.java)
            .defaultIfEmpty("")
            .flatMap { errorBody ->
                val status = HttpStatus.valueOf(response.statusCode().value())
                val docCode = try {
                    objectMapper.readTree(errorBody).get("code")?.asText()
                } catch (ex: Exception) {
                    null
                }
                logger.warn { "ReqService TstDoc Error: status=$status code=$docCode body=$errorBody" }
                Mono.error(TstDocRelayException(status, docCode, parseErrorMessage(errorBody)))
            }
    }

    override suspend fun saveImedFileStg(command: ImedFileStgSaveCommand) {
        client.post()
            .uri("/api/inner/imed/file-stg")
            .bodyValue(command)
            .retrieve()
            .onStatus({ it.isError }) { response ->
                response.bodyToMono(String::class.java).flatMap { errorBody ->
                    Mono.error(ExternalServiceException(HttpStatus.valueOf(response.statusCode().value()), parseErrorMessage(errorBody)))
                }
            }
            .awaitBodyOrNull<Unit>()
    }

    override suspend fun upsertRefItems(
        tstReqDt: LocalDate, tstReqNo: Long,
        command: RefItemUpsertInnerCommand
    ): RefItemUpsertInnerResponse {
        return client.put()
            .uri("/api/inner/rbs/ref-items/${toTstReqDtNo(tstReqDt, tstReqNo)}")
            .bodyValue(command)
            .retrieve()
            .onStatus({ it.isError }) { response ->
                response.bodyToMono(String::class.java).flatMap { errorBody ->
                    Mono.error(ExternalServiceException(HttpStatus.valueOf(response.statusCode().value()), parseErrorMessage(errorBody)))
                }
            }
            .awaitBody<RefItemUpsertInnerResponse>()
    }

    override suspend fun getRefItemList(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): List<RefItemInnerResponse> {
        return try {
            client.get()
                .uri("/api/inner/rbs/ref-items/${toTstReqDtNo(tstReqDt, tstReqNo)}/$tstCd")
                .retrieve()
                .awaitBodyOrNull<List<RefItemInnerResponse>>() ?: emptyList()
        } catch (ex: Exception) {
            logger.error(ex) { "Failed to get ref item list: $tstReqDt/$tstReqNo/$tstCd" }
            emptyList()
        }
    }

    override suspend fun getLabsExtensions(
        tstReqDt: LocalDate, tstReqNo: Long, tstCd: String,
        custTstCd: String, custCd: String
    ): List<RefItemInnerResponse> {
        return try {
            client.get()
                .uri { uriBuilder ->
                    uriBuilder.path("/api/inner/rbs/ref-items/${toTstReqDtNo(tstReqDt, tstReqNo)}/$tstCd/labs-extensions")
                        .queryParam("custTstCd", custTstCd)
                        .queryParam("custCd", custCd)
                        .build()
                }
                .retrieve()
                .awaitBodyOrNull<List<RefItemInnerResponse>>() ?: emptyList()
        } catch (ex: Exception) {
            logger.error(ex) { "Failed to get labs extensions: $tstReqDt/$tstReqNo/$tstCd custTstCd=$custTstCd custCd=$custCd" }
            emptyList()
        }
    }
}
