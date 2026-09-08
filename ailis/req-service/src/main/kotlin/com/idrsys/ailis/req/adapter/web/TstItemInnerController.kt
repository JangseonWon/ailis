package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.inner.BillingRequestDetail
import com.idrsys.ailis.req.application.dto.request.inner.BillingRequestSearchParam
import com.idrsys.ailis.req.application.dto.request.inner.TstItemClosingReleaseRequest
import com.idrsys.ailis.req.application.dto.request.inner.TstItemClosingReleaseResponse
import com.idrsys.ailis.req.application.dto.request.inner.TstItemClosingRequest
import com.idrsys.ailis.req.application.dto.request.inner.TstItemClosingResponse
import com.idrsys.ailis.req.application.dto.request.inner.ClosedDemandSearchParam
import com.idrsys.ailis.req.application.dto.request.inner.UnbilledDemandSearchParam
import com.idrsys.ailis.req.application.dto.request.inner.UnbilledDemandSummary
import com.idrsys.ailis.req.application.dto.query.LimsDraftItemInfo
import com.idrsys.ailis.req.application.dto.request.tstItem.LimsApplyBulkCommand
import com.idrsys.ailis.req.application.usecase.TstItemUseCase
import com.idrsys.ailis.req.application.dto.request.tstReport.TstItemStatusPatchCommand
import com.idrsys.ailis.req.application.dto.request.tstReport.TstItemTatPatchCommand
import com.idrsys.ailis.req.application.dto.response.TstItemStatusResponse
import com.idrsys.ailis.req.shared.util.parseTstReqDtNo
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RequestMapping
import java.time.LocalDate
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/api/inner/rbs/tst-items")
@Tag(name = "TstItemInnerController", description = "검사항목 Inner API Controller (for sales-service)")
class TstItemInnerController(
    private val tstItemUseCase: TstItemUseCase
) {

    @Operation(summary = "미청구 수요 집계 조회 (Inner API for sales-service)")
    @PostMapping("/unbilled-demands")
    suspend fun getUnbilledDemandSummary(
        @RequestBody searchParam: UnbilledDemandSearchParam
    ): Flow<UnbilledDemandSummary> {
        return tstItemUseCase.getUnbilledDemandSummary(searchParam)
    }

    @Operation(summary = "마감완료 수요 집계 조회 (Inner API for sales-service 재마감)")
    @PostMapping("/closed-demands")
    suspend fun getClosedDemandSummary(
        @RequestBody searchParam: ClosedDemandSearchParam
    ): Flow<UnbilledDemandSummary> {
        return tstItemUseCase.getClosedDemandSummary(searchParam)
    }

    @Operation(summary = "청구 대상 의뢰내역 페이징 조회 (Inner API for sales-service)")
    @PostMapping("/billing-requests")
    suspend fun getBillingRequestsPage(
        @RequestBody searchParam: BillingRequestSearchParam,
        @ParameterObject pageable: Pageable
    ): Page<BillingRequestDetail> {
        return tstItemUseCase.getBillingRequestsPage(searchParam, pageable)
    }

    @Operation(summary = "청구 대상 의뢰내역 전체 조회 (Inner API for sales-service, 엑셀용)")
    @PostMapping("/billing-requests/all")
    fun getBillingRequestsAll(
        @RequestBody searchParam: BillingRequestSearchParam
    ): Flow<BillingRequestDetail> {
        return tstItemUseCase.getBillingRequests(searchParam)
    }

    @Operation(summary = "검사항목 마감 처리 (Inner API for sales-service)")
    @PostMapping("/closing")
    suspend fun updateClosingInfo(
        @RequestBody request: TstItemClosingRequest,
        @RequestHeader("X-Closing-User") closingUser: String
    ): TstItemClosingResponse {
        return tstItemUseCase.updateClosingInfo(request, closingUser)
    }

    @Operation(summary = "검사항목 마감 해제 (Inner API for sales-service)")
    @PostMapping("/closing/release")
    suspend fun releaseClosingInfo(
        @RequestBody request: TstItemClosingReleaseRequest,
        @RequestHeader("X-Updater") updater: String
    ): TstItemClosingReleaseResponse {
        return tstItemUseCase.releaseClosingInfo(request, updater)
    }

    @Operation(summary = "검사항목 의뢰상태 조회 (Inner API for ex-gateway LIMS)")
    @GetMapping("/{tstReqDtNo}/{tstCd}/status")
    suspend fun getTstItemStatus(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String
    ): TstItemStatusResponse {
        val (tstReqDt, tstReqNo) = parseTstReqDtNo(tstReqDtNo)
        return tstItemUseCase.getTstItemStatus(tstReqDt, tstReqNo, tstCd)
            ?: TstItemStatusResponse(tstReqStatCd = null, closingCd = null)
    }

    @Operation(summary = "검사항목 의뢰상태 변경 (Inner API for ex-gateway LIMS)")
    @PatchMapping("/{tstReqDtNo}/{tstCd}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    suspend fun updateTstItemStatus(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String,
        @RequestBody command: TstItemStatusPatchCommand
    ) {
        val (tstReqDt, tstReqNo) = parseTstReqDtNo(tstReqDtNo)
        tstItemUseCase.updateTstItemStatus(tstReqDt, tstReqNo, tstCd, command.statusCd, command.updater)
    }

    @Operation(summary = "검사항목 tat 변경 (Inner API for ex-gateway LIMS)")
    @PatchMapping("/{tstReqDtNo}/{tstCd}/tat")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    suspend fun updateTstItemTat(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String,
        @RequestBody command: TstItemTatPatchCommand
    ) {
        val (tstReqDt, tstReqNo) = parseTstReqDtNo(tstReqDtNo)
        tstItemUseCase.updateTstItemTat(tstReqDt, tstReqNo, tstCd, command.tat, command.updater)
    }

    @Operation(summary = "LIMS 미전송 검사항목 조회 (Inner API for data-coll-service batch)")
    @GetMapping("/lims-draft")
    fun getLimsDraftItems(
        @RequestParam(required = false) tstReqDt: LocalDate?
    ): Flow<LimsDraftItemInfo> {
        return tstItemUseCase.getLimsDraftItems(tstReqDt)
    }

    @Operation(summary = "LIMS 재전송 대상 검사항목 조회 (Inner API for data-coll-service retry)")
    @PostMapping("/lims-draft-by-ids")
    fun getLimsDraftItemsByIds(
        @RequestBody tstItemIds: List<String>
    ): Flow<LimsDraftItemInfo> {
        return tstItemUseCase.getLimsDraftItemsByIds(tstItemIds)
    }

    @Operation(summary = "LIMS 적용 코드 벌크 업데이트 (Inner API for data-coll-service batch)")
    @PatchMapping("/lims-apply")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    suspend fun bulkUpdateLimsApplyCd(
        @RequestBody command: LimsApplyBulkCommand,
        @RequestHeader("X-Updater") updater: String
    ) {
        tstItemUseCase.bulkUpdateLimsApplyCd(command, updater)
    }

    @Operation(summary = "환율ID 참조 검사항목 건수 조회 (Inner API for sales-service)")
    @GetMapping("/exrt/{exrtId}/count")
    suspend fun countByExrtId(
        @PathVariable exrtId: Long
    ): Int {
        return tstItemUseCase.countTstItemsByExrtId(exrtId)
    }

}
