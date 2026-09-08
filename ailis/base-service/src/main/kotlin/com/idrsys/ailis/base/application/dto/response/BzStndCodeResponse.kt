package com.idrsys.ailis.base.application.dto.response

import com.idrsys.ailis.base.domain.model.BzStndConfType
import java.time.LocalDateTime

data class BzStndCodeResponse(
    val cateCd: String,
    val cateNm: String,
    val bzDivCd: String,
    val cateDesc: String?,
    val confVal: List<BzStndConfType>?,
    val useYn: Boolean,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)