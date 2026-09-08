package com.idrsys.ailis.fobase.adapter.persistence.mapper

import com.idrsys.ailis.fobase.application.dto.query.UserAutoCompleteInfo
import io.r2dbc.spi.Row

internal fun Row.toUserAutoCompleteInfo(): UserAutoCompleteInfo {
    return UserAutoCompleteInfo(
        userId = this.get("user_id", String::class.java)!!,
        userNm = this.get("user_nm", String::class.java)!!
    )
}
