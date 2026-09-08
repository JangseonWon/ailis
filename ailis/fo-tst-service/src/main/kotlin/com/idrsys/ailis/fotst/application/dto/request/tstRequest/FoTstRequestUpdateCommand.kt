package com.idrsys.ailis.fotst.application.dto.request.tstRequest

import java.time.LocalDate

data class FoTstRequestUpdateCommand(
    val tstReqDivCd: String,
    val patNm: String,
    val reportLanCd: String,
    val patGenderCd: String? = null,
    val patBday: LocalDate? = null,
    val patAge: Int? = null,
    val hospChartNo: String? = null,
    val mediSbjtNm: String? = null,
    val drNm: String? = null,
    val sikRoom: String? = null,
    val spcmTakeDt: LocalDate? = null,
    val spcmCnt: Int? = null,
    val remark: String? = null,
    val tstItems: List<TstItemSaveCommand>? = null,
    val refItems: List<RefItemSaveCommand>? = null,
)
