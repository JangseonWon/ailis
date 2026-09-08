package com.idrsys.ailis.req.application.dto.request.barcode

data class BarcodePatientRequest(
    val tstReqDt: String,
    val tstReqNo: Long,
    val copies: Int = 1
)

data class BarcodeRequest(
    val patients: List<BarcodePatientRequest>,
    val xOffset: Int = 0,
    val yOffset: Int = 0
)

data class DailyBarcodeRequest(
    val tstReqDt: String,
    val startTstReqNo: Long? = null,
    val endTstReqNo: Long? = null,
    val xOffset: Int = 0,
    val yOffset: Int = 0,
    val offset: Int = 0,
    val limit: Int = 100,
)
