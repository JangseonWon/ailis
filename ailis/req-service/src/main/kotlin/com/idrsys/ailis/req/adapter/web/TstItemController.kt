package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.tstItem.TstItemDeleteCommand
import com.idrsys.ailis.req.application.dto.request.tstItem.TstItemRetstCommand
import com.idrsys.ailis.req.application.dto.request.tstItem.TstItemSearchParam
import com.idrsys.ailis.req.application.dto.request.tstItem.UpdateTstItemClosingMemoCommand
import com.idrsys.ailis.req.application.dto.request.tstItem.ChargeMismatchSearchParam
import com.idrsys.ailis.req.application.dto.request.tstItem.ChargeRecalcCommand
import com.idrsys.ailis.req.application.dto.response.ChargeMismatchResponse
import com.idrsys.ailis.req.application.dto.response.TestRequestExcelResponse
import com.idrsys.ailis.req.application.dto.response.TstItemListResponse
import com.idrsys.ailis.req.application.dto.response.TstItemResponse
import com.idrsys.ailis.req.application.dto.response.TstItemRetstResponse
import com.idrsys.ailis.req.application.dto.response.UpdateTstItemClosingMemoResponse
import com.idrsys.ailis.req.application.usecase.TstItemUseCase
import com.idrsys.ailis.req.shared.vo.AuthenticationAdmin
import com.idrsys.reactive.excel.ReactiveExcelWriter
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import kotlinx.coroutines.flow.Flow
import org.springdoc.core.annotations.ParameterObject
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpHeaders
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import org.springframework.web.bind.annotation.RequestParam
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDate.now
import java.time.format.DateTimeFormatter

@RestController
@RequestMapping("/api/rbs/tst-items")
@Tag(name = "TstItemController", description = "검사항목 Controller")
class TstItemController(
    private val tstItemUseCase: TstItemUseCase,
    private val excelWriter: ReactiveExcelWriter
) {

    @GetMapping
    @Operation(summary = "getTstItemPage", description = "접수 검사목록 조회")
    suspend fun getTstItemList(
        @ParameterObject @Parameter(hidden = true) searchParam: TstItemSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<TstItemListResponse> {
        return tstItemUseCase.getTstItemPage(searchParam, pageable)
    }

    @GetMapping("/excel")
    @Operation(summary = "downloadTstItemExcel", description = "검사의뢰 목록 Excel 다운로드 (검사항목 기준)")
    suspend fun downloadTstItemExcel(
        @ParameterObject @Parameter(hidden = true) searchParam: TstItemSearchParam,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): ResponseEntity<Flow<DataBuffer>> {
        val data = tstItemUseCase.getTstItemExcelList(searchParam)
        val filename = "검사의뢰목록_${now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))}.xlsx"
        val encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8.toString())
        val excelFlow = excelWriter.generateExcel(data, TestRequestExcelResponse::class, "검사의뢰목록")
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''${encodedFilename}")
            .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
            .header("Access-Control-Expose-Headers", "Content-Disposition")
            .body(excelFlow)
    }

    @GetMapping("/{tstReqDt}/{tstReqNo}")
    @Operation(summary = "getTstItemsByPatient", description = "의뢰일자, 의뢰번호로 검사항목 목록 조회")
    suspend fun getTstItemsByPatient(
        @PathVariable tstReqDt: LocalDate,
        @PathVariable tstReqNo: Long
    ): List<TstItemResponse> {
        return tstItemUseCase.getTstItemsByPatient(tstReqDt, tstReqNo)
    }

    @PatchMapping("/retst")
    @Operation(summary = "bulkUpdateRetstStatus", description = "재검 처리 (tst_req_stat_cd → RQST_R, retst_num + 1) / RQST_C·CLCD_Y 항목 skip")
    suspend fun bulkUpdateRetstStatus(
        @Valid @RequestBody command: TstItemRetstCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): TstItemRetstResponse {
        return tstItemUseCase.bulkUpdateRetstStatus(command, auth.adminId)
    }

    @PatchMapping("/{tstItemId}/closing-memo")
    @Operation(summary = "updateTstItemClosingMemo", description = "검사항목 마감메모 수정 (마감 상태에 관계없이 수정 가능)")
    suspend fun updateTstItemClosingMemo(
        @PathVariable tstItemId: String,
        @RequestBody command: UpdateTstItemClosingMemoCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): UpdateTstItemClosingMemoResponse {
        return tstItemUseCase.updateClosingMemo(tstItemId, command, auth.adminId)
    }

    @DeleteMapping("/{tstReqDt}/{tstReqNo}")
    @Operation(summary = "deleteTstItemsAndSpcmsByTstReqDtAndTstReqNoAndTstCds", description = "의뢰일자, 의뢰번호 검사항목 및 검체 삭제")
    suspend fun deleteTstItemsAndSpcmsByTstReqDtAndTstReqNoAndTstCds(
        @PathVariable tstReqDt: LocalDate,
        @PathVariable tstReqNo: Long,
        @Valid @RequestBody command: TstItemDeleteCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ) {
        tstItemUseCase.deleteTstItemsAndSpcmsByTstReqDtAndTstReqNoAndTstCds(
            tstReqDt = tstReqDt,
            tstReqNo = tstReqNo,
            command = command,
            worker = auth.adminId
        )
    }

    @GetMapping("/charge-mismatch-count")
    @Operation(summary = "countChargeMismatchItems", description = "수가 불일치 의뢰 건수 조회")
    suspend fun countChargeMismatchItems(
        @RequestParam custCd: String,
        @RequestParam tstCd: String,
        @RequestParam startDt: LocalDate,
        @RequestParam endDt: LocalDate,
        @RequestParam currentCharge: BigDecimal
    ): Int {
        return tstItemUseCase.countChargeMismatchItems(custCd, tstCd, startDt, endDt, currentCharge)
    }

    @GetMapping("/charge-mismatch")
    @Operation(summary = "getChargeMismatchItems", description = "수가 불일치 의뢰 항목 목록 조회")
    suspend fun getChargeMismatchItems(
        @ParameterObject @Parameter(hidden = true) searchParam: ChargeMismatchSearchParam
    ): List<ChargeMismatchResponse> {
        return tstItemUseCase.getChargeMismatchItems(searchParam)
    }

    @PatchMapping("/charge-recalc")
    @Operation(summary = "recalcDemandCharges", description = "수가 재계산 (선택건 갱신)")
    suspend fun recalcDemandCharges(
        @Valid @RequestBody command: ChargeRecalcCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): Int {
        return tstItemUseCase.recalcDemandCharges(command, auth.adminId)
    }

}
