package com.idrsys.ailis.base.application.dto.request.batchjob

data class BatchJobInfoCreateCommand(
    val batchJobNm: String,
    val bzDivCd: String?,
    val batchJobDesc: String?,
    val jobId: String?,
    val batchTypeCd: String,
    val runSche: String?,
    val picId: String?,
    val dupRunYn: Boolean = true
)

data class BatchJobInfoUpdateCommand(
    val batchJobNm: String,
    val bzDivCd: String?,
    val batchJobDesc: String?,
    val jobId: String?,
    val picId: String?,
    val batchTypeCd: String,
    val runSche: String?,
    val chargeId: String?,
    val dupRunYn: Boolean,
    val useYn: Boolean
)