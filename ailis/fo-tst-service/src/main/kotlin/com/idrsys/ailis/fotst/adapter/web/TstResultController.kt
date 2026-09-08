package com.idrsys.ailis.fotst.adapter.web

import com.idrsys.ailis.fotst.application.dto.request.tstResult.TstResultSearchParam
import com.idrsys.ailis.fotst.application.dto.response.FileNmPatternResponse
import com.idrsys.ailis.fotst.application.dto.response.TstResultCsvResponse
import com.idrsys.ailis.fotst.application.dto.response.TstResultDetailResponse
import com.idrsys.ailis.fotst.application.dto.response.TstResultListResponse
import com.idrsys.ailis.fotst.application.dto.response.TstResultMasterResponse
import com.idrsys.ailis.fotst.application.dto.response.TstResultSubRstResponse
import com.idrsys.ailis.fotst.application.dto.response.TstResultTstItemOptionResponse
import com.idrsys.ailis.fotst.application.usecase.TstResultUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@RestController
@RequestMapping("/api/result")
@Tag(name = "TstResultController", description = "결과조회 Controller")
class TstResultController(
    private val tstResultUseCase: TstResultUseCase,
) {

    @GetMapping
    @Operation(summary = "getResultPage", description = "결과조회 페이징 목록")
    suspend fun getResultPage(
        @ParameterObject @Parameter(hidden = true) searchParam: TstResultSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable,
        @RequestHeader("X-Auth-CustCd") @Parameter(hidden = true) custCd: String,
    ): Page<TstResultListResponse> {
        return tstResultUseCase.getResultPage(
            searchParam.copy(directAcctCd = custCd),
            pageable,
        )
    }

    @GetMapping("/{tstReqDt}/{tstReqNo}/detail")
    @Operation(summary = "getDetail", description = "결과조회 환자정보 상세")
    suspend fun getDetail(
        @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) tstReqDt: LocalDate,
        @PathVariable tstReqNo: Long,
    ): TstResultDetailResponse {
        return tstResultUseCase.getDetail(tstReqDt, tstReqNo)
    }

    @GetMapping("/{tstReqDt}/{tstReqNo}/items")
    @Operation(summary = "getMasterItems", description = "결과조회 Master 그리드 항목")
    suspend fun getMasterItems(
        @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) tstReqDt: LocalDate,
        @PathVariable tstReqNo: Long,
    ): List<TstResultMasterResponse> {
        return tstResultUseCase.getMasterItems(tstReqDt, tstReqNo)
    }

    @GetMapping("/{tstReqDt}/{tstReqNo}/items/{tstCd}/sub-results")
    @Operation(summary = "getSubResults", description = "결과조회 부속검사결과")
    suspend fun getSubResults(
        @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) tstReqDt: LocalDate,
        @PathVariable tstReqNo: Long,
        @PathVariable tstCd: String,
    ): List<TstResultSubRstResponse> {
        return tstResultUseCase.getSubResults(tstReqDt, tstReqNo, tstCd)
    }

    @GetMapping("/csv")
    @Operation(summary = "getCsvData", description = "결과조회 CSV 다운로드 데이터")
    suspend fun getCsvData(
        @ParameterObject @Parameter(hidden = true) searchParam: TstResultSearchParam,
        @RequestHeader("X-Auth-CustCd") @Parameter(hidden = true) custCd: String,
    ): List<TstResultCsvResponse> {
        return tstResultUseCase.getCsvData(searchParam.copy(directAcctCd = custCd))
    }

    @GetMapping("/search-items")
    @Operation(summary = "getTstItemOptions", description = "결과조회 검사아이템 드롭다운 목록")
    suspend fun getTstItemOptions(
        @ParameterObject @Parameter(hidden = true) searchParam: TstResultSearchParam,
        @RequestHeader("X-Auth-CustCd") @Parameter(hidden = true) custCd: String,
    ): List<TstResultTstItemOptionResponse> {
        return tstResultUseCase.getTstItemOptions(searchParam.copy(directAcctCd = custCd))
    }

    @GetMapping("/file-name-pattern")
    @Operation(summary = "getFileNmPattern", description = "거래처별 다운로드 파일명 패턴 조회")
    suspend fun getFileNmPattern(
        @RequestHeader("X-Auth-CustCd") @Parameter(hidden = true) custCd: String,
    ): FileNmPatternResponse {
        return tstResultUseCase.getFileNmPattern(custCd)
    }
}
