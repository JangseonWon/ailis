package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.custItemSales.CustItemSalesSearchParam
import com.idrsys.ailis.req.application.dto.response.CustItemSalesResponse
import com.idrsys.ailis.req.application.usecase.CustItemSalesUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpHeaders
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@RestController
@RequestMapping("/api/cust-item-sales")
@Tag(name = "CustItemSalesController", description = "거래처별 품목별 매출 조회 Controller")
class CustItemSalesController(
    private val custItemSalesUseCase: CustItemSalesUseCase,
) {

    @PostMapping("/search")
    @Operation(summary = "searchCustItemSales", description = "거래처별 품목별 매출 페이징 조회")
    suspend fun searchCustItemSales(
        @RequestBody searchParam: CustItemSalesSearchParam,
        @PageableDefault(page = 0, size = 20) pageable: Pageable,
    ): Page<CustItemSalesResponse> {
        return custItemSalesUseCase.searchCustItemSales(searchParam, pageable)
    }

    @PostMapping("/excel")
    @Operation(summary = "downloadCustItemSalesExcel", description = "거래처별 품목별 매출 엑셀 다운로드")
    fun downloadExcel(
        @RequestBody searchParam: CustItemSalesSearchParam,
    ): ResponseEntity<Flow<DataBuffer>> {
        val filename = "거래처별품목별매출_${LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)}.xlsx"
        val encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8.toString())
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''$encodedFilename")
            .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
            .header("Access-Control-Expose-Headers", "Content-Disposition")
            .body(custItemSalesUseCase.downloadExcel(searchParam))
    }
}
