package com.idrsys.ailis.req.application.dto.query

/**
 * LIMS 전송 실패 로그 재전송용 조회 DTO
 */
data class LimsFailLogInfo(
    val limsFailId: String,
    val tstItemId: String,
    val sendJson: String
)
