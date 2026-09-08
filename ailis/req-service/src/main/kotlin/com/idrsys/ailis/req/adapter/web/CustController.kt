package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.response.external.SalesExcelConfigResponse
import com.idrsys.ailis.req.application.dto.response.external.SalesIfFieldInfoResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesCustBasicResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesCustCdNmAutoCompleteResponse
import com.idrsys.ailis.req.application.required.external.SalesServicePort
import com.idrsys.web.jwt.JwtProvider
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ServerWebExchange

@RestController
@RequestMapping("/api/rbs/custs")
@Tag(name = "CustController", description = "고객 Controller (권한 기반 필터링)")
class CustController(
    private val salesServiceClient: SalesServicePort
) {

    @GetMapping
    @Operation(summary = "getMyCustList", description = "내 고객 목록 조회 (권한 기반 필터링)")
    suspend fun getMyCustList(
        @RequestParam(required = false) custCdNm: String?,
        @RequestParam(required = false) bzoffiCd: String?,
        @RequestParam(required = false) custCds: List<String>?,
        exchange: ServerWebExchange
    ): List<SalesCustBasicResponse> {
        val accessToken = extractAccessToken(exchange) ?: return emptyList()
        return salesServiceClient.getMyCustList(accessToken, custCdNm, bzoffiCd, custCds) ?: emptyList()
    }

    @GetMapping("/autoComplete/custCdNm")
    @Operation(summary = "getMyCustCdNmAutoCompleteList", description = "내 고객코드/명 자동완성 조회 (권한 기반 필터링)")
    fun getMyCustCdNmAutoCompleteList(
        @RequestParam(required = false) custCdNm: String?,
        exchange: ServerWebExchange
    ): Flow<SalesCustCdNmAutoCompleteResponse> {
        val accessToken = extractAccessToken(exchange) ?: return emptyFlow()
        return salesServiceClient.getMyCustCdNmAutoCompleteList(accessToken, custCdNm)
    }

    @GetMapping("/by-cust-cd/{custCd}/interface-config")
    @Operation(summary = "getInterfaceConfigByCustCd", description = "고객별 엑셀 연동 설정 조회 (headerInclYn, skipRowCnt)")
    suspend fun getInterfaceConfigByCustCd(
        @PathVariable custCd: String
    ): SalesExcelConfigResponse? {
        return salesServiceClient.getInterfaceConfig(custCd)
    }

    @GetMapping("/by-cust-cd/{custCd}/excel-fields")
    @Operation(summary = "getExcelFieldsByCustCd", description = "고객별 엑셀 필드 정보 조회 (colIdx, colType, targetPath 등)")
    fun getExcelFieldsByCustCd(
        @PathVariable custCd: String
    ): Flow<SalesIfFieldInfoResponse> {
        return salesServiceClient.getExcelFields(custCd)
    }

    private fun extractAccessToken(exchange: ServerWebExchange): String? {
        return exchange.request.cookies[JwtProvider.accessTokenKey]?.firstOrNull()?.value
    }
}
