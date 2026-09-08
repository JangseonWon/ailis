package com.idrsys.ailis.req.application.dto.request.limsFail

data class LimsFailLogSearchParam(
    val startReqDt: String?,
    val endReqDt: String?,
    val startSendDt: String?,
    val endSendDt: String?,
    val tstReqNo: Long?,
    val tstCd: String?,
    val hasNullField: String?   // "HAS_NULL" | "NO_NULL" | null(전체)
)
