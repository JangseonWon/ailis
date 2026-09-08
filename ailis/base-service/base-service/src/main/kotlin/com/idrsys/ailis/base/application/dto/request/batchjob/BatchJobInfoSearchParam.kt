package com.idrsys.ailis.base.application.dto.request.batchjob

data class BatchJobInfoSearchParam(
    val batchJobNm: String? = null,
    val bzDivCd: String? = null,
    val batchTypeCd: String? = null,
    val useYn: Boolean? = null
)
