package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.barcode.BarcodeRequest
import com.idrsys.ailis.req.application.dto.request.barcode.DailyBarcodeRequest
import com.idrsys.ailis.req.application.dto.response.BarcodeResponse
import com.idrsys.ailis.req.application.usecase.BarcodeUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/rbs/barcodes")
@Tag(name = "BarcodeController", description = "바코드 인쇄 Controller")
class BarcodeController(private val barcodeUseCase: BarcodeUseCase) {

    @PostMapping
    @Operation(summary = "generateBarcodes", description = "바코드 ZPL 생성 (base64)")
    suspend fun generateBarcodes(
        @RequestBody request: BarcodeRequest
    ): BarcodeResponse = barcodeUseCase.generateBarcodes(request)

    @GetMapping("/daily/count")
    @Operation(summary = "getDailyBarcodeCount", description = "일자별 바코드 출력 건수 조회")
    suspend fun getDailyBarcodeCount(
        @RequestParam tstReqDt: String,
        @RequestParam(required = false) startTstReqNo: Long?,
        @RequestParam(required = false) endTstReqNo: Long?,
    ): Map<String, Long> = mapOf("count" to barcodeUseCase.getDailyBarcodeCount(tstReqDt, startTstReqNo, endTstReqNo))

    @PostMapping("/daily")
    @Operation(summary = "generateDailyBarcodes", description = "일자별 바코드 ZPL 일괄 생성 (base64)")
    suspend fun generateDailyBarcodes(
        @RequestBody request: DailyBarcodeRequest
    ): BarcodeResponse = barcodeUseCase.generateDailyBarcodes(request)
}
