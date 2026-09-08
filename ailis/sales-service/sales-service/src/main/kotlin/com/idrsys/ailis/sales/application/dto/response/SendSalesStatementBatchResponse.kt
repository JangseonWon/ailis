package com.idrsys.ailis.sales.application.dto.response

data class SendSalesStatementBatchResponse(
    val sentCount: Int,
    val results: List<SendSalesStatementBatchResult>
)

data class SendSalesStatementBatchResult(
    val demandId: String,
    val sent: Boolean,
    val slstmtNo: String? = null,
    val message: String
)

data class SalesSlipProgress(
    val current: Int,
    val total: Int,
    val done: Boolean,
    val demandId: String? = null,
    val custNm: String? = null,
    val message: String? = null,
    val sentCount: Int? = null,
    val failedCount: Int? = null,
    val results: List<SendSalesStatementBatchResult>? = null,
)
