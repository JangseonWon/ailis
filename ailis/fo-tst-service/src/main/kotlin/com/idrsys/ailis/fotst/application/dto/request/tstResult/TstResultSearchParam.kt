package com.idrsys.ailis.fotst.application.dto.request.tstResult

data class TstResultSearchParam(
    val tstReqNo: Long? = null,
    val startDt: String? = null,
    val endDt: String? = null,
    val directAcctCd: String? = null,
    val dateType: String? = null,  // "REQUEST"(기본) | "RESULT"
    val tstCd: String? = null,
    val patNm: String? = null,
    val hospChartNo: String? = null,
    val patBday: String? = null,
    val drNm: String? = null,
    val mediSbjtNm: String? = null,
    val insuCd: String? = null,
    val sortField: String? = null, // 정렬 컬럼 (tstReqDt | patNm | hospChartNo | patBday | mediSbjtNm | tstReqStatCd)
    val sortDir: String? = null,   // "asc" | "desc"
)
