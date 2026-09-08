package com.idrsys.ailis.fobase.adapter.persistence.mapper

import com.idrsys.ailis.fobase.application.dto.response.UserMenuAuthResponse
import io.r2dbc.spi.Row
import java.time.LocalDateTime

fun Row.toUserMenuAuthResponse(): UserMenuAuthResponse {
    return UserMenuAuthResponse(
        rowId = this.get("row_id", String::class.java)!!,
        userId = this.get("user_id", String::class.java)!!,
        userNm = this.get("user_nm", String::class.java)!!,
        deptCd = this.get("dept_cd", String::class.java),
        programId = this.get("program_id", Long::class.java),
        programNm = this.get("program_nm", String::class.java),
        menuNm = this.get("menu_nm", String::class.java),
        roleCd = this.get("role_cd", String::class.java),
        regCreator = this.get("reg_creator", String::class.java),
        regCreateDtime = this.get("reg_create_dtime", LocalDateTime::class.java)
    )
}
