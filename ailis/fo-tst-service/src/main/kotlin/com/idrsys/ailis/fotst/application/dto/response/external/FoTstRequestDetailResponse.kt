package com.idrsys.ailis.fotst.application.dto.response.external

import java.time.LocalDate
import java.time.LocalDateTime

data class FoTstRequestDetailResponse(
    val patientId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val custNm: String?,
    val tstReqDivCd: String?,
    val tstReqStatCd: String?,
    val patNm: String?,
    val patBday: LocalDate?,
    val patAge: Int?,
    val patGenderCd: String?,
    val hospChartNo: String?,
    val mediSbjtNm: String?,
    val drNm: String?,
    val sikRoom: String?,
    val spcmTakeDt: LocalDate?,
    val spcmCnt: Int?,
    val reportLanCd: String?,
    val remark: String?,
    val tstItems: List<TstItemDetailDto>,
    val refItems: List<RefItemDetailDto>,
) {
    data class TstItemDetailDto(
        val tstItemId: String,
        val tstCd: String,
        val tstNm: String,
        val spcmCd: String?,
        val spcmNm: String?,
        val awbCom: String? = null,
        val awbNo: String? = null,
        val creator: String,
        val createDtime: LocalDateTime,
    )

    data class RefItemDetailDto(
        val refCd: String,
        val refNm: String,
        val refEngNm: String?,
        val refCont: String,
        val estlYn: Boolean = false,
    )
}
