package com.idrsys.ailis.fotst.application.dto.response

import java.math.BigDecimal

data class TestItemDetailResponse(
    val tstCd: String,
    val tstNm: String,
    val tstMethodCd: String?,
    val tstDayweek: String?,
    val tstTatday: Int?,
    val insuCd: String?,
    val insuCateNo: String?,
    val clncSgnf: String?,
    val takeQnty: String?,
    val strgMethod: String?,
    val spcmStbl: String?,
    val caution: String?,
    val specimenInfo: String?,
    val stndPrice: BigDecimal?,
    val cntnFileId: String?,
    val cntnNm: String?
)
