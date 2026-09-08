package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.application.dto.request.sms.SmsLogSearchParam
import com.idrsys.ailis.base.application.dto.response.SmsLogResponse
import com.idrsys.ailis.base.application.usecase.SmsLogUseCase
import com.idrsys.reactive.excel.ReactiveExcelWriter
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springdoc.core.annotations.ParameterObject
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpHeaders
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api")
@Tag(name = "SmsLogController", description = "SMS 발송로그 Controller")
class SmsLogController(
    private val smsLogUseCase: SmsLogUseCase,
    private val excelWriter: ReactiveExcelWriter
) {

    @GetMapping("/sms-logs")
    @Operation(summary = "searchSmsLogs", description = "SMS 발송로그 목록 조회")
    suspend fun searchSmsLogs(
        @ParameterObject param: SmsLogSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<SmsLogResponse> {
        return smsLogUseCase.searchSmsLogs(param, pageable)
    }

    @GetMapping("/sms-logs/excel")
    @Operation(summary = "downloadSmsLogs", description = "SMS 발송로그 Excel 다운로드")
    suspend fun downloadSmsLogs(
        @ParameterObject param: SmsLogSearchParam
    ): ResponseEntity<Flow<DataBuffer>> {
        val smsLogs = smsLogUseCase.searchAllSmsLogs(param)

        val excelFlow = excelWriter.generateExcel(
            smsLogs,
            SmsLogResponse::class,
            "sms-log-report"
        )

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"sms-log-report.xlsx\"")
            .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
            .body(excelFlow)
    }
}
