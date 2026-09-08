package com.idrsys.ailis.base.application.dto.request.batchjob

import java.time.LocalDate

data class BatchRunResultSearchParam(
    val batchJobId: Long? = null,
    val picId: String? = null,
    val bzDivCd: String? = null,
    val startDtime: LocalDate? = null,
    val endDtime: LocalDate? = null
)