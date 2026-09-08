package com.idrsys.ailis.fotst.application.dto.request.tstRequest

data class FoPatientSearchParam(
    val directAcctCd: String? = null,
    val startTstReqNo: Long? = null,
    val endTstReqNo: Long? = null,
    val startTstReqDt: String? = null,
    val endTstReqDt: String? = null,
    val patNm: String? = null,
    val tstReqStatCd: String? = null,
)
