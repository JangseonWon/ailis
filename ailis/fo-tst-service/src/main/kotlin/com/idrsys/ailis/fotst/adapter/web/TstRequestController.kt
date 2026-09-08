package com.idrsys.ailis.fotst.adapter.web

import com.idrsys.ailis.fotst.application.dto.request.tstRequest.FoPatientSearchParam
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.FoTstItemSearchParam
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.FoTstRequestConfirmCommand
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.FoTstRequestSaveCommand
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.FoTstRequestUpdateCommand
import com.idrsys.ailis.fotst.application.dto.response.TstRequestSaveResponse
import com.idrsys.ailis.fotst.application.dto.response.external.FoPatientListResponse
import com.idrsys.ailis.fotst.application.dto.response.external.FoTstItemListResponse
import com.idrsys.ailis.fotst.application.dto.response.external.FoTstItemSummaryResponse
import com.idrsys.ailis.fotst.application.dto.response.external.FoTstRequestDetailResponse
import com.idrsys.ailis.fotst.application.usecase.TstRequestUseCase
import com.idrsys.ailis.fotst.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/fo-req/rbs")
@Tag(name = "TstRequestController", description = "검사의뢰 Controller")
class TstRequestController(
    private val tstRequestUseCase: TstRequestUseCase
) {
    @GetMapping("/patients")
    @Operation(summary = "getPatientPage", description = "수진자 페이징 목록 조회")
    suspend fun getPatientPage(
        @ParameterObject @Parameter(hidden = true) searchParam: FoPatientSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable,
        @RequestHeader("X-Auth-CustCd") @Parameter(hidden = true) custCd: String
    ): Page<FoPatientListResponse> {
        return tstRequestUseCase.getPatientPage(
            searchParam.copy(directAcctCd = custCd),
            pageable
        )
    }

    @GetMapping("/tst-request/{patientId}")
    @Operation(summary = "getTstRequestDetail", description = "검사의뢰 상세 조회")
    suspend fun getTstRequestDetail(
        @PathVariable patientId: String,
    ): FoTstRequestDetailResponse {
        return tstRequestUseCase.getFoTstRequestDetail(patientId)
    }

    @PostMapping("/tst-request")
    @Operation(summary = "saveTstRequest", description = "검사의뢰 등록 (확정)")
    suspend fun saveTstRequest(
        @RequestBody command: FoTstRequestSaveCommand,
        @RequestHeader("X-Auth-CustCd") @Parameter(hidden = true) custCd: String,
        @RequestHeader("X-Frgn-Acct-Yn", defaultValue = "false") @Parameter(hidden = true) frgnAcctYn: Boolean,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): TstRequestSaveResponse {
        return tstRequestUseCase.saveFoTstRequest(command, directAcctCd = custCd, creator = auth.userId, frgnAcctYn = frgnAcctYn)
    }

    @PatchMapping("/tst-request/{patientId}")
    @Operation(summary = "updateTstRequest", description = "검사의뢰 수정")
    suspend fun updateTstRequest(
        @PathVariable patientId: String,
        @RequestBody command: FoTstRequestUpdateCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin,
    ) {
        tstRequestUseCase.updateFoTstRequest(patientId, command, auth.userId)
    }

    @PatchMapping("/tst-request/{patientId}/confirm")
    @Operation(summary = "confirmTstRequest", description = "검사의뢰 확정")
    suspend fun confirmTstRequest(
        @PathVariable patientId: String,
        @RequestBody command: FoTstRequestConfirmCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin,
    ) {
        tstRequestUseCase.confirmFoTstRequest(patientId, command, auth.userId)
    }

    @DeleteMapping("/tst-request")
    @Operation(summary = "deleteTstRequests", description = "검사의뢰 삭제")
    suspend fun deleteTstRequests(
        @RequestBody patientIds: List<String>,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin,
    ) {
        tstRequestUseCase.deleteFoTstRequests(patientIds, auth.userId)
    }

    @DeleteMapping("/tst-items")
    @Operation(summary = "deleteTstItems", description = "검사아이템 삭제")
    suspend fun deleteTstItems(
        @RequestBody tstItemIds: List<String>,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin,
    ) {
        tstRequestUseCase.deleteFoTstItems(tstItemIds, auth.userId)
    }

    @GetMapping("/tst-items/summary")
    @Operation(summary = "getTstItemSummary", description = "검사아이템 상태별 카운트 조회 (EN용)")
    suspend fun getTstItemSummary(
        @ParameterObject @Parameter(hidden = true) searchParam: FoTstItemSearchParam,
        @RequestHeader("X-Auth-CustCd") @Parameter(hidden = true) custCd: String
    ): FoTstItemSummaryResponse {
        return tstRequestUseCase.getTstItemSummary(
            searchParam.copy(directAcctCd = custCd)
        )
    }

    @GetMapping("/tst-items")
    @Operation(summary = "getTstItemList", description = "검사아이템 전체 목록 조회 (EN용)")
    suspend fun getTstItemList(
        @ParameterObject @Parameter(hidden = true) searchParam: FoTstItemSearchParam,
        @RequestHeader("X-Auth-CustCd") @Parameter(hidden = true) custCd: String
    ): List<FoTstItemListResponse> {
        return tstRequestUseCase.getTstItemList(
            searchParam.copy(directAcctCd = custCd)
        )
    }
}
