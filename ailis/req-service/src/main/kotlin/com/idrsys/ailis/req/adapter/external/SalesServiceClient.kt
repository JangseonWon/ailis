package com.idrsys.ailis.req.adapter.external

import com.idrsys.ailis.req.application.dto.response.external.SalesExcelConfigResponse
import com.idrsys.ailis.req.application.dto.response.external.SalesIfFieldInfoResponse
import com.idrsys.ailis.req.application.dto.request.inner.SalesApprInfoCreateRequest
import com.idrsys.ailis.req.application.dto.response.inner.SalesCustBasicResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesCustCdNmAutoCompleteResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesCustTstCdResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesDirectAcctAutoCompleteResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesCustContactResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesPicPageResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesPicResponse
import com.idrsys.ailis.req.application.dto.response.inner.*
import com.idrsys.ailis.req.application.required.external.SalesServicePort
import org.springframework.web.reactive.function.BodyInserters
import com.idrsys.ailis.req.infrastructure.config.AppConfig
import com.idrsys.web.jwt.JwtProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.http.HttpHeaders
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody
import org.springframework.web.reactive.function.client.bodyToFlux
import java.time.LocalDate

@Component
class SalesServiceClient(
    webClientBuilder: WebClient.Builder,
    appConfig: AppConfig
) : SalesServicePort {
    private val client: WebClient

    init {
        val serviceEndpoint = appConfig.services.find { it.name == "sales-service" }?.endPoint
            ?: throw IllegalStateException("sales-service endpoint not found in configuration")
        client = webClientBuilder.baseUrl(serviceEndpoint).build()
    }

    /**
     * 내 고객 목록 조회 (권한 기반 필터링)
     * @param accessToken JWT 토큰 (Cookie 헤더로 전달)
     */
    override suspend fun getMyCustList(
        accessToken: String,
        custCdNm: String?,
        bzoffiCd: String?,
        custCds: List<String>?
    ): List<SalesCustBasicResponse>? {
        return try {
            client.get()
                .uri { uriBuilder ->
                    val builder = uriBuilder.path("/api/inner/custs/my")
                    custCdNm?.let { builder.queryParam("custCdNm", it) }
                    bzoffiCd?.let { builder.queryParam("bzoffiCd", it) }
                    custCds?.takeIf { it.isNotEmpty() }?.forEach { custCd ->
                        builder.queryParam("custCds", custCd)
                    }
                    builder.build()
                }
                .header(HttpHeaders.COOKIE, "${JwtProvider.accessTokenKey}=$accessToken")
                .retrieve()
                .awaitBody<List<SalesCustBasicResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    /**
     * 내 고객코드/명 자동완성 조회 (권한 기반 필터링)
     * @param accessToken JWT 토큰 (Cookie 헤더로 전달)
     */
    override fun getMyCustCdNmAutoCompleteList(
        accessToken: String,
        custCdNm: String?
    ): Flow<SalesCustCdNmAutoCompleteResponse> {
        return client.get()
            .uri { uriBuilder ->
                val builder = uriBuilder.path("/api/inner/custs/autoComplete/custCdNm")
                custCdNm?.let { builder.queryParam("custCdNm", it) }
                builder.build()
            }
            .header(HttpHeaders.COOKIE, "${JwtProvider.accessTokenKey}=$accessToken")
            .retrieve()
            .bodyToFlux<SalesCustCdNmAutoCompleteResponse>()
            .asFlow()
    }

    // ========== 기존 메서드 (JWT 없이 호출) ==========

    override suspend fun getCustList(
        custCdNm: String?,
        bzoffiCd: String?,
        custCds: List<String>?
    ): List<SalesCustBasicResponse>? {
        if (custCdNm.isNullOrBlank() && bzoffiCd.isNullOrBlank() && custCds.isNullOrEmpty()) return emptyList()

        return try {
            client.get()
                .uri { uriBuilder ->
                    val builder = uriBuilder.path("/api/inner/custs")
                    custCdNm?.let { builder.queryParam("custCdNm", it) }
                    bzoffiCd?.let { builder.queryParam("bzoffiCd", it) }
                    custCds?.takeIf { it.isNotEmpty() }?.forEach { custCd ->
                        builder.queryParam("custCds", custCd)
                    }
                    builder.build()
                }
                .retrieve()
                .awaitBody<List<SalesCustBasicResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    override suspend fun getSalsPicList(
        custCd: String?,
        empUserId: String?,
        empUserIds: List<String>?,
        custCds: List<String>?,
        salsTeamCd: String?
    ): List<SalesPicResponse>? {
        return try {
            client.get()
                .uri { uriBuilder ->
                        val builder = uriBuilder.path("/api/inner/custs/sals-pics")
                        empUserId?.let { builder.queryParam("empUserId", it) }
                        empUserIds?.takeIf { it.isNotEmpty() }?.forEach { id ->
                            builder.queryParam("empUserIds", id)
                        }
                        custCds?.takeIf { it.isNotEmpty() }?.forEach { cd ->
                            builder.queryParam("custCds", cd)
                        }
                        custCd?.let { builder.queryParam("custCd", it) }
                        salsTeamCd?.let { builder.queryParam("salsTeamCd", it) }
                        builder.build()
                }
                .retrieve()
                .awaitBody<SalesPicPageResponse>()
                .content
        } catch (ex: Exception) {
            null
        }
    }

    override suspend fun getSalsPicAutoCompleteList(
        empUserIdNm: String?,
    ): List<SalesPicResponse>? {
        return try {
            client.get()
                .uri { uriBuilder ->
                        val builder = uriBuilder.path("/api/inner/custs/sals-pics/auto-complete")
                        empUserIdNm?.let { builder.queryParam("empUserIdNm", it) }
                        builder.build()
                }
                .retrieve()
                .awaitBody<List<SalesPicResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    override suspend fun getDirectAcctAutoCompleteList(
        directAcctCdNm: String?
    ): List<SalesDirectAcctAutoCompleteResponse>? {
        if (directAcctCdNm.isNullOrBlank()) return emptyList()

        return try {
            client.get()
                .uri { uriBuilder ->
                    val builder = uriBuilder.path("/api/inner/custs/autoComplete/directAcctCdNm")
                    directAcctCdNm.let { builder.queryParam("directAcctCdNm", it) }
                    builder.build()
                }
                .retrieve()
                .awaitBody<List<SalesDirectAcctAutoCompleteResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    /**
     * 고객코드 + 고객검사코드로 내부 검사코드 조회
     * 엑셀 업로드 시 고객검사코드 → 내부검사코드 변환에 사용
     *
     * @param custCd 고객코드
     * @param custTstCd 고객검사코드
     * @return SalesCustTstCdResponse (tstCd는 nullable)
     */
    override suspend fun getTstCdByCustTstCd(
        custCd: String,
        custTstCd: String
    ): SalesCustTstCdResponse? {
        return try {
            client.get()
                .uri { uriBuilder ->
                    uriBuilder.path("/api/inner/cust-tst-cds")
                        .queryParam("custCd", custCd)
                        .queryParam("custTstCd", custTstCd)
                        .build()
                }
                .retrieve()
                .awaitBody<SalesCustTstCdResponse>()
        } catch (ex: Exception) {
            null
        }
    }

    override suspend fun getCustCharges(
        custCds: List<String>,
        tstCds: List<String>,
        startDt: LocalDate,
        endDt: LocalDate
    ): List<SalesCustChargeResponse>? {
        if (custCds.isEmpty() || tstCds.isEmpty()) return emptyList()

        return try {
            client.get()
                .uri { uriBuilder ->
                    val builder = uriBuilder.path("/api/inner/custs/charges")
                    custCds.forEach { builder.queryParam("custCds", it) }
                    tstCds.forEach { builder.queryParam("tstCds", it) }
                    builder.queryParam("startDt", startDt)
                    builder.queryParam("endDt", endDt)
                    builder.build()
                }
                .retrieve()
                .awaitBody<List<SalesCustChargeResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    // ========== 엑셀 연동 설정 조회 ==========

    /**
     * 고객별 엑셀 연동 설정 조회 (정식)
     * headerInclYn: 헤더 포함 여부, skipRowCnt: 건너뛸 행 수
     *
     * @param custCd 고객코드
     * @return SalesExcelConfigResponse (non-null)
     */
    override suspend fun getInterfaceConfig(custCd: String): SalesExcelConfigResponse {
        return client.get()
            .uri("/api/inner/custs/{custCd}/interface-config", custCd)
            .retrieve()
            .bodyToMono(SalesExcelConfigResponse::class.java)
            .awaitSingle()
    }


    /**
     * 고객별 엑셀 필드 정보 조회 (정식)
     * colIdx, colType, targetPath, statDtlCd, ifFieldExps 포함
     *
     * @param custCd 고객코드
     * @return Flow<SalesIfFieldInfoResponse>
     */
    override fun getExcelFields(custCd: String): Flow<SalesIfFieldInfoResponse> {
        return client.get()
            .uri("/api/inner/custs/{custCd}/excel-fields", custCd)
            .retrieve()
            .bodyToFlux(SalesIfFieldInfoResponse::class.java)
            .asFlow()
    }

    /**
     * 고객검사코드 매핑 일괄 유효성 검사
     * 엑셀 업로드 시 고객검사코드 목록의 유효성을 일괄 검증
     *
     * @param custCd 고객코드
     * @param tstCds 검증할 검사코드 목록
     * @return SalesValidateTstMappingResponse (invalidCodes: 유효하지 않은 코드 목록)
     */
    override suspend fun validateCustTstMappings(
        custCd: String,
        tstCds: List<String>
    ): SalesValidateTstMappingResponse? {
        if (tstCds.isEmpty()) return SalesValidateTstMappingResponse(invalidCodes = emptyList())

        return try {
            client.post()
                .uri("/api/inner/cust-tst-cds/validate")
                .body(BodyInserters.fromValue(mapOf("custCd" to custCd, "tstCds" to tstCds)))
                .retrieve()
                .awaitBody<SalesValidateTstMappingResponse>()
        } catch (ex: Exception) {
            null
        }
    }

    // ========== 결재정보 API ==========

    /**
     * 결재정보번호 시퀀스 발급
     */
    override suspend fun getNextApprInfoNo(): Long {
        return client.get()
            .uri("/api/inner/appr-info/next-seq")
            .retrieve()
            .awaitBody<Long>()
    }

    /**
     * 결재라인 일괄 저장
     */
    override suspend fun saveApprInfos(apprInfos: List<SalesApprInfoCreateRequest>) {
        client.post()
            .uri("/api/inner/appr-info/batch")
            .body(BodyInserters.fromValue(apprInfos))
            .retrieve()
            .awaitBody<Unit>()
    }

    /**
     * 결재라인 삭제 (apprInfoNo로 전체 삭제)
     */
    override suspend fun deleteApprInfoByNo(apprInfoNo: Long) {
        client.delete()
            .uri("/api/inner/appr-info/{apprInfoNo}", apprInfoNo)
            .retrieve()
            .awaitBody<Unit>()
    }

    /**
     * 결재정보번호 + 결재순번으로 결재자 userId 조회
     */
    override suspend fun findApproverByApprInfoNoAndSeq(apprInfoNo: Long, apprSeq: Int): String? {
        return try {
            client.get()
                .uri { uriBuilder ->
                    uriBuilder.path("/api/inner/appr-info/approver")
                        .queryParam("apprInfoNo", apprInfoNo)
                        .queryParam("apprSeq", apprSeq)
                        .build()
                }
                .retrieve()
                .bodyToMono(String::class.java)
                .awaitSingleOrNull()
        } catch (ex: Exception) {
            null
        }
    }

    /**
     * 내 결재 필터용 appr_info_no 목록 조회
     */
    override suspend fun findMyApprovalInfoNos(userId: String, apprDocTypeCds: List<String>): List<Long> {
        if (apprDocTypeCds.isEmpty()) return emptyList()

        return try {
            client.get()
                .uri { uriBuilder ->
                    val builder = uriBuilder.path("/api/inner/appr-info/my-approval-info-nos")
                        .queryParam("userId", userId)
                    apprDocTypeCds.forEach { builder.queryParam("apprDocTypeCds", it) }
                    builder.build()
                }
                .retrieve()
                .awaitBody<List<Long>>()
        } catch (ex: Exception) {
            emptyList()
        }
    }

    /**
     * 결재선 승인 처리 (APST_W → APST_C)
     */
    override suspend fun approveApprInfo(apprInfoNo: Long, apprSeq: Int, apprMemo: String?, userId: String) {
        client.post()
            .uri("/api/inner/appr-info/approve")
            .body(BodyInserters.fromValue(mapOf(
                "apprInfoNo" to apprInfoNo,
                "apprSeq" to apprSeq,
                "apprMemo" to apprMemo,
                "userId" to userId
            )))
            .retrieve()
            .awaitBody<Unit>()
    }

    /**
     * 다음 결재자 존재 여부 확인
     */
    override suspend fun hasNextApprover(apprInfoNo: Long, currentSeq: Int): Boolean {
        return try {
            client.get()
                .uri { uriBuilder ->
                    uriBuilder.path("/api/inner/appr-info/has-next-approver")
                        .queryParam("apprInfoNo", apprInfoNo)
                        .queryParam("currentSeq", currentSeq)
                        .build()
                }
                .retrieve()
                .awaitBody<Boolean>()
        } catch (ex: Exception) {
            false
        }
    }

    override suspend fun getCustContactsByCustCds(custCds: List<String>): List<SalesCustContactResponse>? {
        if (custCds.isEmpty()) return emptyList()
        return try {
            client.post()
                .uri("/api/inner/custs/contacts/phno")
                .body(BodyInserters.fromValue(mapOf("custCdList" to custCds)))
                .retrieve()
                .awaitBody<List<SalesCustContactResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    override suspend fun getCustDetailsByCustCds(custCds: List<String>): Map<String, SalesCustCdNmResponse>? {
        if (custCds.isEmpty()) return emptyMap()
        return try {
            client.post()
                .uri("/api/inner/custs/custNms")
                .body(BodyInserters.fromValue(custCds))
                .retrieve()
                .awaitBody<Map<String, SalesCustCdNmResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    override suspend fun getCustTstCdBulk(pairs: List<Pair<String, String>>): List<SalesCustTstCdResponse>? {
        if (pairs.isEmpty()) return emptyList()
        val body = mapOf("pairs" to pairs.map { mapOf("custCd" to it.first, "tstCd" to it.second) })
        return try {
            client.post()
                .uri("/api/inner/cust-tst-cds/bulk")
                .body(BodyInserters.fromValue(body))
                .retrieve()
                .awaitBody<List<SalesCustTstCdResponse>>()
        } catch (ex: Exception) {
            null
        }
    }
}
