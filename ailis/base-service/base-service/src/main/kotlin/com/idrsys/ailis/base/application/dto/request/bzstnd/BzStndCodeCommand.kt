package com.idrsys.ailis.base.application.dto.request.bzstnd

import com.idrsys.ailis.base.domain.model.BzStndConfType

data class BzStndCodeRegisterCommand(
    val cateCd: String,
    val cateNm: String,
    val bzDivCd: String,
    val cateDesc: String? = null,
    val confVal: List<BzStndConfType>? = null,
    val useYn: Boolean
)

data class BzStndCodeUpdateCommand(
    val cateNm: String,
    val bzDivCd: String,
    val cateDesc: String?,
    val confVal: List<BzStndConfType>? = null,
)
