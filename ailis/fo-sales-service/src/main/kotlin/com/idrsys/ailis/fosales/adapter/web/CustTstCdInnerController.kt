package com.idrsys.ailis.fosales.adapter.web

import com.idrsys.ailis.fosales.application.dto.inner.CustTstCdInnerResponse
import com.idrsys.ailis.fosales.application.dto.inner.ValidateTstMappingInnerResponse
import com.idrsys.ailis.fosales.application.dto.request.ValidateTstMappingCommand
import com.idrsys.ailis.fosales.application.service.CustInnerService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/inner/cust-tst-cds")
@Tag(name = "CustTstCdInnerController", description = "고객검사코드 내부 API Controller")
class CustTstCdInnerController(
    private val custInnerService: CustInnerService
) {

    @GetMapping
    @Operation(summary = "getTstCd", description = "고객코드 + 고객검사코드로 검사코드 조회")
    suspend fun getTstCd(
        @RequestParam custCd: String,
        @RequestParam custTstCd: String
    ): CustTstCdInnerResponse? {
        return custInnerService.getTstCdByCustTstCd(custCd, custTstCd)
    }

    @PostMapping("/validate")
    @Operation(summary = "validateCustTstMappings", description = "고객검사코드 매핑 유효성 검증")
    suspend fun validateCustTstMappings(
        @RequestBody command: ValidateTstMappingCommand
    ): ValidateTstMappingInnerResponse {
        return custInnerService.validateCustTstMappings(command.custCd, command.tstCds)
    }

    @GetMapping("/by-internal-tst-cds")
    @Operation(summary = "getCustTstCdListByInternalTstCds", description = "내부검사코드 목록으로 고객검사코드 목록 조회")
    suspend fun getCustTstCdListByInternalTstCds(
        @RequestParam custCd: String,
        @RequestParam tstCds: List<String>
    ): List<CustTstCdInnerResponse> {
        return custInnerService.getCustTstCdListByTstCds(custCd, tstCds)
    }

    @GetMapping("/labs-mappings")
    @Operation(summary = "getLabsMappings", description = "재단(G010000) 고객검사코드 매핑 전체 조회 (keyword: cust_tst_nm 검색)")
    suspend fun getLabsMappings(
        @RequestParam(required = false) keyword: String?
    ): List<CustTstCdInnerResponse> {
        return custInnerService.getLabsMappings(keyword)
    }
}
