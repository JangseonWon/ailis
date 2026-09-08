package com.idrsys.ailis.req.application.dto.request.limsFail

data class LimsFailRetryCommand(
    val limsFailIds: List<String> = emptyList(),  // 선택 재전송
    val startReqDt: String? = null,                // 전체 재전송 시 의뢰일자 시작
    val endReqDt: String? = null                   // 전체 재전송 시 의뢰일자 종료
)
