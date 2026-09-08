package com.idrsys.ailis.fosales.adapter.web

import com.idrsys.ailis.fosales.application.dto.inner.CustBasicInnerResponse
import com.idrsys.ailis.fosales.application.dto.inner.CustChargeInnerResponse
import com.idrsys.ailis.fosales.application.dto.inner.ExcelConfigInnerResponse
import com.idrsys.ailis.fosales.application.dto.inner.IfFieldInfoInnerResponse
import com.idrsys.ailis.fosales.application.service.CustInnerService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@RestController
@RequestMapping("/api/inner/custs")
@Tag(name = "CustInnerController", description = "고객 내부 API Controller")
class CustInnerController(
    private val custInnerService: CustInnerService
) {

    @GetMapping
    @Operation(summary = "getCustBasicList", description = "고객 기본 목록 조회")
    suspend fun getCustBasicList(
        @RequestParam(required = false) custCdNm: String?,
        @RequestParam(required = false) bzoffiCd: String?,
        @RequestParam(required = false) custCds: List<String>?
    ): List<CustBasicInnerResponse> {
        return custInnerService.getCustList(custCdNm, bzoffiCd, custCds)
    }

    @GetMapping("/{custCd}/interface-config")
    @Operation(summary = "getInterfaceConfigByCustCd", description = "고객코드로 인터페이스 설정 조회")
    suspend fun getInterfaceConfigByCustCd(
        @PathVariable custCd: String
    ): ExcelConfigInnerResponse? {
        return custInnerService.getInterfaceConfig(custCd)
    }

    @GetMapping("/{custCd}/excel-fields")
    @Operation(summary = "getExcelFieldsByCustCd", description = "고객코드로 엑셀 필드 목록 조회")
    fun getExcelFieldsByCustCd(
        @PathVariable custCd: String
    ): Flow<IfFieldInfoInnerResponse> {
        return custInnerService.getExcelFields(custCd)
    }

    @GetMapping("/{custCd}/poss-tst-items")
    @Operation(summary = "getPossTstItemsByCustCd", description = "고객별 의뢰가능 검사 목록 조회")
    suspend fun getPossTstItemsByCustCd(
        @PathVariable custCd: String
    ): List<String> {
        return custInnerService.getPossTstItems(custCd)
    }

    @GetMapping("/charges")
    @Operation(summary = "getCustCharges", description = "의뢰등록 수가 적용용 고객수가 조회")
    suspend fun getCustCharges(
        @RequestParam custCds: List<String>,
        @RequestParam tstCds: List<String>,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) startDt: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) endDt: LocalDate
    ): List<CustChargeInnerResponse> {
        return custInnerService.getCustCharges(custCds, tstCds, startDt, endDt)
    }
}
