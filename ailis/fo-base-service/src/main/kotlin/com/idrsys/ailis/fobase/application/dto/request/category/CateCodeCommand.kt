package com.idrsys.ailis.fobase.application.dto.request.category

import java.time.LocalDateTime
import java.time.ZonedDateTime

data class CateCodeRegisterCommand(
    val cateCd: String,
    val cateNm: String,
    val cateCont: String? = null,
    val bzDivCd: String? = null,
    val sortOrder: Int? = null,
    val remark: String? = null,
    val etc1: String? = null,
    val etc2: String? = null,
    val etc3: String? = null,
    val useYn: Boolean = false,
    val creator: String? = null,
    val createDtime: LocalDateTime = LocalDateTime.now(),
    val updater: String? = null,
    val updateDtime: LocalDateTime = LocalDateTime.now()
)

data class CateCodeUpdateCommand(
    val cateNm: String?,
    val cateCont: String?,
    val bzDivCd: String?,
    val sortOrder: Int?,
    val etc1: String?,
    val etc2: String?,
    val etc3: String?,
    val useYn: Boolean,
    val remark: String?,
    val updater: String?,
    val updateDtime: ZonedDateTime?
)