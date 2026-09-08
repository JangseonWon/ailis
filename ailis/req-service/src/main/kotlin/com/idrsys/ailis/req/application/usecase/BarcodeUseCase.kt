package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.barcode.BarcodeRequest
import com.idrsys.ailis.req.application.dto.request.barcode.DailyBarcodeRequest
import com.idrsys.ailis.req.application.dto.response.BarcodeResponse

interface BarcodeUseCase {
    suspend fun generateBarcodes(request: BarcodeRequest): BarcodeResponse
    suspend fun getDailyBarcodeCount(tstReqDt: String, startTstReqNo: Long? = null, endTstReqNo: Long? = null): Long
    suspend fun generateDailyBarcodes(request: DailyBarcodeRequest): BarcodeResponse
}
