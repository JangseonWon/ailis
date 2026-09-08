package com.idrsys.ailis.fotst.application.dto.request.tstRequest

data class FoTstItemSearchParam(
    val directAcctCd: String? = null,
    val startTstReqDt: String? = null,
    val endTstReqDt: String? = null,
    val patNm: String? = null,
    val tstReqStatCd: String? = null,
    val tstReqStatCds: List<String>? = null,
)
