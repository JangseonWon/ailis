package com.idrsys.ailis.fotst.application.dto.query

import java.time.LocalDateTime

data class FoTstItemDetailInfo(
    val tstItemId: String,
    val tstCd: String,
    val tstNm: String,
    val spcmCd: String?,
    val spcmNm: String?,
    val awbCom: String?,
    val awbNo: String?,
    val creator: String,
    val createDtime: LocalDateTime,
)
