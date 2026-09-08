package com.idrsys.ailis.req.application.dto.request.amtChg

data class AmtChgSearchParam(
    val startReqDt: String? = null,
    val endReqDt: String? = null,
    val startCreateDt: String? = null,
    val endCreateDt: String? = null,
    val startReqNo: Long? = null,
    val endReqNo: Long? = null,
    val directAcctCd: String? = null,
    val directCdNm: String? = null,
    val custCd: String? = null,
    val custCdNm: String? = null,
    val custCds: List<String> = emptyList(),
    val directCds: List<String> = emptyList(),
    val creator: String? = null,
    val creatorNm: String? = null,
    val creatorIdNm: String? = null,
    val creators: List<String> = emptyList(),
    val patientNm: String? = null,
    val patientId: String? = null,
    val tstCd: String? = null,
    val lastApprStatCd: String? = null,
    val priceChangeCd: String? = null,
    val myApproval: Boolean = false, // 내 결재 필터 (내가 등록했거나 내가 승인해야 하는 항목)
    val tstLargeCateCd: String? = null,
    val tstMediumCateCd: String? = null,
    val deptCd: String? = null,
)
