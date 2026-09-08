package com.idrsys.ailis.base.application.dto.response

import java.time.LocalDateTime

data class RoleResponse(
    val roleAuthMpgId: Long,
    val roleCd: String,
    val roleDivCd: String?,
    val roleTypeCd: String,
    val authCdList: List<String>,
    val creator: String,
    val updater: String,
    val createDtime: LocalDateTime,
    val updateDtime: LocalDateTime
)