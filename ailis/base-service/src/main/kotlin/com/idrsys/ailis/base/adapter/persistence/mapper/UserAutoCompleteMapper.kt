package com.idrsys.ailis.base.adapter.persistence.mapper

import com.idrsys.ailis.base.application.dto.query.UserAutoCompleteInfo
import io.r2dbc.spi.Row

internal fun Row.toUserAutoCompleteInfo(): UserAutoCompleteInfo {
    return UserAutoCompleteInfo(
        userId = this.get("user_id", String::class.java)!!,
        userNm = this.get("user_nm", String::class.java)!!
    )
}
