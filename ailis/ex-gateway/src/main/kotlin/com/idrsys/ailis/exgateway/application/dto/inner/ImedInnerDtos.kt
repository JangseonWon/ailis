package com.idrsys.ailis.exgateway.application.dto.inner

data class ImedFileStgSaveCommand(
    val tstReqDtNo: String,
    val transmissionId: String,
    val fileTypeCd: String,
    val atchGrupId: String,
    val creator: String
)

data class ImedFileStgInnerResponse(
    val stgId: String,
    val tstReqDtNo: String,
    val transmissionId: String,
    val fileTypeCd: String,
    val atchGrupId: String
)
