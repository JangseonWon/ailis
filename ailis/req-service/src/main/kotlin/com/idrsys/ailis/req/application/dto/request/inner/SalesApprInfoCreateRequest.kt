package com.idrsys.ailis.req.application.dto.request.inner

data class SalesApprInfoCreateRequest(
    val apprInfoNo: Long,
    val apprSeq: Int,
    val apprDocTypeCd: String,
    val apprPersonEmpNo: String,
    val apprStatCd: String,
    val apprMemo: String? = null,
    val creator: String
)
