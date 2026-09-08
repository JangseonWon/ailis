package com.idrsys.ailis.fotst.application.dto.request.patient

data class PatientSearchParam(
    val startTstReqDt: String? = null,
    val endTstReqDt: String? = null,
    val startTstReqNo: Long? = null,
    val endTstReqNo: Long? = null,
    val deptCd: String? = null,
    val custCdNm: String? = null,
    val custCd: String? = null,
    val custCds: List<String> = emptyList(),
    val patNm: String? = null,
    val directAcctCdNm: String? = null,
    val directAcctCd: String? = null,
    val directAcctCds: List<String?> = emptyList(),
    val hospChartNo: String? = null,
    val creatorNm: String? = null,
    val creator: String? = null,
    val creators: List<String> = emptyList(),
    val salsTeamCd: String? = null,
    val empUserId: String? = null,
    val empUserIdNm: String? = null,
    val empUserIds: List<String> = emptyList(),
)

data class PatientDocumentSearchParam(
    val startTstReqDt: String? = null,
    val endTstReqDt: String? = null,
    val startTstReqNo: Long? = null,
    val endTstReqNo: Long? = null,
    val reqRegYn: Boolean? = null,
    val agmtRegYn: Boolean? = null,
    val custCds: List<String> = emptyList(),
)
