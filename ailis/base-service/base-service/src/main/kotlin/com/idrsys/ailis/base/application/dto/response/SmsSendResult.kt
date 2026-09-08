package com.idrsys.ailis.base.application.dto.response

data class SmsSendResult(
    val success: Boolean,
    val failMessage: String? = null,
    val trackingIds: List<String?> = emptyList(),
    val failedReceiveNums: Set<String> = emptySet(),
)
