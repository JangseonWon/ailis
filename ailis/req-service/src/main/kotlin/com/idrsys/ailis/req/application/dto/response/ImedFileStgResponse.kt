package com.idrsys.ailis.req.application.dto.response

data class ImedFileStgResponse(
    val stgId: String,
    val tstReqDtNo: String,
    val transmissionId: String,
    val fileTypeCd: String,
    val atchGrupId: String
)
