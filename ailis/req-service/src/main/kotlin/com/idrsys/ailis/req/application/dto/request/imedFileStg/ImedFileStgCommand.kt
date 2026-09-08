package com.idrsys.ailis.req.application.dto.request.imedFileStg

data class ImedFileStgSaveCommand(
    val tstReqDtNo: String,
    val transmissionId: String,
    val fileTypeCd: String,
    val atchGrupId: String,
    val creator: String
)
