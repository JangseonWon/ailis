package com.idrsys.ailis.fobase.application.dto.response

import java.time.LocalDateTime

data class UserMenuAuthResponse(
    val rowId: String,
    val userId: String,
    val userNm: String,
    val deptCd: String?,
    val programId: Long?,
    val programNm: String?,
    val menuNm: String?,
    val roleCd: String?,
    val regCreator: String?,
    val regCreateDtime: LocalDateTime?
)