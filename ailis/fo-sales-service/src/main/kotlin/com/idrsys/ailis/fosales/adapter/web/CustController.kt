package com.idrsys.ailis.fosales.adapter.web

import com.idrsys.ailis.fosales.application.dto.inner.IfFieldInfoInnerResponse
import com.idrsys.ailis.fosales.application.dto.request.CustCommand
import com.idrsys.ailis.fosales.application.dto.response.CustResponse
import com.idrsys.ailis.fosales.application.service.CustInnerService
import com.idrsys.ailis.fosales.application.service.CustService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/hospitals")
@Tag(name = "CustController", description = "거래처(병원) Controller")
class CustController(private val custService: CustService) {

    @GetMapping
    suspend fun getList(
        @RequestHeader("X-Auth-CustCd") custCd: String,
    ): List<CustResponse> = custService.getList(custCd)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    suspend fun create(
        @RequestHeader("X-Auth-CustCd") custCd: String,
        @RequestHeader("X-Auth-UserId") userId: String,
        @RequestBody command: CustCommand,
    ): CustResponse = custService.create(command, custCd, userId)

    @PatchMapping("/{custMstId}")
    suspend fun update(
        @PathVariable custMstId: String,
        @RequestHeader("X-Auth-UserId") userId: String,
        @RequestBody command: CustCommand,
    ): CustResponse = custService.update(custMstId, command, userId)
}

@RestController
@RequestMapping("/api/custs")
@Tag(name = "CustApiController", description = "고객 외부 API Controller")
class CustApiController(
    private val custInnerService: CustInnerService
) {

    @GetMapping("/{custCd}/excel-fields")
    @Operation(summary = "getExcelFieldsByCustCd", description = "고객코드로 엑셀 필드 목록 조회 (외부용)")
    fun getExcelFieldsByCustCd(
        @PathVariable custCd: String
    ): Flow<IfFieldInfoInnerResponse> {
        return custInnerService.getExcelFields(custCd)
    }
}
