package com.idrsys.ailis.fotst.application.dto.response.external

data class FoTstItemSummaryResponse(
    val total: Long,
    val pendingApproval: Long,
    val approval: Long,
    val inProgress: Long,
    val completed: Long,
)
