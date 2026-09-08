package com.idrsys.ailis.fobase.application.dto.response

import java.time.LocalDateTime

data class CateCodeResponse(
    val cateCd: String,
    val cateNm: String?,
    val cateCont: String?,
    val bzDivCd: String?,
    val sortOrder: Int?,
    val etc1: String?,
    val etc2: String?,
    val etc3: String?,
    val remark: String?,
    val useYn: Boolean?,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)