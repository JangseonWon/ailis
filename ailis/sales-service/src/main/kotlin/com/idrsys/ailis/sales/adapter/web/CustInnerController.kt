package com.idrsys.ailis.sales.adapter.web

import com.idrsys.ailis.sales.application.dto.cust.*
import com.idrsys.ailis.sales.application.dto.response.*
import com.idrsys.ailis.sales.application.usecase.cust.CustUseCase
import com.idrsys.ailis.sales.domain.model.Cust
import com.idrsys.ailis.sales.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.slf4j.LoggerFactory
import org.springdoc.core.annotations.ParameterObject
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/inner/custs")
@Tag(name = "CustInnerController", description = "고객 Inner Controller (서비스 간 호출용)")
class CustInnerController(
    private val custUseCase: CustUseCase,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @PostMapping("/organizations")
    @Operation(summary = "registerCust", description = "고객 검색")
    suspend fun searchCust(
        @RequestBody search: CustSearchCommand,
    ): List<CustResponseCommand> {
        return custUseCase.searchCust(search)
    }

    @PutMapping
    @Operation(summary = "registerCust", description = "고객 등록 및 수정")
    suspend fun registerCust(
        @RequestBody wrapper: CustRegisterWrapper,
    ): Cust {
        return custUseCase.upsertCust(wrapper.command, wrapper.authId)
    }

    @DeleteMapping("/{custCd}")
    @Operation(summary = "deleteCust", description = "고객 삭제")
    suspend fun deleteCust(
        @PathVariable custCd: String
    ) {
        return custUseCase.deleteCust(custCd)
    }

    @GetMapping("/{custMstId}")
    @Operation(summary = "findCustByCustMstId", description = "고객 상세 조회")
    suspend fun findCustByCustMstId(
        @PathVariable custMstId: String
    ) : CustResponse {
        return custUseCase.findCustByCustMstId(custMstId)
    }

    @GetMapping("/organization/{custCd}")
    @Operation(summary = "findCustByCustCd", description = "고객 코드로 상세 조회")
    suspend fun findCustByCustCd(
        @PathVariable custCd: String
    ) : CustResponse {
        return custUseCase.findCustByCustCd(custCd)
    }

    @PostMapping("/custNms")
    @Operation(summary = "findCustNmByCustCd", description = "고객 코드로 고객명 조회")
    suspend fun findCustNmByCustCd(
        @RequestBody custCds: List<String>
    ): Map<String, CustCdNmResponse> {
        return custUseCase.findCustNmByCustCd(custCds)
    }

    @PostMapping("/custDivInfo")
    @Operation(summary = "findCustDivInfoByCustCds", description = "고객 코드로 고객구분정보 조회 (custCd, custNm, custDivCd)")
    suspend fun findCustDivInfoByCustCds(
        @RequestBody custCds: List<String>
    ): Map<String, CustDivInfoResponse> {
        return custUseCase.findCustDivInfoByCustCds(custCds)
    }

    @GetMapping
    @Operation(summary = "getCustBasicList", description = "내부용 고객 기본정보 조회 (전체)")
    suspend fun getCustBasicList(
        @ParameterObject @Parameter(hidden = true) searchParam: CustSearchParam
    ): List<CustBasicResponse> {
        log.info("Inner API - getCustBasicList: searchParam={}", searchParam)
        return custUseCase.getCustList(searchParam)
    }

    @GetMapping("/my")
    @Operation(summary = "getMyCustBasicList", description = "내부용 고객 기본정보 조회 (권한 기반 필터링)")
    suspend fun getMyCustBasicList(
        @ParameterObject @Parameter(hidden = true) searchParam: CustSearchParam,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): List<CustBasicResponse> {
        log.info("Inner API - getMyCustBasicList: adminId={}, roleCodes={}", auth.adminId, auth.roleCodes)
        return custUseCase.getCustList(searchParam, auth.adminId, auth.roleCodes)
    }

    @GetMapping("/autoComplete/custCdNm")
    @Operation(summary = "getCustCdNmAutoCompleteList", description = "내부용 고객코드/명 자동완성 조회 (권한 기반 필터링)")
    fun getCustCdNmAutoCompleteList(
        @ParameterObject @Parameter(hidden = true) searchParam: CustAutoCompleteSearchParam,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): Flow<CustCdNmAutoCompleteResponse> {
        log.info("Inner API - getCustCdNmAutoCompleteList: adminId={}, roleCodes={}", auth.adminId, auth.roleCodes)
        return custUseCase.getCustCdNmAutoCompleteList(searchParam, auth.adminId, auth.roleCodes)
    }

    @GetMapping("/autoComplete/directAcctCdNm")
    @Operation(summary = "getDirectAcctCdNmAutoCompleteList", description = "내부용 직접거래처코드/명 자동완성 조회 (권한 기반 필터링)")
    fun getDirectAcctCdNmAutoCompleteList(
        @ParameterObject @Parameter(hidden = true) searchParam: CustAutoCompleteSearchParam,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): Flow<DirectAcctCdNmAutoCompleteResponse> {
        log.info("Inner API - getDirectAcctCdNmAutoCompleteList: adminId={}, roleCodes={}", auth.adminId, auth.roleCodes)
        return custUseCase.getDirectAcctCdNmAutoCompleteList(searchParam, auth.adminId, auth.roleCodes)
    }

    @GetMapping("/{custCd}/interface-config")
    @Operation(summary = "getInterfaceConfigByCustCd", description = "고객별 엑셀 연동 설정 조회")
    suspend fun getInterfaceConfigByCustCd(
        @PathVariable custCd: String
    ): ExcelConfigResponse {
        return custUseCase.getInterfaceConfigByCustCd(custCd)
    }

    @GetMapping("/{custCd}/excel-fields")
    @Operation(summary = "getExcelFieldsByCustCd", description = "고객별 엑셀 필드 정보 조회")
    suspend fun getExcelFieldsByCustCd(
        @PathVariable custCd: String
    ): Flow<IfFieldInfoResponse> {
        return custUseCase.getExcelFieldsByCustCd(custCd)
    }
}
