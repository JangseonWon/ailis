package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.labsClosing.LabsClosingSearchParam
import com.idrsys.ailis.req.application.dto.request.labsClosing.LabsSyncCommand
import com.idrsys.ailis.req.application.dto.response.LabsClosingResponse
import com.idrsys.ailis.req.application.usecase.LabsClosingUseCase
import com.idrsys.reactive.excel.ReactiveExcelWriter
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springdoc.core.annotations.ParameterObject
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@RestController
@RequestMapping("/api/billing/labs-closing")
@Tag(name = "LabsClosingController", description = "마감정산비교[Labs] Controller")
class LabsClosingController(
    private val labsClosingUseCase: LabsClosingUseCase,
    private val excelWriter: ReactiveExcelWriter,
) {

    @GetMapping("/summary")
    @Operation(summary = "getLabsClosingSummaryPage", description = "Labs 마감정산 월별 요약 페이징 조회")
    suspend fun getSummaryPage(
        @ParameterObject @Parameter(hidden = true) searchParam: LabsClosingSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable,
    ): Page<LabsClosingResponse.Summary> {
        return labsClosingUseCase.getSummaryPage(searchParam, pageable)
    }

    @GetMapping("/detail")
    @Operation(summary = "getLabsClosingDetailPage", description = "Labs 마감정산 상세 목록 페이징 조회")
    suspend fun getDetailPage(
        @ParameterObject @Parameter(hidden = true) searchParam: LabsClosingSearchParam,
        @PageableDefault(page = 0, size = 20) pageable: Pageable,
    ): Page<LabsClosingResponse.Detail> {
        return labsClosingUseCase.getDetailPage(searchParam, pageable)
    }

    @GetMapping("/summary/excel")
    @Operation(summary = "downloadLabsClosingSummaryExcel", description = "Labs 마감정산 요약 엑셀 다운로드")
    suspend fun downloadSummaryExcel(
        @ParameterObject @Parameter(hidden = true) searchParam: LabsClosingSearchParam,
    ): ResponseEntity<Flow<DataBuffer>> {
        val data = labsClosingUseCase.getSummaryExcelList(searchParam)
        val filename = "Labs마감정산_요약_${LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)}.xlsx"
        val encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8.toString())
        val excelFlow = excelWriter.generateExcel(data, LabsClosingResponse.SummaryExcel::class, "요약")
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''$encodedFilename")
            .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
            .header("Access-Control-Expose-Headers", "Content-Disposition")
            .body(excelFlow)
    }

    @GetMapping("/detail/excel")
    @Operation(summary = "downloadLabsClosingDetailExcel", description = "Labs 마감정산 상세 엑셀 다운로드")
    suspend fun downloadDetailExcel(
        @ParameterObject @Parameter(hidden = true) searchParam: LabsClosingSearchParam,
    ): ResponseEntity<Flow<DataBuffer>> {
        val data = labsClosingUseCase.getDetailExcelList(searchParam)
        val filename = "Labs마감정산_상세_${LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)}.xlsx"
        val encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8.toString())
        val excelFlow = excelWriter.generateExcel(data, LabsClosingResponse.DetailExcel::class, "상세")
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''$encodedFilename")
            .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
            .header("Access-Control-Expose-Headers", "Content-Disposition")
            .body(excelFlow)
    }

    @PostMapping("/sync", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    @Operation(summary = "syncLabsClosing", description = "Labs 외부 API 동기화")
    fun syncLabs(
        @RequestBody command: LabsSyncCommand,
    ): Flow<LabsClosingResponse.SyncProgress> {
        require(java.time.temporal.ChronoUnit.DAYS.between(command.startDt, command.endDt) <= 31) {
            "조회 기간은 최대 31일까지 가능합니다."
        }
        return labsClosingUseCase.syncLabsFlow(command)
    }
}
